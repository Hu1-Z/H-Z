package dev.imb11.fog.client.util.math;

import net.minecraft.util.Mth;

public class MathUtil {
   public static int clamp(int value, int min, int max) {
      if (value < min) {
         value = min;
      } else if (value > max) {
         value = max;
      }

      return value;
   }

   public static float cube(float value) {
      return value * value * value;
   }

   public static int lerp(int start, int end, float t) {
      return Math.round(start * (1.0F - t) + end * t);
   }

   public static float lerp(float start, float end, float t) {
      return start * (1.0F - t) + end * t;
   }

   public static float mapRange(float fromMin, float fromMax, float toMin, float toMax, float value) {
      return toMin + (Mth.clamp(value, fromMin, fromMax) - fromMin) * (toMax - toMin) / (fromMax - fromMin);
   }
}
