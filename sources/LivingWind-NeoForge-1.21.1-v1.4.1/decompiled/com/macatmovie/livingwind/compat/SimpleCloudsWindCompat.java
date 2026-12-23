package com.macatmovie.livingwind.compat;

import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.server.WindSavedData;
import com.macatmovie.livingwind.wind.WindSnapshot;
import dev.nonamecrackers2.simpleclouds.api.SimpleCloudsAPI;
import dev.nonamecrackers2.simpleclouds.api.common.cloud.ScAPICloudType;
import dev.nonamecrackers2.simpleclouds.api.common.cloud.weather.WeatherType;
import dev.nonamecrackers2.simpleclouds.api.common.world.ScAPICloudManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.tuple.Pair;

public final class SimpleCloudsWindCompat {
   private SimpleCloudsWindCompat() {
   }

   public static WindSnapshot atPlayer(ServerPlayer player, WindSnapshot wind) {
      ServerLevel level = player.serverLevel();
      if (!level.dimensionType().hasSkyLight()) {
         return wind;
      }

      ScAPICloudManager clouds = SimpleCloudsAPI.getApi().getCloudManager(level);
      if (clouds != null && !clouds.shouldUseVanillaWeather()) {
         float x = (float)player.getX();
         float z = (float)player.getZ();
         float y = (float)player.getY();
         Pair<? extends ScAPICloudType, Float> local = clouds.getCloudTypeAtPosition(x, z);
         if (local != null && local.getLeft() != null) {
            WeatherType weather = ((ScAPICloudType)local.getLeft()).weatherType();
            float rain = weather.includesRain() ? Mth.clamp(clouds.getRainLevel(x, y, z), 0.0F, 1.0F) : 0.0F;
            float thunder = weather.includesThunder() ? Mth.clamp((0.7F - (Float)local.getRight()) / 0.1F, 0.0F, 1.0F) : 0.0F;
            if ((Boolean)WindConfig.WEATHER_STRENGTH_RANGES_ENABLED.get()) {
               WindSavedData state = WindSavedData.get(level);
               if (state.commandForcedStrengthTicksRemaining(level.getGameTime()) > 0L) {
                  return wind;
               }

               float difference = state.localWeatherRangeDifference(rain, thunder);
               float globalScale = ((Double)WindConfig.GLOBAL_STRENGTH_MULTIPLIER.get()).floatValue();
               float limit = ((Double)WindConfig.MAX_EFFECTIVE_STRENGTH.get()).floatValue() * globalScale;
               float strength = Mth.clamp(wind.strength() + difference * globalScale, 0.0F, limit);
               return new WindSnapshot(
                  strength,
                  wind.directionDegrees(),
                  wind.turbulence(),
                  wind.directionInstability(),
                  wind.gustStrength(),
                  wind.windyPeriod(),
                  wind.stormFront(),
                  wind.gameTime()
               );
            } else {
               float localBias = rain * ((Double)WindConfig.RAIN_STRENGTH_BONUS.get()).floatValue()
                  + thunder * ((Double)WindConfig.THUNDER_STRENGTH_BONUS.get()).floatValue();
               float vanillaBias = (level.isRaining() ? ((Double)WindConfig.RAIN_STRENGTH_BONUS.get()).floatValue() : 0.0F)
                  + (level.isThundering() ? ((Double)WindConfig.THUNDER_STRENGTH_BONUS.get()).floatValue() : 0.0F);
               float adjustment = (localBias - vanillaBias) * ((Double)WindConfig.GLOBAL_STRENGTH_MULTIPLIER.get()).floatValue();
               float limit = ((Double)WindConfig.MAX_EFFECTIVE_STRENGTH.get()).floatValue()
                  * ((Double)WindConfig.GLOBAL_STRENGTH_MULTIPLIER.get()).floatValue();
               float strength = Mth.clamp(wind.strength() + adjustment, 0.0F, limit);
               return new WindSnapshot(
                  strength,
                  wind.directionDegrees(),
                  wind.turbulence(),
                  wind.directionInstability(),
                  wind.gustStrength(),
                  wind.windyPeriod(),
                  wind.stormFront(),
                  wind.gameTime()
               );
            }
         } else {
            return wind;
         }
      } else {
         return wind;
      }
   }
}
