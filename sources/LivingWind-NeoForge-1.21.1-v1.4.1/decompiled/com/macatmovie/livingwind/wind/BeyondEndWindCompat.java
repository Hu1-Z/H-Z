package com.macatmovie.livingwind.wind;

import com.macatmovie.livingwind.config.WindConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public final class BeyondEndWindCompat {
   public static final ResourceKey<Biome> LUSTROUS_ECHOES = ResourceKey.create(Registries.BIOME, ResourceLocation.tryParse("the_beyond:lustrous_echoes"));
   private static volatile boolean installedAndEnabled;
   private static volatile float biomeWindMultiplier = 1.0F;
   private static volatile float stormWindMultiplier = 1.0F;

   private BeyondEndWindCompat() {
   }

   public static void configure(boolean available, float biomeMultiplier, float stormMultiplier) {
      biomeWindMultiplier = Mth.clamp(biomeMultiplier, 0.0F, 3.0F);
      stormWindMultiplier = Mth.clamp(stormMultiplier, 0.0F, 3.0F);
      installedAndEnabled = available;
   }

   public static boolean scopedEnd(ServerLevel level) {
      return installedAndEnabled
         && level.dimension() == Level.END
         && WindConfig.END_WIND_MODE.get() == WindConfig.EndWindMode.DISABLED
         && !WindDimensionSettings.hasExplicitEndRule();
   }

   public static WindSnapshot at(ServerLevel level, BlockPos pos, WindSnapshot raw) {
      if (!scopedEnd(level)) {
         return raw;
      }

      float base = Math.max(0.0F, raw.strength());
      boolean breezyBiome = level.getBiome(pos).is(LUSTROUS_ECHOES);
      float breeze = breezyBiome ? Math.max(0.12F, Math.min(0.55F, base * 0.6F)) * biomeWindMultiplier : 0.0F;
      float stormProgress = Mth.clamp(level.getThunderLevel(1.0F), 0.0F, 1.0F);
      float storm = Math.max(0.85F, base) * stormWindMultiplier;
      float strength = Mth.lerp(stormProgress, breeze, Math.max(breeze, storm));
      return withStrength(raw, Mth.clamp(strength, 0.0F, 2.5F));
   }

   public static WindSnapshot global(ServerLevel level, WindSnapshot raw) {
      if (!scopedEnd(level)) {
         return raw;
      }

      float stormProgress = Mth.clamp(level.getThunderLevel(1.0F), 0.0F, 1.0F);
      if (stormProgress <= 0.001F) {
         return WindDimensionBlacklist.calm(level.getGameTime());
      }

      float storm = Math.max(0.85F, Math.max(0.0F, raw.strength())) * stormWindMultiplier;
      return withStrength(raw, Mth.clamp(storm * stormProgress, 0.0F, 2.5F));
   }

   private static WindSnapshot withStrength(WindSnapshot wind, float strength) {
      return new WindSnapshot(
         strength,
         wind.directionDegrees(),
         wind.turbulence(),
         wind.directionInstability(),
         strength <= 0.0F ? 0.0F : wind.gustStrength(),
         wind.windyPeriod(),
         wind.stormFront(),
         wind.gameTime()
      );
   }
}
