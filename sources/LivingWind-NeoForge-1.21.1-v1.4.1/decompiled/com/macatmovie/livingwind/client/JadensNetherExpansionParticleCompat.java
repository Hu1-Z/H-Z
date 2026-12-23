package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.client.access.WindParticleAccess;
import com.macatmovie.livingwind.wind.WindMath;
import net.minecraft.client.particle.Particle;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public final class JadensNetherExpansionParticleCompat {
   private JadensNetherExpansionParticleCompat() {
   }

   public static boolean isJneAtmosphericParticle(@Nullable ResourceLocation id) {
      if (id != null && "netherexp".equals(id.getNamespace())) {
         return switch (id.getPath()) {
            case "black_flake", "black_flake_world", "cold_fog" -> true;
            default -> false;
         };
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
      if (isJneAtmosphericParticle(id)
         && ClientWindState.hasServerState()
         && !ClientWindState.dimensionWindDisabled()
         && ParticleWindFilter.allowsJneSteering(id, particle)
         && particle instanceof WindParticleAccess access) {
         double px = access.livingwind$getPositionX();
         double py = access.livingwind$getPositionY();
         double pz = access.livingwind$getPositionZ();
         if (ParticleWaterProtection.isSubmerged(px, py, pz)) {
            return 0.0;
         }

         float strength = ClientWindState.strengthAt(px, py, pz);
         float exposure = WindShelter.weatherExposureAt(px, py, pz);
         float baseSpeed = "cold_fog".equals(id.getPath()) ? 0.62F : ("black_flake_world".equals(id.getPath()) ? 0.46F : 0.42F);
         float speed = baseSpeed * Math.min(2.25F, Math.max(0.0F, strength / 1.35F)) * exposure;
         return xAxis ? WindMath.windX(speed, ClientWindState.directionDegrees()) : WindMath.windZ(speed, ClientWindState.directionDegrees());
      } else {
         return Double.NaN;
      }
   }
}
