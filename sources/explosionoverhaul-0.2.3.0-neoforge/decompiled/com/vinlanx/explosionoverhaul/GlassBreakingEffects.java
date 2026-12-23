package com.vinlanx.explosionoverhaul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;

public class GlassBreakingEffects {
   private static final Map<UUID, List<GlassBreakingEffects.DelayedGlassEffect>> perExplosionEffects = new ConcurrentHashMap<>();
   private static final int MAX_GROUPS_PER_EXPLOSION = 250;
   private static int tickCounter = 0;

   public static void trigger(ServerLevel level, Vec3 explosionPos, float power) {
      if ((Boolean)Config.COMMON.enableGlassBreaking.get()) {
         RandomSource random = level.getRandom();
         double radius = calculateRadius(power);
         BlockPos center = BlockPos.containing(explosionPos);
         List<BlockPos> glassBlocks = BlockIndexManager.getNearby(level, center, (int)Math.ceil(radius), BlockIndexManager.BlockType.GLASS);
         if (!glassBlocks.isEmpty()) {
            Set<BlockPos> foundGlassBlocks = new HashSet<>();
            float initialRayEnergy = power * 2.5F;

            for (BlockPos glassPos : glassBlocks) {
               Vec3 glassCenter = Vec3.atCenterOf(glassPos);
               Vec3 rayDirection = glassCenter.subtract(explosionPos).normalize();
               double distanceToGlass = explosionPos.distanceTo(glassCenter);
               if (!(distanceToGlass > radius)) {
                  float currentEnergy = initialRayEnergy * (0.8F + random.nextFloat() * 0.4F);
                  BlockPos lastPos = null;

                  for (double step = 0.5; step < distanceToGlass + 1.0; step += 0.4) {
                     BlockPos currentPos = BlockPos.containing(explosionPos.add(rayDirection.scale(step)));
                     if (!currentPos.equals(lastPos)) {
                        lastPos = currentPos;
                        if (!level.isLoaded(currentPos) || currentPos.getY() < level.getMinBuildHeight() || currentPos.getY() >= level.getMaxBuildHeight()) {
                           break;
                        }

                        BlockState state = level.getBlockState(currentPos);
                        if (!state.isAir()) {
                           if (isGlass(state)) {
                              foundGlassBlocks.add(currentPos);
                           } else {
                              if (BlockIndexManager.isReinforcedGlass(state) || ExplosionOverhaul.isBlockStateBlacklisted(state)) {
                                 break;
                              }

                              float resistance = state.getExplosionResistance(level, currentPos, null);
                              currentEnergy -= resistance + 0.3F;
                              if (currentEnergy <= 0.0F) {
                                 break;
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (!foundGlassBlocks.isEmpty()) {
               List<GlassBreakingEffects.GlassGroup> groups = new ArrayList<>();
               Set<BlockPos> processed = new HashSet<>();

               for (BlockPos glassPos : foundGlassBlocks) {
                  if (!processed.contains(glassPos)) {
                     List<BlockPos> groupPositions = findConnectedGlass(level, glassPos, processed);
                     if (!groupPositions.isEmpty()) {
                        groups.add(new GlassBreakingEffects.GlassGroup(groupPositions, glassPos, glassPos.distSqr(center)));
                     }
                  }
               }

               if (!groups.isEmpty()) {
                  groups.sort(Comparator.comparingDouble(g -> g.distanceSq));
                  List<GlassBreakingEffects.DelayedGlassEffect> effects = Collections.synchronizedList(new ArrayList<>());
                  UUID explosionId = UUID.randomUUID();
                  int groupsToProcess = Math.min(groups.size(), 250);

                  for (int i = 0; i < groupsToProcess; i++) {
                     GlassBreakingEffects.GlassGroup group = groups.get(i);

                     for (BlockPos pos : group.positions()) {
                        if (shouldBreak(level, explosionPos, pos, power, random, radius)) {
                           double distance = Math.sqrt(pos.distSqr(BlockPos.containing(explosionPos)));
                           long delayInTicks = (long)(distance / 3.0);
                           int processingInterval = Math.max(1, (Integer)Config.COMMON.glassBreakingIntervalTicks.get());
                           long delayInProcessingCycles = Math.max(1L, delayInTicks / processingInterval);
                           delayInProcessingCycles += random.nextInt(2);
                           effects.add(new GlassBreakingEffects.DelayedGlassEffect(level, pos, delayInProcessingCycles));
                        }
                     }
                  }

                  if (!effects.isEmpty()) {
                     perExplosionEffects.put(explosionId, effects);
                  }
               }
            }
         }
      }
   }

   private static boolean shouldBreak(ServerLevel level, Vec3 explosionPos, BlockPos glassPos, float power, RandomSource random, double maxRadius) {
      double distance = Math.sqrt(glassPos.distSqr(BlockPos.containing(explosionPos)));
      float distanceFraction = (float)(distance / maxRadius);
      if (distanceFraction > 1.0F) {
         return false;
      }

      float baseChance;
      if (distanceFraction <= 0.25F) {
         baseChance = Mth.lerp(distanceFraction / 0.25F, 1.0F, 0.95F);
      } else if (distanceFraction <= 0.5F) {
         baseChance = Mth.lerp((distanceFraction - 0.25F) / 0.25F, 0.95F, 0.68F);
      } else if (distanceFraction <= 0.85F) {
         baseChance = Mth.lerp((distanceFraction - 0.5F) / 0.35F, 0.68F, 0.2F);
      } else {
         baseChance = Mth.lerp((distanceFraction - 0.85F) / 0.15F, 0.2F, 0.0F);
      }

      baseChance *= Mth.clamp(power / 25.0F, 0.8F, 1.5F);
      BlockState state = level.getBlockState(glassPos);
      if (state.getBlock().toString().contains("pane")) {
         baseChance += 0.2F;
      }

      ClipContext context = new ClipContext(explosionPos, Vec3.atCenterOf(glassPos), Block.COLLIDER, Fluid.NONE, CollisionContext.empty());
      if (level.clip(context).getType() != Type.MISS) {
         baseChance *= 0.5F;
      }

      return random.nextFloat() < Mth.clamp(baseChance, 0.0F, 1.0F);
   }

   private static double calculateRadius(float power) {
      if (power <= 5.0F) {
         return Mth.lerp(Mth.inverseLerp(power, 1.0F, 4.0F), 20.0F, 48.0F);
      }

      float dustRadius = power * calculateRadiusMultiplier(power);
      return dustRadius * 1.75F;
   }

   private static float calculateRadiusMultiplier(float power) {
      if (power <= 5.0F) {
         return 2.0F;
      } else if (power <= 40.0F) {
         return Mth.lerp((power - 5.0F) / 35.0F, 2.0F, 4.0F);
      } else if (power <= 80.0F) {
         return Mth.lerp((power - 40.0F) / 40.0F, 4.0F, 5.0F);
      } else {
         return power <= 100.0F ? Mth.lerp((power - 80.0F) / 20.0F, 5.0F, 7.0F) : 7.0F;
      }
   }

   private static List<BlockPos> findConnectedGlass(ServerLevel level, BlockPos start, Set<BlockPos> processed) {
      List<BlockPos> group = new ArrayList<>();
      Queue<BlockPos> queue = new LinkedList<>();
      queue.add(start);
      processed.add(start);

      while (!queue.isEmpty()) {
         BlockPos current = queue.poll();
         group.add(current);
         if (group.size() > 200) {
            break;
         }

         for (Direction dir : Direction.values()) {
            BlockPos neighbor = current.relative(dir, 1);
            if (!processed.contains(neighbor) && isGlass(level.getBlockState(neighbor))) {
               processed.add(neighbor);
               queue.add(neighbor);
            }
         }
      }

      return group;
   }

   private static boolean isGlass(BlockState state) {
      return BlockIndexManager.isReinforcedGlass(state) ? false : state.is(BlockTags.IMPERMEABLE) || state.getBlock().toString().contains("glass");
   }

   public static void onServerTick() {
      int processingInterval = (Integer)Config.COMMON.glassBreakingIntervalTicks.get();
      tickCounter++;
      if (tickCounter >= processingInterval) {
         tickCounter = 0;
         if (!perExplosionEffects.isEmpty()) {
            int budgetPerExplosion = (Integer)Config.COMMON.glassBlocksPerCycle.get();

            for (List<GlassBreakingEffects.DelayedGlassEffect> effects : perExplosionEffects.values()) {
               int explosionBudget = budgetPerExplosion;
               Iterator<GlassBreakingEffects.DelayedGlassEffect> iterator = effects.iterator();

               while (iterator.hasNext() && explosionBudget > 0) {
                  GlassBreakingEffects.DelayedGlassEffect effect = iterator.next();
                  if (effect.tick()) {
                     iterator.remove();
                     explosionBudget--;
                  }
               }
            }

            perExplosionEffects.values().removeIf(List::isEmpty);
         }
      }
   }

   private static class DelayedGlassEffect {
      private final ServerLevel level;
      private final BlockPos glassPos;
      private final BlockState glassState;
      private long delayCycles;

      public DelayedGlassEffect(ServerLevel level, BlockPos glassPos, long delayCycles) {
         this.level = level;
         this.glassPos = glassPos;
         this.glassState = level.getBlockState(glassPos);
         this.delayCycles = delayCycles;
      }

      public boolean tick() {
         if (--this.delayCycles <= 0L) {
            this.level.destroyBlock(this.glassPos, false);
            this.level
               .sendParticles(
                  new BlockParticleOption(ParticleTypes.BLOCK, this.glassState),
                  this.glassPos.getX() + 0.5,
                  this.glassPos.getY() + 0.5,
                  this.glassPos.getZ() + 0.5,
                  20,
                  0.3,
                  0.3,
                  0.3,
                  0.1
               );
            this.level.playSound(null, this.glassPos, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 0.7F, 1.0F);
            return true;
         } else {
            return false;
         }
      }
   }

   private record GlassGroup(List<BlockPos> positions, BlockPos representativePos, double distanceSq) {
   }
}
