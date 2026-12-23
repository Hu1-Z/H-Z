package com.duffopuffo.weatherglass.client;

import com.duffopuffo.weatherglass.WeatherGlassConfig;

public final class BreathFog {
   private static final float RX = 0.3F;
   private static final float RY = 0.24F;
   private static final int[] BREATH_COLOUR = new int[]{232, 240, 246};

   private BreathFog() {
   }

   public static void drawPatch(byte[] out, int size, int du, int dv, float u, float v, float fog, int seed) {
      WeatherGlassConfig config = WeatherGlassConfig.get();
      float grow = 0.55F + 0.45F * fog;
      float rx = 0.3F * grow;
      float ry = 0.24F * grow;
      float strength = Math.min(1.0F, fog * 1.3F);
      float thick = config.breathOpacity / 100.0F;
      int[] colour = FrostPattern.whitened(BREATH_COLOUR, config.breathWhite);

      for (int y = 0; y < size; y++) {
         for (int x = 0; x < size; x++) {
            float fu = (x + 0.5F) / size + du - u;
            float fv = (y + 0.5F) / size + dv - v;
            float r = (float)Math.sqrt(fu / rx * (fu / rx) + fv / ry * (fv / ry)) + noise(x + du * size, y + dv * size, seed);
            if (!(r >= 1.0F)) {
               int alpha = Math.round(56.0F * thick * Math.min(1.0F, (1.0F - r * r) * 1.6F) * strength);
               if (alpha > 0) {
                  int o = (y * size + x) * 4;
                  out[o] = (byte)colour[0];
                  out[o + 1] = (byte)colour[1];
                  out[o + 2] = (byte)colour[2];
                  out[o + 3] = (byte)Math.min(255, alpha);
               }
            }
         }
      }
   }

   private static float noise(int x, int y, int seed) {
      int h = x * 668265261 ^ y * 374761393 ^ seed;
      h ^= h >>> 15;
      h *= 739982445;
      h ^= h >>> 12;
      return (h >>> 8 & 65535) / 65535.0F * 0.24F - 0.12F;
   }
}
