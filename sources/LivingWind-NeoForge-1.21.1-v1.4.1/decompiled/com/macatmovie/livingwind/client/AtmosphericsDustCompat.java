package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.client.access.WindParticleAccess;
import com.macatmovie.livingwind.wind.WindMath;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.particle.Particle;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public final class AtmosphericsDustCompat {
   private AtmosphericsDustCompat() {
   }

   public static boolean isDustParticle(@Nullable ResourceLocation id) {
      if (id != null && "atmospherics".equals(id.getNamespace())) {
         return switch (id.getPath()) {
            case "desert_dust", "desert_dust_ground", "desert_sandstorm", "desert_sandstorm_ground", "desert_sandstorm_feet", "desert_sandstorm_haze", "desert_sandstorm_surface" -> true;
            default -> false;
         };
      } else {
         return false;
      }
   }

   public static boolean shouldSpawn(@Nullable ResourceLocation id, double x, double y, double z) {
      if (!isDustParticle(id) || !ParticleWindFilter.allowsAtmosphericsDustSteering(id, null)) {
         return true;
      }

      if (ClientWindState.hasServerState() && !ClientWindState.dimensionWindDisabled()) {
         float strength = ClientWindState.strengthAt(x, y, z);
         if (strength < 0.5F) {
            return false;
         }

         if (strength >= 1.0F) {
            return true;
         }

         float density = 0.1F + (strength - 0.5F) * 1.8F;
         return ThreadLocalRandom.current().nextFloat() < density;
      } else {
         return false;
      }
   }

   public static double replacementX(@Nullable ResourceLocation id, Particle particle) {
      return replacement(id, particle, true);
   }

   public static double replacementZ(@Nullable ResourceLocation id, Particle particle) {
      return replacement(id, particle, false);
   }

   private static double replacement(@Nullable ResourceLocation id, Particle particle, boolean xAxis) {
      if (ClientWindState.hasServerState()
         && !ClientWindState.dimensionWindDisabled()
         && ParticleWindFilter.allowsAtmosphericsDustSteering(id, particle)
         && particle instanceof WindParticleAccess access) {
         double x = access.livingwind$getPositionX();
         double y = access.livingwind$getPositionY();
         double z = access.livingwind$getPositionZ();
         if (ParticleWaterProtection.isSubmerged(x, y, z)) {
            return 0.0;
         }

         double nativeSpeed = Math.hypot(access.livingwind$getVelocityX(), access.livingwind$getVelocityZ());
         if (!Double.isFinite(nativeSpeed)) {
            return Double.NaN;
         }

         float strength = ClientWindState.strengthAt(x, y, z);
         float exposure = WindShelter.weatherExposureAt(x, y, z);
         double speed = nativeSpeed * Math.min(2.5F, Math.max(0.0F, strength / 0.8F)) * exposure;
         float direction = ClientWindState.directionDegrees();
         return xAxis ? WindMath.windX((float)speed, direction) : WindMath.windZ((float)speed, direction);
      } else {
         return Double.NaN;
      }
   }
}
