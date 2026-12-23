package snownee.snow.compat.sereneseasons;

import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import sereneseasons.api.season.Season;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.api.season.Season.SubSeason;
import sereneseasons.config.SeasonsConfig.SeasonProperties;
import sereneseasons.init.ModConfig;
import sereneseasons.init.ModTags.Biomes;
import sereneseasons.season.SeasonHooks;

public class SereneSeasonsCompat {
   public static boolean shouldMelt(Level level, BlockPos pos, Holder<Biome> biome) {
      if (!snowAndIceMeltInWarmBiomes(level.dimension(), biome)) {
         return false;
      }

      SubSeason subSeason = SeasonHelper.getSeasonState(level).getSubSeason();
      SeasonProperties meltInfo = ModConfig.seasons.getSeasonProperties(subSeason);
      return meltInfo == null ? false : meltInfo.meltChance() > 0.0F && meltInfo.meltRolls() > 0 && !coldEnoughToSnow(level, pos, biome);
   }

   public static boolean snowAndIceMeltInWarmBiomes(ResourceKey<Level> dimension, Holder<Biome> biome) {
      if (!ModConfig.seasons.generateSnowAndIce) {
         return false;
      } else {
         return biome.is(Biomes.BLACKLISTED_BIOMES) ? false : ModConfig.seasons.isDimensionWhitelisted(dimension);
      }
   }

   public static boolean coldEnoughToSnow(LevelReader level, BlockPos pos, Holder<Biome> biome) {
      return SeasonHooks.getPrecipitationAtTickIceAndSnowHook(level, (Biome)biome.value(), pos) == Precipitation.SNOW;
   }

   public static boolean isWinter(Level level, BlockPos pos, Holder<Biome> biome) {
      return !isSeasonal(level.dimension(), biome) ? false : SeasonHelper.getSeasonState(level).getSeason() == Season.WINTER;
   }

   public static boolean isSeasonal(ResourceKey<Level> dimension, Holder<Biome> biome) {
      return !biome.is(Biomes.BLACKLISTED_BIOMES) && !biome.is(Biomes.TROPICAL_BIOMES) && ModConfig.seasons.isDimensionWhitelisted(dimension);
   }

   public static boolean weatherTick(ServerLevel level, BooleanSupplier action) {
      if (!ModConfig.seasons.isDimensionWhitelisted(level.dimension())) {
         return false;
      }

      SubSeason subSeason = SeasonHelper.getSeasonState(level).getSubSeason();
      if (subSeason.getSeason() == Season.WINTER) {
         return action.getAsBoolean();
      }

      SeasonProperties meltInfo = ModConfig.seasons.getSeasonProperties(subSeason);
      if (meltInfo == null) {
         return action.getAsBoolean();
      }

      int meltRolls = meltInfo.meltRolls();
      if (meltRolls == 0) {
         return false;
      }

      float meltChance = meltInfo.meltChance() * 0.01F;
      if (meltChance == 0.0F) {
         return false;
      }

      boolean result = false;

      for (int i = 0; i < meltRolls; i++) {
         if (level.random.nextFloat() < meltChance && action.getAsBoolean()) {
            result = true;
         }
      }

      return result;
   }
}
