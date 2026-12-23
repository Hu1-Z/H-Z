package com.macatmovie.livingwind.wind;

import com.macatmovie.livingwind.config.WindConfig;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;

public final class EntityWindWeather {
   private static final Map<ServerLevel, EntityWindWeather.CachedMultiplier> SERVER_CACHE = new WeakHashMap<>();

   private EntityWindWeather() {
   }

   public static double serverMultiplier(ServerLevel level) {
      EntityWindWeather.CachedMultiplier cached = SERVER_CACHE.computeIfAbsent(level, unused -> new EntityWindWeather.CachedMultiplier());
      long tick = level.getGameTime();
      if (cached.tick != tick) {
         cached.value = interpolate(
            (Double)WindConfig.ENTITY_WIND_CLEAR_WEATHER_MULTIPLIER.get(),
            (Double)WindConfig.ENTITY_WIND_RAIN_MULTIPLIER.get(),
            (Double)WindConfig.ENTITY_WIND_THUNDER_MULTIPLIER.get(),
            level.getRainLevel(1.0F),
            level.getThunderLevel(1.0F)
         );
         cached.tick = tick;
      }

      return cached.value;
   }

   public static double interpolate(double clear, double rain, double thunder, float rainLevel, float thunderLevel) {
      double rainFade = Math.max(0.0, Math.min(1.0, rainLevel));
      double thunderFade = Math.max(0.0, Math.min(1.0, thunderLevel));
      double wet = clear + (rain - clear) * rainFade;
      return wet + (thunder - wet) * thunderFade;
   }

   private static final class CachedMultiplier {
      long tick = Long.MIN_VALUE;
      double value = 1.0;
   }
}
