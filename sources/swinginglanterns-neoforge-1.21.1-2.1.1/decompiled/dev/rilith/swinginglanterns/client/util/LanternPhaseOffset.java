package dev.rilith.swinginglanterns.client.util;

public final class LanternPhaseOffset {
   private LanternPhaseOffset() {
   }

   public static float forPosition(int x, int y, int z) {
      long value = coordinateHash(x, y, z);
      value ^= value >> 16;
      float normalized = (float)(value & 1023L) / 1023.0F;
      return normalized * (float) (Math.PI * 2);
   }

   private static long coordinateHash(int x, int y, int z) {
      long value = x * 3129871L ^ z * 116129781L ^ y;
      value = value * value * 42317861L + value * 11L;
      return value >> 16;
   }
}
