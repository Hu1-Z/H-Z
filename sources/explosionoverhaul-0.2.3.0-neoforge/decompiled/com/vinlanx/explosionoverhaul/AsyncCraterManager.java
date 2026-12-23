package com.vinlanx.explosionoverhaul;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public class AsyncCraterManager {
   private static ExecutorService executor;
   private static final ConcurrentLinkedQueue<AsyncCraterManager.Job> activeJobs = new ConcurrentLinkedQueue<>();
   private static final AtomicLong globalEpoch = new AtomicLong(0L);
   private static final ConcurrentHashMap<ResourceKey<Level>, AtomicLong> dimensionEpochs = new ConcurrentHashMap<>();

   private static AtomicLong getDimensionEpoch(ResourceKey<Level> dimension) {
      return dimensionEpochs.computeIfAbsent(dimension, d -> new AtomicLong(0L));
   }

   private static long incrementDimensionEpoch(ResourceKey<Level> dimension) {
      return getDimensionEpoch(dimension).incrementAndGet();
   }

   public static synchronized void ensureExecutor() {
      if (executor == null || executor.isShutdown()) {
         int configured = (Integer)Config.COMMON.craterMaxThreads.get();
         int threads = configured == 0 ? Runtime.getRuntime().availableProcessors() : Math.max(1, configured);
         threads = Math.min(threads, 32);
         executor = Executors.newFixedThreadPool(threads, r -> {
            Thread t = new Thread(r, "EO-AsyncCrater");
            t.setDaemon(true);
            return t;
         });
      }
   }

   public static void submit(ServerLevel level, Vec3 pos, float power) {
      if ((Boolean)Config.COMMON.enableCraterDestruction.get()) {
         ensureExecutor();
         ResourceKey<Level> dim = level.dimension();
         AsyncCraterManager.Job job = new AsyncCraterManager.Job(level, pos, power, globalEpoch.get(), getDimensionEpoch(dim).get());
         CompletableFuture.runAsync(job::compute, executor).thenRun(() -> {
            if (!job.isCancelled()) {
               activeJobs.add(job);
            }
         }).exceptionally(throwable -> {
            ExplosionOverhaul.LOGGER.warn("AsyncCraterManager: failed to compute crater job: {}", throwable.toString());
            return null;
         });
      }
   }

   public static void onServerTick(MinecraftServer server) {
      if (!activeJobs.isEmpty()) {
         int size = activeJobs.size();

         for (int i = 0; i < size; i++) {
            AsyncCraterManager.Job job = activeJobs.poll();
            if (job == null) {
               break;
            }

            if (!job.isCancelled()) {
               job.applyBatch();
               if (!job.isDone()) {
                  activeJobs.add(job);
               }
            }
         }
      }
   }

   public static void onLevelUnload(ServerLevel level) {
      if (level != null) {
         ResourceKey<Level> dim = level.dimension();
         incrementDimensionEpoch(dim);
         activeJobs.removeIf(job -> job.isForDimension(dim));
      }
   }

   public static synchronized void shutdown() {
      globalEpoch.incrementAndGet();
      dimensionEpochs.clear();
      activeJobs.clear();
      if (executor != null) {
         executor.shutdownNow();

         try {
            executor.awaitTermination(1L, TimeUnit.SECONDS);
         } catch (InterruptedException var1) {
         }

         executor = null;
      }
   }

   private static class Job {
      private final Vec3 explosionPos;
      private final float power;
      private final ResourceKey<Level> dimensionKey;
      private final long submitGlobalEpoch;
      private final long submitDimensionEpoch;
      private volatile List<AsyncCraterManager.Job.Candidate> candidates;
      private volatile boolean computed;
      private final ServerLevel levelRef;
      private int appliedIndex;
      private final List<AsyncCraterManager.Job.Candidate> ordered;
      private final RandomSource random;
      private float[] rayEnergy;
      private boolean[] rayDepleted;
      private int rayCount;
      private Set<BlockPos> destroyedPositions = new HashSet<>();

      Job(ServerLevel level, Vec3 pos, float power, long submitGlobalEpoch, long submitDimensionEpoch) {
         this.levelRef = level;
         this.dimensionKey = level.dimension();
         this.submitGlobalEpoch = submitGlobalEpoch;
         this.submitDimensionEpoch = submitDimensionEpoch;
         this.explosionPos = pos;
         this.power = power;
         this.candidates = new ArrayList<>();
         this.ordered = new ArrayList<>();
         this.random = RandomSource.create();
      }

      void compute() {
         try {
            double multiplier = (Double)Config.COMMON.craterSizeMultiplier.get();
            double baseRadius = CraterDeformer.calculateRadius(this.power);
            double finalRadius = baseRadius * multiplier;
            if (!(finalRadius <= 0.0)) {
               boolean large = this.power >= 40.0F;
               double coreRatio = (Double)Config.COMMON.craterCoreRatio.get();
               double coreRadius = large ? finalRadius * coreRatio : 0.0;
               int searchRadius = (int)Math.ceil(finalRadius);
               BlockPos centerPos = BlockPos.containing(this.explosionPos);
               RandomSource rnd = RandomSource.create();
               if (large) {
                  Set<BlockPos> corePositions = new HashSet<>();

                  for (int x = -searchRadius; x <= searchRadius; x++) {
                     for (int y = -searchRadius; y <= searchRadius; y++) {
                        for (int z = -searchRadius; z <= searchRadius; z++) {
                           BlockPos p = centerPos.offset(x, y, z);
                           double dist = Math.sqrt(p.distSqr(centerPos));
                           double noise = 1.0 - rnd.nextDouble() * 0.3;
                           if (dist <= coreRadius * noise && corePositions.add(p)) {
                              this.candidates.add(new AsyncCraterManager.Job.Candidate(p, -1, 0, true));
                           }
                        }
                     }
                  }
               }

               int numberOfRays = (int)Math.max(200.0, Math.min(large ? 25000.0 : 75000.0, finalRadius * (large ? 75 : 150)));
               double goldenRatio = (1.0 + Math.sqrt(5.0)) / 2.0;
               double angleIncrement = (Math.PI * 2) * goldenRatio;
               double stepIncrement = 0.4;
               double startStep = large ? coreRadius * 0.8 : 0.0;
               this.rayCount = numberOfRays;

               for (int i = 0; i < numberOfRays; i++) {
                  double t = (double)i / numberOfRays;
                  double inclination = Math.acos(1.0 - 2.0 * t);
                  double azimuth = angleIncrement * i;
                  Vec3 dir = new Vec3(Math.cos(azimuth) * Math.sin(inclination), Math.sin(azimuth) * Math.sin(inclination), Math.cos(inclination)).normalize();
                  int stepIndex = 0;
                  BlockPos lastPos = null;

                  for (double step = startStep; step < finalRadius; step += stepIncrement) {
                     BlockPos p = BlockPos.containing(this.explosionPos.add(dir.scale(step)));
                     if (!p.equals(lastPos)) {
                        lastPos = p;
                        this.candidates.add(new AsyncCraterManager.Job.Candidate(p, i, stepIndex, false));
                        stepIndex++;
                     }
                  }
               }

               List<AsyncCraterManager.Job.Candidate> coreBlocks = new ArrayList<>();
               List<AsyncCraterManager.Job.Candidate> rayBlocks = new ArrayList<>();

               for (AsyncCraterManager.Job.Candidate c : this.candidates) {
                  if (c.core) {
                     coreBlocks.add(c);
                  } else {
                     rayBlocks.add(c);
                  }
               }

               rayBlocks.sort((a, b) -> {
                  int cmp = Integer.compare(a.rayId, b.rayId);
                  return cmp != 0 ? cmp : Integer.compare(a.stepIndex, b.stepIndex);
               });
               this.ordered.addAll(coreBlocks);
               this.ordered.addAll(rayBlocks);
               return;
            }

            this.computed = true;
         } finally {
            this.computed = true;
         }
      }

      boolean isCancelled() {
         if (this.submitGlobalEpoch != AsyncCraterManager.globalEpoch.get()) {
            return true;
         }

         AtomicLong dimEpoch = AsyncCraterManager.dimensionEpochs.get(this.dimensionKey);
         long currentDimEpoch = dimEpoch == null ? 0L : dimEpoch.get();
         return this.submitDimensionEpoch != currentDimEpoch ? true : this.levelRef.getServer() == null;
      }

      boolean isForDimension(ResourceKey<Level> dim) {
         return this.dimensionKey.equals(dim);
      }

      boolean isDone() {
         return this.computed && this.appliedIndex >= this.ordered.size();
      }

      void applyBatch() {
         if (this.computed) {
            if (this.isCancelled()) {
               this.appliedIndex = this.ordered.size();
            } else {
               int budget = Math.max(100, (Integer)Config.COMMON.craterApplyBlocksPerTick.get());
               int maxFallingPerTick = Math.max(0, (Integer)Config.COMMON.craterMaxFallingBlocksPerTick.get());
               int spawnedFalling = 0;
               if (this.rayEnergy == null) {
                  double multiplier = (Double)Config.COMMON.craterSizeMultiplier.get();
                  boolean large = this.power >= 40.0F;
                  float base = (float)(this.power * (large ? 4.0F : 7.5F) * multiplier);
                  this.rayEnergy = new float[Math.max(1, this.rayCount)];
                  this.rayDepleted = new boolean[Math.max(1, this.rayCount)];
                  RandomSource rnd = this.levelRef.getRandom();

                  for (int i = 0; i < this.rayEnergy.length; i++) {
                     this.rayEnergy[i] = base * (0.75F + rnd.nextFloat() * 0.5F);
                  }
               }

               int end = Math.min(this.appliedIndex + budget, this.ordered.size());
               boolean direct = (Boolean)Config.COMMON.enableDirectChunkWrites.get();
               if (direct) {
                  int maxChunks = Math.max(1, (Integer)Config.COMMON.craterChunksPerTick.get());
                  Map<LevelChunk, List<AsyncCraterManager.Job.Candidate>> byChunk = new LinkedHashMap<>();
                  int i = this.appliedIndex;

                  while (i < end && byChunk.size() < maxChunks) {
                     AsyncCraterManager.Job.Candidate c = this.ordered.get(i);
                     BlockPos pos = c.pos;
                     if (this.levelRef.isLoaded(pos) && !this.levelRef.isOutsideBuildHeight(pos)) {
                        LevelChunk chunk = this.levelRef.getChunkAt(pos);
                        byChunk.computeIfAbsent(chunk, k -> new ArrayList<>()).add(c);
                        i++;
                     } else {
                        i++;
                     }
                  }

                  for (Entry<LevelChunk, List<AsyncCraterManager.Job.Candidate>> e : byChunk.entrySet()) {
                     LevelChunk chunk = e.getKey();
                     List<AsyncCraterManager.Job.Candidate> list = e.getValue();
                     list.sort((a, b) -> {
                        if (a.core && !b.core) {
                           return -1;
                        }

                        if (!a.core && b.core) {
                           return 1;
                        }

                        if (a.core && b.core) {
                           return 0;
                        }

                        int cmp = Integer.compare(a.rayId, b.rayId);
                        return cmp != 0 ? cmp : Integer.compare(a.stepIndex, b.stepIndex);
                     });
                     Set<SectionPos> modifiedSections = new HashSet<>();
                     List<BlockPos> toRelight = new ArrayList<>();
                     int relightBudget = Math.min(256, list.size());

                     for (AsyncCraterManager.Job.Candidate c : list) {
                        if (!c.core) {
                           int rayId = Math.max(0, c.rayId);
                           if (this.rayDepleted[rayId]) {
                              this.appliedIndex++;
                              continue;
                           }
                        }

                        BlockPos pos = c.pos;
                        if (this.destroyedPositions.contains(pos)) {
                           this.appliedIndex++;
                        } else {
                           if (!(Boolean)Config.COMMON.enableCraterDestruction.get()) {
                              this.appliedIndex = this.ordered.size();
                              break;
                           }

                           BlockState state = this.levelRef.getBlockState(pos);
                           if (state.isAir()) {
                              this.appliedIndex++;
                           } else {
                              float resistance = state.getDestroySpeed(this.levelRef, pos);
                              if (resistance < 0.0F) {
                                 this.appliedIndex++;
                              } else if (!ExplosionOverhaul.isBlockStateBlacklisted(state)
                                 && !state.getBlock().builtInRegistryHolder().is(BlockTags.WITHER_IMMUNE)
                                 && !state.is(Blocks.ANCIENT_DEBRIS)) {
                                 if (resistance > calculateMaxResistance(this.power)) {
                                    if (!c.core) {
                                       int rayId = Math.max(0, c.rayId);
                                       this.rayDepleted[rayId] = true;
                                    }

                                    this.appliedIndex++;
                                 } else {
                                    if (!c.core) {
                                       int rayId = Math.max(0, c.rayId);
                                       this.rayEnergy[rayId] = this.rayEnergy[rayId] - (resistance + 0.3F);
                                       if (this.rayEnergy[rayId] <= 0.0F) {
                                          this.rayDepleted[rayId] = true;
                                          this.appliedIndex++;
                                          continue;
                                       }
                                    }

                                    if (state.hasBlockEntity()) {
                                       this.levelRef.destroyBlock(pos, true);
                                       this.appliedIndex++;
                                    } else {
                                       int secIdx = chunk.getSectionIndex(pos.getY());
                                       if (secIdx >= 0 && secIdx < chunk.getSections().length) {
                                          LevelChunkSection section = chunk.getSections()[secIdx];
                                          int lx = pos.getX() & 15;
                                          int ly = pos.getY() & 15;
                                          int lz = pos.getZ() & 15;
                                          BlockState old = section.getBlockState(lx, ly, lz);
                                          if (old.isAir()) {
                                             this.appliedIndex++;
                                          } else {
                                             section.setBlockState(lx, ly, lz, Blocks.AIR.defaultBlockState());
                                             this.destroyedPositions.add(pos);

                                             for (Entry<Types, Heightmap> m : chunk.getHeightmaps()) {
                                                Types type = m.getKey();
                                                if (type == Types.MOTION_BLOCKING
                                                   || type == Types.MOTION_BLOCKING_NO_LEAVES
                                                   || type == Types.OCEAN_FLOOR
                                                   || type == Types.WORLD_SURFACE) {
                                                   m.getValue().update(lx, pos.getY(), lz, Blocks.AIR.defaultBlockState());
                                                }
                                             }

                                             this.levelRef.sendBlockUpdated(pos, old, Blocks.AIR.defaultBlockState(), 2);
                                             modifiedSections.add(SectionPos.of(pos));
                                             if (toRelight.size() < relightBudget) {
                                                toRelight.add(pos.immutable());
                                             }

                                             boolean allowFalling = this.power <= 20.0F
                                                && (Boolean)Config.COMMON.enableFallingBlocks.get()
                                                && spawnedFalling < maxFallingPerTick;
                                             if (allowFalling) {
                                                boolean inner = c.core || c.stepIndex <= 5;
                                                double chance = inner ? 0.35 : 0.15;
                                                if (this.random.nextDouble() < chance) {
                                                   FallingBlockEntity falling = FallingBlockEntity.fall(this.levelRef, pos, old);
                                                   falling.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                                                   Vec3 motionDir = Vec3.atCenterOf(pos).subtract(this.explosionPos).normalize();
                                                   double powerMul = 0.4 + this.random.nextDouble() * 0.6;
                                                   falling.setDeltaMovement(
                                                      motionDir.x * powerMul + (this.random.nextDouble() - 0.5) * 0.3,
                                                      motionDir.y * powerMul + 0.4 + this.random.nextDouble() * 0.3,
                                                      motionDir.z * powerMul + (this.random.nextDouble() - 0.5) * 0.3
                                                   );
                                                   spawnedFalling++;
                                                }
                                             }

                                             this.appliedIndex++;
                                          }
                                       } else {
                                          this.appliedIndex++;
                                       }
                                    }
                                 }
                              } else {
                                 if (!c.core) {
                                    int rayId = Math.max(0, c.rayId);
                                    this.rayDepleted[rayId] = true;
                                 }

                                 this.appliedIndex++;
                              }
                           }
                        }
                     }

                     chunk.setUnsaved(true);
                     ThreadedLevelLightEngine light = this.levelRef.getChunkSource().getLightEngine();

                     for (SectionPos sp : modifiedSections) {
                        LevelChunkSection sec = chunk.getSections()[chunk.getSectionIndex(sp.y() << 4)];
                        boolean empty = sec.hasOnlyAir();
                        light.updateSectionStatus(sp, empty);
                     }

                     for (BlockPos rp : toRelight) {
                        light.checkBlock(rp);
                        light.checkBlock(rp.above());
                     }

                     light.lightChunk(chunk, true);
                  }
               } else {
                  for (; this.appliedIndex < end; this.appliedIndex++) {
                     AsyncCraterManager.Job.Candidate c = this.ordered.get(this.appliedIndex);
                     BlockPos pos = c.pos;
                     if (this.levelRef.isLoaded(pos) && !this.levelRef.isOutsideBuildHeight(pos)) {
                        if (!c.core) {
                           int rayId = Math.max(0, c.rayId);
                           if (this.rayDepleted[rayId]) {
                              continue;
                           }
                        }

                        if (!this.destroyedPositions.contains(pos)) {
                           BlockState state = this.levelRef.getBlockState(pos);
                           if (!state.isAir()) {
                              if (!(Boolean)Config.COMMON.enableCraterDestruction.get()) {
                                 this.appliedIndex = this.ordered.size();
                                 break;
                              }

                              float resistance = state.getDestroySpeed(this.levelRef, pos);
                              if (!(resistance < 0.0F)) {
                                 if (!ExplosionOverhaul.isBlockStateBlacklisted(state)
                                    && !state.getBlock().builtInRegistryHolder().is(BlockTags.WITHER_IMMUNE)
                                    && !state.is(Blocks.ANCIENT_DEBRIS)) {
                                    if (resistance > calculateMaxResistance(this.power)) {
                                       if (!c.core) {
                                          int rayId = Math.max(0, c.rayId);
                                          this.rayDepleted[rayId] = true;
                                       }
                                    } else {
                                       if (!c.core) {
                                          int rayId = Math.max(0, c.rayId);
                                          this.rayEnergy[rayId] = this.rayEnergy[rayId] - (resistance + 0.3F);
                                          if (this.rayEnergy[rayId] <= 0.0F) {
                                             this.rayDepleted[rayId] = true;
                                             continue;
                                          }
                                       }

                                       boolean allowFalling = this.power <= 20.0F
                                          && (Boolean)Config.COMMON.enableFallingBlocks.get()
                                          && spawnedFalling < maxFallingPerTick;
                                       if (allowFalling) {
                                          boolean inner = c.core || c.stepIndex <= 5;
                                          double chance = inner ? 0.35 : 0.15;
                                          if (this.random.nextDouble() < chance) {
                                             FallingBlockEntity falling = FallingBlockEntity.fall(this.levelRef, pos, state);
                                             falling.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                                             Vec3 motionDir = Vec3.atCenterOf(pos).subtract(this.explosionPos).normalize();
                                             double powerMul = 0.4 + this.random.nextDouble() * 0.6;
                                             falling.setDeltaMovement(
                                                motionDir.x * powerMul + (this.random.nextDouble() - 0.5) * 0.3,
                                                motionDir.y * powerMul + 0.4 + this.random.nextDouble() * 0.3,
                                                motionDir.z * powerMul + (this.random.nextDouble() - 0.5) * 0.3
                                             );
                                             spawnedFalling++;
                                          }
                                       }

                                       this.levelRef.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                                       this.destroyedPositions.add(pos);
                                    }
                                 } else if (!c.core) {
                                    int rayId = Math.max(0, c.rayId);
                                    this.rayDepleted[rayId] = true;
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (this.isDone()) {
                  this.levelRef
                     .sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.explosionPos.x, this.explosionPos.y, this.explosionPos.z, 1, 0.0, 0.0, 0.0, 0.0);
               }
            }
         }
      }

      private static float calculateMaxResistance(float power) {
         float maxRes;
         if (power <= 4.0F) {
            maxRes = 10.0F;
         } else if (power <= 10.0F) {
            maxRes = 10.0F + (power - 4.0F) * 10.0F / 6.0F;
         } else if (power <= 25.0F) {
            maxRes = 20.0F + (power - 10.0F) * 10.0F / 15.0F;
         } else if (power <= 40.0F) {
            maxRes = 30.0F + (power - 25.0F) * 10.0F / 15.0F;
         } else if (power <= 70.0F) {
            maxRes = 40.0F + (power - 40.0F) * 10.0F / 30.0F;
         } else {
            maxRes = Float.MAX_VALUE;
         }

         return maxRes;
      }

      private static class Candidate {
         final BlockPos pos;
         final int rayId;
         final int stepIndex;
         final boolean core;

         Candidate(BlockPos pos, int rayId, int stepIndex, boolean core) {
            this.pos = pos;
            this.rayId = rayId;
            this.stepIndex = stepIndex;
            this.core = core;
         }
      }
   }
}
