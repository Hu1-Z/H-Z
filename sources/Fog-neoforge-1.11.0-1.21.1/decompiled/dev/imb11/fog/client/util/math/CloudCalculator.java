package dev.imb11.fog.client.util.math;

public class CloudCalculator {
   public static float getCloudColor(long worldTime) {
      float dayColor = 1.0F;
      float nightColor = 0.25F;
      float cloudColor;
      if (worldTime < 10000L) {
         cloudColor = dayColor;
      } else if (worldTime < 11000L) {
         cloudColor = dayColor;
      } else if (worldTime < 13000L) {
         float t = (float)(worldTime - 11000L) / 2000.0F;
         cloudColor = MathUtil.lerp(dayColor, nightColor, t);
      } else if (worldTime < 22000L) {
         cloudColor = nightColor;
      } else if (worldTime < 23000L) {
         float t = (float)(worldTime - 22000L) / 1000.0F;
         cloudColor = MathUtil.lerp(nightColor, dayColor, t);
      } else {
         cloudColor = dayColor;
      }

      return cloudColor;
   }
}
