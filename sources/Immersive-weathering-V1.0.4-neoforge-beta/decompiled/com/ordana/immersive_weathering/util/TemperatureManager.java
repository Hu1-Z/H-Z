package com.ordana.immersive_weathering.util;

import com.ordana.immersive_weathering.reg.ModTags;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public class TemperatureManager {
   public static boolean snowGrowthCanGrowSnowyBlock(BlockPos pos, Supplier<Holder<Biome>> biome) {
      return ((Biome)biome.get().value()).coldEnoughToSnow(pos);
   }

   public static boolean canSnowMelt(BlockPos pos, Level level) {
      Holder<Biome> biome = level.getBiome(pos);
      return ((Biome)biome.value()).warmEnoughToRain(pos);
   }

   public static boolean hasSandstorm(ServerLevel level, BlockPos pos) {
      return level.isRaining() && level.getBiome(pos).is(ModTags.HAS_SANDSTORM);
   }
}
