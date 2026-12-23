package com.macatmovie.livingwind.wind;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

public final class WindBiomeModifiers {
   public static final ResourceKey<Biome> BLACK_ICE_GLACIERS = ResourceKey.create(Registries.BIOME, ResourceLocation.tryParse("netherexp:black_ice_glaciers"));

   private WindBiomeModifiers() {
   }

   public static float apply(float atmosphericStrength, float glacierWeight) {
      float weight = Math.max(0.0F, Math.min(1.0F, glacierWeight));
      if (weight != 0.0F && Float.isFinite(atmosphericStrength)) {
         float glacierStrength = Math.max(1.35F, Math.min(2.65F, atmosphericStrength * 1.65F));
         return atmosphericStrength + (glacierStrength - atmosphericStrength) * weight;
      } else {
         return atmosphericStrength;
      }
   }
}
