package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.client.access.WindParticleAccess;
import com.macatmovie.livingwind.config.ClientWindConfig;
import net.minecraft.util.Mth;

public final class AdvancedChimneysSmokeWind {
   private static final double SMOKE_SPEED_PER_STRENGTH = 0.15;

   private AdvancedChimneysSmokeWind() {
   }

   public static boolean active() {
      return (Boolean)ClientWindConfig.ADVANCED_CHIMNEYS_WIND_COMPAT.get() && ClientWindState.hasServerState();
   }

   public static float exposure(WindParticleAccess particle) {
      double x = particle.livingwind$getPositionX();
      double y = particle.livingwind$getPositionY();
      double z = particle.livingwind$getPositionZ();
      if (ParticleWaterProtection.isSubmerged(x, y, z)) {
         return 0.0F;
      }

      float measured = WindShelter.trackedParticleExposureAt(x, y, z);
      int now = WindShelter.shelterTick();
      int bx = Mth.floor(x);
      int by = Mth.floor(y);
      int bz = Mth.floor(z);
      if (measured >= 0.0F && measured < 0.2F) {
         particle.livingwind$rememberSheltered(now, bx, by, bz);
      }

      return ParticleShelterContinuity.resolve(
         measured,
         now,
         particle.livingwind$getLastShelteredTick(),
         bx,
         by,
         bz,
         particle.livingwind$getLastShelteredX(),
         particle.livingwind$getLastShelteredY(),
         particle.livingwind$getLastShelteredZ()
      );
   }

   public static double targetX(float exposure) {
      return ClientWindState.altitudeWindX() * 0.15 * exposure;
   }

   public static double targetZ(float exposure) {
      return ClientWindState.altitudeWindZ() * 0.15 * exposure;
   }
}
