package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.client.particle.WindStreakParticle;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.registry.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class WindStreakSpawner {
   private static float spawnCredit;
   private static ClientLevel previousLevel;

   private WindStreakSpawner() {
   }

   public static void reset() {
      previousLevel = null;
      spawnCredit = 0.0F;
      WindStreakParticle.resetActiveCount();
   }

   public static void tick(ClientLevel level, Player player) {
      if (previousLevel != level) {
         previousLevel = level;
         spawnCredit = 0.0F;
         WindStreakParticle.resetActiveCount();
      }

      if (!(Boolean)ClientWindConfig.WIND_STREAKS_ENABLED.get()) {
         spawnCredit = 0.0F;
      } else {
         float wind = ClientWindState.altitudeStrength();
         float minWind = ((Double)ClientWindConfig.WIND_STREAKS_MIN_STRENGTH.get()).floatValue();
         float density = ((Double)ClientWindConfig.WIND_STREAKS_DENSITY.get()).floatValue();
         int maxActive = (Integer)ClientWindConfig.WIND_STREAKS_MAX_ACTIVE.get();
         if (!(wind < minWind) && !(density <= 0.0F) && maxActive > 0) {
            if (WindStreakParticle.activeCount() < maxActive) {
               float aboveThreshold = Math.max(0.0F, wind - minWind);
               float streaksPerSecond = 0.5F * Mth.clamp(0.85F + 4.6F * aboveThreshold, 0.0F, 8.4F);
               spawnCredit = Math.min(1.7F, spawnCredit + density * streaksPerSecond / 20.0F);
               if (!(spawnCredit < 1.0F)) {
                  spawnCredit--;
                  RandomSource random = level.getRandom();
                  Vec3 look = player.getLookAngle();
                  double horizontal = Math.hypot(look.x, look.z);
                  double forwardX = horizontal > 0.01 ? look.x / horizontal : 0.0;
                  double forwardZ = horizontal > 0.01 ? look.z / horizontal : 1.0;
                  double side = (random.nextDouble() - 0.5) * 31.0;
                  double ahead = 6.0 + random.nextDouble() * 14.0;
                  double x = player.getX() + forwardX * ahead - forwardZ * side;
                  double vertical = random.nextDouble() < 0.78 ? -4.5 + random.nextDouble() * 11.5 : 7.0 + random.nextDouble() * 7.0;
                  double y = player.getEyeY() + vertical;
                  double z = player.getZ() + forwardZ * ahead + forwardX * side;
                  BlockPos at = BlockPos.containing(x, y, z);
                  if (!level.isOutsideBuildHeight(at) && level.hasChunkAt(at)) {
                     if (level.getBlockState(at).isAir()) {
                        if (!(WindShelter.nativeEmitterExposureAt(level, x, y, z) < 0.75F)) {
                           if (!ParticleWaterProtection.isSubmergedAtEmitter(level, x, y, z)) {
                              if (Minecraft.getInstance().options.particles().get() != ParticleStatus.MINIMAL) {
                                 level.addParticle((ParticleOptions)ModParticles.WIND_STREAK.get(), x, y, z, 0.0, 0.0, 0.0);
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
