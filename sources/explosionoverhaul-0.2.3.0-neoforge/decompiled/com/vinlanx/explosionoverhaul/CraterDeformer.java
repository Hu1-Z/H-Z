package com.vinlanx.explosionoverhaul;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class CraterDeformer {
   public static Set<BlockPos> getCraterBlocks(ServerLevel level, Vec3 explosionPos, float power) {
      double multiplier = (Double)Config.COMMON.craterSizeMultiplier.get();
      double baseRadius = calculateRadius(power);
      double finalRadius = baseRadius * multiplier;
      if (finalRadius <= 0.0) {
         return new HashSet<>();
      }

      Set<BlockPos> blocksToDestroy = new HashSet<>();
      if (power >= 40.0F) {
         double coreRatio = (Double)Config.COMMON.craterCoreRatio.get();
         double coreRadius = finalRadius * coreRatio;
         int searchRadius = (int)Math.ceil(finalRadius);
         BlockPos centerPos = BlockPos.containing(explosionPos);
         RandomSource random = level.getRandom();

         for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int y = -searchRadius; y <= searchRadius; y++) {
               for (int z = -searchRadius; z <= searchRadius; z++) {
                  BlockPos currentPos = centerPos.offset(x, y, z);
                  double distanceToCenter = Math.sqrt(currentPos.distSqr(centerPos));
                  double noise = 1.0 - random.nextDouble() * 0.3;
                  if (distanceToCenter <= coreRadius * noise && level.isLoaded(currentPos) && !level.isOutsideBuildHeight(currentPos)) {
                     BlockState state = level.getBlockState(currentPos);
                     Block block = state.getBlock();
                     float resistance = state.getDestroySpeed(level, currentPos);
                     if (!state.isAir()
                        && !(resistance < 0.0F)
                        && !(resistance > calculateMaxResistance(power))
                        && block != Blocks.ANCIENT_DEBRIS
                        && !ExplosionOverhaul.isBlockBlacklisted(block)) {
                        blocksToDestroy.add(currentPos);
                     }
                  }
               }
            }
         }

         int numberOfRays = (int)Math.max(200.0, Math.min(25000.0, finalRadius * 75.0));
         float rayEnergy = (float)(power * 4.0F * multiplier);
         double goldenRatio = (1.0 + Math.sqrt(5.0)) / 2.0;
         double angleIncrement = (Math.PI * 2) * goldenRatio;
         double stepIncrement = 0.4;

         for (int i = 0; i < numberOfRays; i++) {
            double t = (double)i / numberOfRays;
            double inclination = Math.acos(1.0 - 2.0 * t);
            double azimuth = angleIncrement * i;
            Vec3 rayDirection = new Vec3(Math.cos(azimuth) * Math.sin(inclination), Math.sin(azimuth) * Math.sin(inclination), Math.cos(inclination))
               .normalize();
            float currentEnergy = rayEnergy * (0.75F + level.getRandom().nextFloat() * 0.5F);
            BlockPos lastPos = null;

            for (double step = coreRadius * 0.8; step < finalRadius; step += 0.4) {
               BlockPos currentPos = BlockPos.containing(explosionPos.add(rayDirection.scale(step)));
               if (!currentPos.equals(lastPos) && level.isLoaded(currentPos) && !level.isOutsideBuildHeight(currentPos)) {
                  lastPos = currentPos;
                  BlockState state = level.getBlockState(currentPos);
                  Block block = state.getBlock();
                  if (!state.isAir() && block != Blocks.ANCIENT_DEBRIS && !ExplosionOverhaul.isBlockBlacklisted(block)) {
                     float resistance = state.getDestroySpeed(level, currentPos);
                     if (resistance < 0.0F
                        || resistance > calculateMaxResistance(power)
                        || block == Blocks.ANCIENT_DEBRIS
                        || ExplosionOverhaul.isBlockBlacklisted(block)) {
                        break;
                     }

                     currentEnergy -= resistance + 0.3F;
                     if (!(currentEnergy > 0.0F)) {
                        break;
                     }

                     blocksToDestroy.add(currentPos);
                  }
               }
            }
         }
      } else {
         int numberOfRays = (int)Math.max(200.0, Math.min(75000.0, finalRadius * 150.0));
         float rayEnergy = (float)(power * 7.5F * multiplier);
         double goldenRatio = (1.0 + Math.sqrt(5.0)) / 2.0;
         double angleIncrement = (Math.PI * 2) * goldenRatio;
         double stepIncrement = 0.4;
         RandomSource random = level.getRandom();

         for (int i = 0; i < numberOfRays; i++) {
            double t = (double)i / numberOfRays;
            double inclination = Math.acos(1.0 - 2.0 * t);
            double azimuth = angleIncrement * i;
            Vec3 rayDirection = new Vec3(Math.cos(azimuth) * Math.sin(inclination), Math.sin(azimuth) * Math.sin(inclination), Math.cos(inclination))
               .normalize();
            float currentEnergy = rayEnergy * (0.75F + random.nextFloat() * 0.5F);
            BlockPos lastPos = null;

            for (double step = 0.0; step < finalRadius; step += 0.4) {
               BlockPos currentPos = BlockPos.containing(explosionPos.add(rayDirection.scale(step)));
               if (!currentPos.equals(lastPos) && level.isLoaded(currentPos) && !level.isOutsideBuildHeight(currentPos)) {
                  lastPos = currentPos;
                  BlockState state = level.getBlockState(currentPos);
                  Block block = state.getBlock();
                  if (!state.isAir() && block != Blocks.ANCIENT_DEBRIS && !ExplosionOverhaul.isBlockBlacklisted(block)) {
                     float resistance = state.getDestroySpeed(level, currentPos);
                     if (resistance < 0.0F
                        || resistance > calculateMaxResistance(power)
                        || block == Blocks.ANCIENT_DEBRIS
                        || ExplosionOverhaul.isBlockBlacklisted(block)) {
                        break;
                     }

                     currentEnergy -= resistance + 0.3F;
                     if (!(currentEnergy > 0.0F)) {
                        break;
                     }

                     blocksToDestroy.add(currentPos);
                  }
               }
            }
         }
      }

      return blocksToDestroy;
   }

   public static float calculateRadius(float power) {
      float baseRadius;
      if (power <= 4.0F) {
         baseRadius = Mth.lerp(power / 4.0F, 2.0F, 6.0F);
      } else if (power <= 50.0F) {
         baseRadius = Mth.lerp((power - 4.0F) / 46.0F, 6.0F, 60.0F);
      } else {
         baseRadius = 60.0F + (power - 50.0F) * 1.5F;
      }

      return baseRadius * 0.5F;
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

   public static void apply(ServerLevel level, Vec3 explosionPos, float power) {
      if (power >= 40.0F) {
         applyLargeExplosionLogic(level, explosionPos, power);
      } else {
         applySmallExplosionLogic(level, explosionPos, power);
      }
   }

   private static void applyLargeExplosionLogic(ServerLevel level, Vec3 explosionPos, float power) {
      RandomSource random = level.getRandom();
      double multiplier = (Double)Config.COMMON.craterSizeMultiplier.get();
      double baseRadius = calculateRadius(power);
      double finalRadius = baseRadius * multiplier;
      if (!(finalRadius <= 0.0)) {
         Set<BlockPos> blocksToDestroy = new HashSet<>();
         Set<BlockPos> blocksToLaunch = new HashSet<>();
         double coreRatio = (Double)Config.COMMON.craterCoreRatio.get();
         double coreRadius = finalRadius * coreRatio;
         int searchRadius = (int)Math.ceil(finalRadius);
         BlockPos centerPos = BlockPos.containing(explosionPos);

         for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int y = -searchRadius; y <= searchRadius; y++) {
               for (int z = -searchRadius; z <= searchRadius; z++) {
                  BlockPos currentPos = centerPos.offset(x, y, z);
                  double distanceToCenter = Math.sqrt(currentPos.distSqr(centerPos));
                  double noise = 1.0 - random.nextDouble() * 0.3;
                  if (distanceToCenter <= coreRadius * noise && level.isLoaded(currentPos) && !level.isOutsideBuildHeight(currentPos)) {
                     BlockState state = level.getBlockState(currentPos);
                     Block block = state.getBlock();
                     float resistance = state.getDestroySpeed(level, currentPos);
                     if (!state.isAir()
                        && !(resistance < 0.0F)
                        && !(resistance > calculateMaxResistance(power))
                        && block != Blocks.ANCIENT_DEBRIS
                        && !ExplosionOverhaul.isBlockBlacklisted(block)) {
                        blocksToDestroy.add(currentPos);
                        if (distanceToCenter < coreRadius * 0.4) {
                           blocksToLaunch.add(currentPos);
                        }
                     }
                  }
               }
            }
         }

         int numberOfRays = (int)Math.max(200.0, Math.min(25000.0, finalRadius * 75.0));
         float rayEnergy = (float)(power * 4.0F * multiplier);
         double goldenRatio = (1.0 + Math.sqrt(5.0)) / 2.0;
         double angleIncrement = (Math.PI * 2) * goldenRatio;
         double stepIncrement = 0.4;

         for (int i = 0; i < numberOfRays; i++) {
            double t = (double)i / numberOfRays;
            double inclination = Math.acos(1.0 - 2.0 * t);
            double azimuth = angleIncrement * i;
            Vec3 rayDirection = new Vec3(Math.cos(azimuth) * Math.sin(inclination), Math.sin(azimuth) * Math.sin(inclination), Math.cos(inclination))
               .normalize();
            float currentEnergy = rayEnergy * (0.75F + random.nextFloat() * 0.5F);
            BlockPos lastPos = null;

            for (double step = coreRadius * 0.8; step < finalRadius; step += 0.4) {
               BlockPos currentPos = BlockPos.containing(explosionPos.add(rayDirection.scale(step)));
               if (!currentPos.equals(lastPos) && level.isLoaded(currentPos) && !level.isOutsideBuildHeight(currentPos)) {
                  lastPos = currentPos;
                  BlockState state = level.getBlockState(currentPos);
                  Block block = state.getBlock();
                  if (!state.isAir() && block != Blocks.ANCIENT_DEBRIS && !ExplosionOverhaul.isBlockBlacklisted(block)) {
                     float resistance = state.getDestroySpeed(level, currentPos);
                     if (resistance < 0.0F
                        || resistance > calculateMaxResistance(power)
                        || block == Blocks.ANCIENT_DEBRIS
                        || ExplosionOverhaul.isBlockBlacklisted(block)) {
                        break;
                     }

                     currentEnergy -= resistance + 0.3F;
                     if (!(currentEnergy > 0.0F)) {
                        break;
                     }

                     blocksToDestroy.add(currentPos);
                  }
               }
            }
         }

         finalizeExplosion(level, explosionPos, power, blocksToDestroy, blocksToLaunch);
      }
   }

   private static void applySmallExplosionLogic(ServerLevel level, Vec3 explosionPos, float power) {
      RandomSource random = level.getRandom();
      double multiplier = (Double)Config.COMMON.craterSizeMultiplier.get();
      double baseRadius = calculateRadius(power);
      double finalRadius = baseRadius * multiplier;
      if (!(finalRadius <= 0.0)) {
         int numberOfRays = (int)Math.max(200.0, Math.min(75000.0, finalRadius * 150.0));
         float rayEnergy = (float)(power * 7.5F * multiplier);
         Set<BlockPos> blocksToDestroy = new HashSet<>();
         Set<BlockPos> blocksToLaunch = new HashSet<>();
         double goldenRatio = (1.0 + Math.sqrt(5.0)) / 2.0;
         double angleIncrement = (Math.PI * 2) * goldenRatio;
         double stepIncrement = 0.4;

         for (int i = 0; i < numberOfRays; i++) {
            double t = (double)i / numberOfRays;
            double inclination = Math.acos(1.0 - 2.0 * t);
            double azimuth = angleIncrement * i;
            Vec3 rayDirection = new Vec3(Math.cos(azimuth) * Math.sin(inclination), Math.sin(azimuth) * Math.sin(inclination), Math.cos(inclination))
               .normalize();
            float currentEnergy = rayEnergy * (0.75F + random.nextFloat() * 0.5F);
            BlockPos lastPos = null;

            for (double step = 0.0; step < finalRadius; step += 0.4) {
               BlockPos currentPos = BlockPos.containing(explosionPos.add(rayDirection.scale(step)));
               if (!currentPos.equals(lastPos) && level.isLoaded(currentPos) && !level.isOutsideBuildHeight(currentPos)) {
                  lastPos = currentPos;
                  BlockState state = level.getBlockState(currentPos);
                  Block block = state.getBlock();
                  if (!state.isAir() && block != Blocks.ANCIENT_DEBRIS && !ExplosionOverhaul.isBlockBlacklisted(block)) {
                     float resistance = state.getDestroySpeed(level, currentPos);
                     if (resistance < 0.0F
                        || resistance > calculateMaxResistance(power)
                        || block == Blocks.ANCIENT_DEBRIS
                        || ExplosionOverhaul.isBlockBlacklisted(block)) {
                        break;
                     }

                     currentEnergy -= resistance + 0.3F;
                     if (!(currentEnergy > 0.0F)) {
                        break;
                     }

                     blocksToDestroy.add(currentPos);
                     if (step < finalRadius * 0.3) {
                        blocksToLaunch.add(currentPos);
                     }
                  }
               }
            }
         }

         finalizeExplosion(level, explosionPos, power, blocksToDestroy, blocksToLaunch);
      }
   }

   private static void finalizeExplosion(ServerLevel level, Vec3 explosionPos, float power, Set<BlockPos> blocksToDestroy, Set<BlockPos> blocksToLaunch) {
      RandomSource random = level.getRandom();
      level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, explosionPos.x, explosionPos.y, explosionPos.z, 1, 0.0, 0.0, 0.0, 0.0);
      boolean allowFallingBlocks = power <= 20.0F && (Boolean)Config.COMMON.enableFallingBlocks.get();
      if (allowFallingBlocks) {
         for (BlockPos posToLaunch : blocksToLaunch) {
            if (random.nextDouble() < 0.35) {
               FallingBlockEntity falling = FallingBlockEntity.fall(level, posToLaunch, level.getBlockState(posToLaunch));
               falling.setPos(posToLaunch.getX() + 0.5, posToLaunch.getY() + 0.5, posToLaunch.getZ() + 0.5);
               Vec3 motionDir = Vec3.atCenterOf(posToLaunch).subtract(explosionPos).normalize();
               double powerMul = 0.5 + random.nextDouble() * 0.8;
               falling.setDeltaMovement(
                  motionDir.x * powerMul + (random.nextDouble() - 0.5) * 0.4,
                  motionDir.y * powerMul + 0.5 + random.nextDouble() * 0.4,
                  motionDir.z * powerMul + (random.nextDouble() - 0.5) * 0.4
               );
            }
         }
      }

      for (BlockPos posToDestroy : blocksToDestroy) {
         level.setBlock(posToDestroy, Blocks.AIR.defaultBlockState(), 3);
      }
   }
}
