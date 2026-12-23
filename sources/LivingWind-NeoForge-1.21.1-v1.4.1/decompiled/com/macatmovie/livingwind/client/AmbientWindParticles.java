package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.compat.SeasonalWindCompat;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.registry.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class AmbientWindParticles {
   private static final Direction[] EXPOSED_FACES = new Direction[]{
      Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN
   };

   private AmbientWindParticles() {
   }

   public static void tick(ClientLevel level, Player player) {
      if ((Boolean)ClientWindConfig.AMBIENT_PARTICLES.get()) {
         float wind = ClientWindState.altitudeStrength();
         float minWind = ((Double)ClientWindConfig.AMBIENT_MIN_WIND.get()).floatValue();
         if (!(wind < minWind)) {
            int samples = (Integer)ClientWindConfig.AMBIENT_SAMPLES_PER_TICK.get();
            if (samples > 0) {
               RandomSource random = level.getRandom();
               int radius = (Integer)ClientWindConfig.AMBIENT_RADIUS.get();
               BlockPos origin = player.blockPosition();
               boolean nether = level.dimension() == Level.NETHER;
               boolean end = level.dimension() == Level.END;
               float endStormDensity = end ? 1.0F + 0.75F * Mth.clamp(level.getThunderLevel(1.0F), 0.0F, 1.0F) : 1.0F;
               boolean twilightForest = "twilightforest".equals(level.dimension().location().getNamespace());
               SeasonalWindCompat.Snapshot season = ClientWindConfig.SEASONAL_PARTICLES_ENABLED.get() ? SeasonalWindCompat.snapshot(level) : null;

               for (int i = 0; i < samples; i++) {
                  boolean surfaceSample = !nether && random.nextFloat() < (end ? 0.85F : 0.68F);
                  boolean underCanopy = surfaceSample && twilightForest && random.nextBoolean();
                  BlockPos pos = nether
                     ? (i % 2 == 0 ? randomNetherSurfacePosition(level, origin, radius, random) : randomNearbyPosition(level, origin, radius, random))
                     : (surfaceSample ? randomSurfacePosition(level, origin, radius, random, underCanopy) : randomNearbyPosition(level, origin, radius, random));
                  if (pos != null) {
                     BlockState state = level.getBlockState(pos);
                     if (!state.isAir()) {
                        AmbientWindParticles.EmitterKind kind = classify(state, nether);
                        if (!nether
                           && surfaceSample
                           && season != null
                           && season.ecliptic()
                           && season.season() == SeasonalWindCompat.Season.WINTER
                           && (Boolean)ClientWindConfig.SEASONAL_SNOW_ENABLED.get()
                           && SeasonalWindCompat.snowCoveredAt(level, state, pos)) {
                           kind = AmbientWindParticles.EmitterKind.SNOW;
                        }

                        if (kind != AmbientWindParticles.EmitterKind.NONE
                           && (nether || surfaceSample || kind == AmbientWindParticles.EmitterKind.LEAF || kind == AmbientWindParticles.EmitterKind.GRASS)) {
                           Direction face = surfaceSample ? Direction.UP : findExposedFace(level, pos, random);
                           if (face != null) {
                              float normalized = Mth.clamp((wind - minWind) / Math.max(0.1F, 1.35F - minWind), 0.0F, 1.0F);
                              float windActivity = (float)Math.pow(normalized, 1.45);
                              float density = ((Double)ClientWindConfig.AMBIENT_DENSITY_MULTIPLIER.get()).floatValue();
                              float chance = kind.baseChance * density * endStormDensity * (0.02F + windActivity * 2.98F);
                              if (season != null && !nether) {
                                 String category = switch (kind) {
                                    case LEAF -> "canopy";
                                    case GRASS -> "grass";
                                    case SNOW -> ClientWindConfig.SEASONAL_SNOW_ENABLED.get() ? "snow" : "none";
                                    default -> "none";
                                 };
                                 chance *= SeasonalWindCompat.particleMultiplier(season, category, (Double)ClientWindConfig.SEASONAL_PARTICLES_INTENSITY.get());
                              }

                              if (!(random.nextFloat() > chance)) {
                                 double[] spawn = spawnOnFace(pos, face, random);
                                 float exposure = WindShelter.nativeEmitterExposureAt(level, spawn[0], spawn[1], spawn[2]);
                                 if (!(exposure < 0.2F) && !ParticleWaterProtection.isSubmergedAtEmitter(level, spawn[0], spawn[1], spawn[2])) {
                                    int color = kind == AmbientWindParticles.EmitterKind.SNOW
                                       ? 15529727
                                       : (
                                          kind == AmbientWindParticles.EmitterKind.LEAF
                                             ? WindFoliageColorCache.leafColor(state, level, pos, random, (Boolean)ClientWindConfig.LEAF_TEXTURE_COLORS.get())
                                             : emitterColor(level, pos, state)
                                       );
                                    float brightness = 0.84F + random.nextFloat() * 0.25F;
                                    double red = Mth.clamp((color >> 16 & 0xFF) / 255.0F * brightness, 0.0F, 1.0F);
                                    double green = Mth.clamp((color >> 8 & 0xFF) / 255.0F * brightness, 0.0F, 1.0F);
                                    double blue = Mth.clamp((color & 0xFF) / 255.0F * brightness, 0.0F, 1.0F);
                                    level.addParticle((ParticleOptions)ModParticles.AMBIENT_PIXEL.get(), spawn[0], spawn[1], spawn[2], red, green, blue);
                                    if (season != null
                                       && kind == AmbientWindParticles.EmitterKind.SNOW
                                       && (Boolean)ClientWindConfig.SEASONAL_SNOW_ENABLED.get()
                                       && season.season() == SeasonalWindCompat.Season.WINTER
                                       && wind > 0.85F
                                       && random.nextFloat() < 0.4F) {
                                       level.addParticle(
                                          (ParticleOptions)ModParticles.AMBIENT_PIXEL.get(),
                                          spawn[0] + (random.nextFloat() - 0.5F) * 0.6,
                                          spawn[1] + random.nextFloat() * 0.65,
                                          spawn[2] + (random.nextFloat() - 0.5F) * 0.6,
                                          0.91,
                                          0.95,
                                          1.0
                                       );
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static BlockPos randomSurfacePosition(ClientLevel level, BlockPos origin, int radius, RandomSource random, boolean underCanopy) {
      int x = origin.getX() + random.nextInt(radius * 2 + 1) - radius;
      int z = origin.getZ() + random.nextInt(radius * 2 + 1) - radius;
      BlockPos columnCheck = new BlockPos(x, origin.getY(), z);
      if (!level.hasChunkAt(columnCheck)) {
         return null;
      }

      int y = level.getHeight(underCanopy ? Types.MOTION_BLOCKING_NO_LEAVES : Types.WORLD_SURFACE, x, z) - 1;
      if (Math.abs(y - origin.getY()) > 16) {
         return null;
      }

      BlockPos pos = new BlockPos(x, y, z);
      return !underCanopy && level.dimension() != Level.END && !level.canSeeSky(pos.above()) ? null : pos;
   }

   private static BlockPos randomNetherSurfacePosition(ClientLevel level, BlockPos origin, int radius, RandomSource random) {
      int localRadius = Math.min(radius, 12);
      int x = origin.getX() + random.nextInt(localRadius * 2 + 1) - localRadius;
      int z = origin.getZ() + random.nextInt(localRadius * 2 + 1) - localRadius;
      int startY = origin.getY() + random.nextInt(7) + 1;
      MutableBlockPos probe = new MutableBlockPos();

      for (int step = 0; step < 9; step++) {
         probe.set(x, startY - step, z);
         if (level.isOutsideBuildHeight(probe) || !level.hasChunkAt(probe)) {
            break;
         }

         BlockState state = level.getBlockState(probe);
         if (classify(state, true) == AmbientWindParticles.EmitterKind.NETHER_DUST) {
            BlockPos above = probe.above();
            if (level.hasChunkAt(above) && level.getBlockState(above).getCollisionShape(level, above).isEmpty()) {
               return probe.immutable();
            }
         }
      }

      return null;
   }

   private static BlockPos randomNearbyPosition(ClientLevel level, BlockPos origin, int radius, RandomSource random) {
      int localRadius = Math.min(radius, 14);
      int x = origin.getX() + random.nextInt(localRadius * 2 + 1) - localRadius;
      int y = origin.getY() + random.nextInt(21) - 7;
      int z = origin.getZ() + random.nextInt(localRadius * 2 + 1) - localRadius;
      BlockPos pos = new BlockPos(x, y, z);
      return !level.isOutsideBuildHeight(pos) && level.hasChunkAt(pos) ? pos : null;
   }

   private static Direction findExposedFace(ClientLevel level, BlockPos pos, RandomSource random) {
      int start = random.nextInt(EXPOSED_FACES.length);

      for (int i = 0; i < EXPOSED_FACES.length; i++) {
         Direction direction = EXPOSED_FACES[(start + i) % EXPOSED_FACES.length];
         BlockPos beside = pos.relative(direction);
         BlockState neighbor = level.getBlockState(beside);
         if (neighbor.isAir() || neighbor.getCollisionShape(level, beside).isEmpty()) {
            return direction;
         }
      }

      return null;
   }

   private static double[] spawnOnFace(BlockPos pos, Direction face, RandomSource random) {
      double x = pos.getX() + 0.5 + face.getStepX() * 0.515;
      double y = pos.getY() + 0.5 + face.getStepY() * 0.515;
      double z = pos.getZ() + 0.5 + face.getStepZ() * 0.515;
      double a = (random.nextDouble() - 0.5) * 0.78;
      double b = (random.nextDouble() - 0.5) * 0.78;
      if (face.getStepX() != 0) {
         y += a;
         z += b;
      } else if (face.getStepY() != 0) {
         x += a;
         z += b;
      } else {
         x += a;
         y += b;
      }

      return new double[]{x, y, z};
   }

   private static int emitterColor(ClientLevel level, BlockPos pos, BlockState state) {
      int color = Minecraft.getInstance().getBlockColors().getColor(state, level, pos, 0);
      if (color == -1) {
         color = state.getMapColor(level, pos).col;
      }

      return color & 16777215;
   }

   private static AmbientWindParticles.EmitterKind classify(BlockState state, boolean nether) {
      AmbientEmitterBlocks.Kind configured = AmbientEmitterBlocks.resolve(state);
      if (configured != null) {
         return AmbientWindParticles.EmitterKind.valueOf(configured.name());
      } else if (nether && state.is(WindBlockTags.NETHER_AMBIENT_EMITTERS)) {
         return AmbientWindParticles.EmitterKind.NETHER_DUST;
      } else if (state.is(WindBlockTags.LEAF_EMITTERS)) {
         return AmbientWindParticles.EmitterKind.LEAF;
      } else if (state.is(WindBlockTags.GRASS_EMITTERS)) {
         return AmbientWindParticles.EmitterKind.GRASS;
      } else if (state.is(WindBlockTags.SNOW_EMITTERS)) {
         return AmbientWindParticles.EmitterKind.SNOW;
      } else if (state.is(WindBlockTags.SAND_EMITTERS)) {
         return AmbientWindParticles.EmitterKind.SAND;
      } else {
         return state.is(WindBlockTags.DUST_EMITTERS) ? AmbientWindParticles.EmitterKind.DUST : AmbientWindParticles.EmitterKind.NONE;
      }
   }

   private enum EmitterKind {
      NONE(0.0F),
      LEAF(0.075F),
      GRASS(0.055F),
      SNOW(0.065F),
      SAND(0.045F),
      DUST(0.032F),
      NETHER_DUST(0.065F);

      final float baseChance;

      EmitterKind(float baseChance) {
         this.baseChance = baseChance;
      }
   }
}
