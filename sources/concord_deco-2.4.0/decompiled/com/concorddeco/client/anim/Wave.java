package com.concorddeco.client.anim;

public final class Wave {
   private Wave() {
   }

   public static float sine(float time, float period) {
      return (float)Math.sin((Math.PI * 2) * time / period);
   }

   public static float pulse(float time, float period) {
      float s = sine(time, period);
      return s > 0.0F ? s * s : 0.0F;
   }

   public static float noise(float time, float period, int seed) {
      float x = time / period;
      int cell = (int)Math.floor(x);
      float t = x - cell;
      float a = lattice(cell, seed);
      float b = lattice(cell + 1, seed);
      return a + (b - a) * Ease.SMOOTHER.apply(t);
   }

   public static float gust(float time, float period, int seed) {
      return noise(time, period, seed) * 0.6F + noise(time, period / 2.0F, seed + 17) * 0.3F + noise(time, period / 4.0F, seed + 31) * 0.1F;
   }

   private static float lattice(int cell, int seed) {
      int h = cell * 374761393 + seed * 668265263;
      h = (h ^ h >>> 13) * 1274126177;
      h ^= h >>> 16;
      return (h & 65535) / 32767.5F - 1.0F;
   }
}
