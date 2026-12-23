package com.macatmovie.livingwind.wind;

import com.macatmovie.livingwind.config.WindConfig;

public final class WeatherWindProfiles {
   private WeatherWindProfiles() {
   }

   public static float position(float ordinaryWind, float ordinaryMidpoint, float fluctuation) {
      float span = Math.max(0.2F, ordinaryMidpoint);
      return clamp(0.5F + (ordinaryWind - ordinaryMidpoint) * clamp(fluctuation, 0.0F, 1.0F) / span);
   }

   public static float sample(float position, float rain, float thunder) {
      float clear = inRange(position, (Double)WindConfig.CLEAR_WEATHER_MIN_STRENGTH.get(), (Double)WindConfig.CLEAR_WEATHER_MAX_STRENGTH.get());
      float wet = inRange(position, (Double)WindConfig.RAIN_WEATHER_MIN_STRENGTH.get(), (Double)WindConfig.RAIN_WEATHER_MAX_STRENGTH.get());
      float storm = inRange(position, (Double)WindConfig.THUNDER_WEATHER_MIN_STRENGTH.get(), (Double)WindConfig.THUNDER_WEATHER_MAX_STRENGTH.get());
      return interpolate(clear, wet, storm, rain, thunder);
   }

   public static float interpolate(float clear, float rainValue, float thunderValue, float rain, float thunder) {
      float wet = lerp(clamp(rain), clear, rainValue);
      return lerp(clamp(thunder), wet, thunderValue);
   }

   public static float inRange(float position, double first, double second) {
      float low = (float)Math.min(first, second);
      float high = (float)Math.max(first, second);
      return lerp(clamp(position), low, high);
   }

   public static float clamp(float value) {
      return clamp(value, 0.0F, 1.0F);
   }

   private static float clamp(float value, float low, float high) {
      return Math.max(low, Math.min(high, value));
   }

   private static float lerp(float amount, float start, float end) {
      return start + amount * (end - start);
   }
}
