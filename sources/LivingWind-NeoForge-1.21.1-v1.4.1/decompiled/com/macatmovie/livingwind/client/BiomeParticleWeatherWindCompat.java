package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.client.access.WindParticleAccess;
import com.macatmovie.livingwind.wind.WindMath;
import net.minecraft.client.particle.Particle;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public final class BiomeParticleWeatherWindCompat {
   private BiomeParticleWeatherWindCompat() {
   }

   private static float baseSpeed(@Nullable ResourceLocation id) {
      if (id == null) {
         return Float.NaN;
      }

      return switch (id.getNamespace()) {
         case "impactfulweather" -> {
            switch (id.getPath()) {
               case "rain":
               case "heavyrain":
               case "heavyrainext":
                  yield 0.45F;
               case "snow":
                  yield 0.16F;
               case "blizzardsnow":
                  yield 1.1F;
               case "sandmote":
               case "redsandmote":
                  yield 0.72F;
               case "tumblebush":
                  yield 0.4F;
               default:
                  yield Float.NaN;
            }
         }
         case "biomeparticleweather" -> {
            switch (id.getPath()) {
               case "rain":
               case "rain_trail":
                  yield 0.3F;
               case "snow":
                  yield 0.15F;
               case "blizzard_snow":
                  yield 0.9F;
               case "wind":
               case "blizzard_wind":
                  yield 0.6F;
               case "sand_mote":
               case "red_sand_mote":
                  yield 0.6F;
               case "tumble_bush":
                  yield 0.38F;
               default:
                  yield Float.NaN;
            }
         }
         default -> Float.NaN;
      };
   }

   public static boolean isWeatherParticle(@Nullable ResourceLocation id) {
      return !Float.isNaN(baseSpeed(id));
   }

   public static double replacementX(@Nullable ResourceLocation id, Particle particle) {
      return replacement(id, particle, true);
   }

   public static double replacementZ(@Nullable ResourceLocation id, Particle particle) {
      return replacement(id, particle, false);
   }

   private static double replacement(@Nullable ResourceLocation id, Particle particle, boolean xAxis) {
      if (!ParticleWindFilter.allowsBiomeParticleWeatherSteering(id, particle)) {
         return Double.NaN;
      }

      WindParticleAccess access = (WindParticleAccess)particle;
      double x = access.livingwind$getPositionX();
      double y = access.livingwind$getPositionY();
      double z = access.livingwind$getPositionZ();
      if (ParticleWaterProtection.isSubmerged(x, y, z)) {
         return 0.0;
      }

      float exposure = WindShelter.weatherExposureAt(x, y, z);
      if (exposure <= 0.0F) {
         return 0.0;
      }

      float localWind = ClientWindState.strengthAt(x, y, z);
      float speed = baseSpeed(id)
         * ParticleWindFilter.biomeParticleWeatherMultiplier()
         * ParticleWindFilter.biomeParticleWeatherParticleResponse(id)
         * exposure;
      return xAxis
         ? WindMath.windX(localWind, ClientWindState.directionDegrees()) * speed
         : WindMath.windZ(localWind, ClientWindState.directionDegrees()) * speed;
   }
}
