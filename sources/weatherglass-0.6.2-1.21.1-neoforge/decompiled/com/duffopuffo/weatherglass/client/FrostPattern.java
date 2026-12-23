package com.duffopuffo.weatherglass.client;

import com.duffopuffo.weatherglass.WeatherGlassConfig;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class FrostPattern {
   public static final int TOP = 1;
   public static final int BOTTOM = 2;
   public static final int LEFT = 4;
   public static final int RIGHT = 8;
   public static final int MASKS = 16;
   public static final int RIM_VARIANTS = 4;
   private static final int[] DENSE = new int[]{236, 246, 255};
   private static final int[] CRYSTAL = new int[]{200, 220, 255};
   private static final int[] ICE = new int[]{161, 195, 255};
   private static final int[] SPARKLE = new int[]{255, 255, 255};
   private static final int[] SNOW = new int[]{244, 252, 252};
   private static final int[] SNOW_SHADE = new int[]{220, 236, 246};
   private static final int[] SNOW_TOP = new int[]{255, 255, 255};
   private static final int[] SNOW_BODY = new int[]{247, 254, 254};
   private static final int[] SNOW_LOW = new int[]{240, 253, 253};
   private static final int[] FOG = new int[]{232, 240, 246};
   private static final float BAND_WAVE = 0.35F;
   public static final float RIM = 0.2F;

   private FrostPattern() {
   }

   public static void draw(byte[] out, int size, int mask, float frost, float snow) {
      draw(out, size, mask, frost, snow, 0, false);
   }

   private static void draw(byte[] out, int size, int mask, float frost, float snow, int variant, boolean wavy) {
      float k = size / 32.0F;
      float reach = Math.max(0.5F, frost * 6.0F * k);
      float snowHeight = snow * 3.0F * k;

      for (int y = 0; y < size; y++) {
         for (int x = 0; x < size; x++) {
            int o = (y * size + x) * 4;
            int[] c = null;
            float a = 0.0F;
            float field = 0.0F;
            float across = (x + 0.5F) / size;
            float down = (y + 0.5F) / size;
            if ((mask & 1) != 0) {
               field += falloff(y, reach * wave(wavy, variant, 1, across));
            }

            if ((mask & 2) != 0) {
               field += falloff(size - 1 - y, reach * wave(wavy, variant, 2, across));
            }

            if ((mask & 4) != 0) {
               field += falloff(x, reach * wave(wavy, variant, 4, down));
            }

            if ((mask & 8) != 0) {
               field += falloff(size - 1 - x, reach * wave(wavy, variant, 8, down));
            }

            if (frost > 0.02F && field > 0.0F) {
               int clump = size <= 16 ? 1 : 2;
               float n = 0.6F * hash(x / clump, y / clump, 17 + 131 * variant) + 0.4F * hash(x, y, 91 + 57 * variant);
               float v = field * (0.55F + 0.9F * n);
               if (v > 0.6F) {
                  if (v > 1.25F) {
                     c = DENSE;
                     a = 0.85F;
                  } else if (v > 0.85F) {
                     c = CRYSTAL;
                     a = 0.65F;
                  } else {
                     c = ICE;
                     a = 0.45F;
                  }

                  if (hash(x, y, 7 + 13 * variant) > 0.96F) {
                     c = SPARKLE;
                     a = 0.95F;
                  }
               }
            }

            if ((mask & 2) != 0 && size <= 16) {
               int full = 2 + (hash(x / 3, 0, 33) > 0.6F ? 1 : 0);
               if ((mask & 4) != 0) {
                  full = Math.max(full, 5 - x / 2);
               }

               if ((mask & 8) != 0) {
                  full = Math.max(full, 5 - (size - 1 - x) / 2);
               }

               int height = Math.round(full * snow);
               int fromBottom = size - 1 - y;
               if (fromBottom < height) {
                  c = fromBottom == height - 1 ? SNOW_TOP : (fromBottom == 0 && height > 2 ? SNOW_LOW : SNOW_BODY);
                  a = 0.96F;
               }
            } else if ((mask & 2) != 0 && snowHeight > 0.3F) {
               float bump = (hash(x / 2, 0, 33) - 0.5F) * 1.6F * k;
               float top = snowHeight + bump;
               float fromBottom = size - 1 - y;
               if (fromBottom < top) {
                  c = fromBottom > top - 1.0F ? SNOW_SHADE : SNOW;
                  a = 0.95F;
               }
            }

            if (c == null) {
               out[o] = -20;
               out[o + 1] = -10;
               out[o + 2] = -1;
               out[o + 3] = 0;
            } else {
               out[o] = (byte)c[0];
               out[o + 1] = (byte)c[1];
               out[o + 2] = (byte)c[2];
               out[o + 3] = (byte)Math.round(a * 255.0F);
            }
         }
      }
   }

   public static void drawFog(byte[] out, int size, int mask, float frost, int variant) {
      drawFog(out, size, mask, frost, variant, 100, 0);
   }

   public static void drawFog(byte[] out, int size, int mask, float frost, int variant, int opacity, int whiteness) {
      float thick = opacity / 100.0F;
      int[] colour = whitened(FOG, whiteness);
      int red = colour[0];
      int green = colour[1];
      int blue = colour[2];
      float strength = Math.min(1.0F, frost * 1.25F) * thick;
      int clump = size <= 16 ? 1 : size / 16;

      for (int y = 0; y < size; y++) {
         for (int x = 0; x < size; x++) {
            int o = (y * size + x) * 4;
            float fx = (x + 0.5F) / size;
            float fy = (y + 0.5F) / size;
            float a = (0.22F + 0.05F * (smooth(fx, fy, 3, 11) - 0.5F) + 0.03F * (hash(x / clump, y / clump, 5) - 0.5F)) * strength;
            out[o] = (byte)red;
            out[o + 1] = (byte)green;
            out[o + 2] = (byte)blue;
            out[o + 3] = (byte)Math.round(Math.min(1.0F, Math.max(0.0F, a)) * 255.0F);
         }
      }
   }

   private static void plot(byte[] out, int size, int x, int y, int[] c, float alpha) {
      if (x >= 0 && y >= 0 && x < size && y < size) {
         int o = (y * size + x) * 4;
         int a = Math.round(Math.clamp(alpha, 0.0F, 1.0F) * 255.0F);
         if (a > (out[o + 3] & 255)) {
            out[o] = (byte)c[0];
            out[o + 1] = (byte)c[1];
            out[o + 2] = (byte)c[2];
            out[o + 3] = (byte)a;
         }
      }
   }

   private static float[] edgeStart(int edge, float t, int size) {
      float far = size - 0.5F;

      return switch (edge) {
         case 1 -> new float[]{t * size, 0.5F, 0.0F, 1.0F};
         case 2 -> new float[]{t * size, far, 0.0F, -1.0F};
         default -> new float[]{far, t * size, -1.0F, 0.0F};
         case 4 -> new float[]{0.5F, t * size, 1.0F, 0.0F};
      };
   }

   private static float bandWave(int variant, int edge, float t) {
      return 1.0F + (wave(true, variant, edge, t) - 1.0F) * 0.35F;
   }

   private static void frosted(byte[] out, int size, int mask, float frost, int variant) {
      Arrays.fill(out, (byte)0);
      float k = size / 32.0F;
      float reach = Math.max(1.5F, frost * 8.0F * k) * 1.35F;

      for (int y = 0; y < size; y++) {
         for (int x = 0; x < size; x++) {
            float across = (x + 0.5F) / size;
            float down = (y + 0.5F) / size;
            float d = 99.0F;
            if ((mask & 1) != 0) {
               d = Math.min(d, y / bandWave(variant, 1, across));
            }

            if ((mask & 2) != 0) {
               d = Math.min(d, (size - 1 - y) / bandWave(variant, 2, across));
            }

            if ((mask & 4) != 0) {
               d = Math.min(d, x / bandWave(variant, 4, down));
            }

            if ((mask & 8) != 0) {
               d = Math.min(d, (size - 1 - x) / bandWave(variant, 8, down));
            }

            float t = d / reach;
            if (!(t >= 1.0F)) {
               int band = (int)(t * 7.0F);
               float f = band / 6.0F;
               float alpha = 0.82F - band * 0.115F;
               int[] c = new int[]{
                  Math.round(DENSE[0] + (ICE[0] - DENSE[0]) * f),
                  Math.round(DENSE[1] + (ICE[1] - DENSE[1]) * f),
                  Math.round(DENSE[2] + (ICE[2] - DENSE[2]) * f)
               };
               plot(out, size, x, y, c, alpha);
               if (hash(x, y, 77 + variant) > 0.985F) {
                  plot(out, size, x, y, SPARKLE, 0.95F);
               }
            }
         }
      }
   }

   public static int[] whitened(int[] colour, int whiteness) {
      float w = Math.clamp(whiteness / 100.0F, 0.0F, 1.0F);
      return new int[]{
         Math.round(colour[0] + (255 - colour[0]) * w), Math.round(colour[1] + (255 - colour[1]) * w), Math.round(colour[2] + (255 - colour[2]) * w)
      };
   }

   public static void drawRim(byte[] out, int size, int mask, float frost, int variant, float visibility) {
      Arrays.fill(out, 0, size * size * 4, (byte)0);
      int style = WeatherGlassConfig.get().rimStyle;
      if (mask != 0 && !(visibility <= 0.0F) && style != 2) {
         if (style == 1) {
            frosted(out, size, mask, frost * 0.9F, variant);
         } else {
            draw(out, size, mask, frost * 0.9F, 0.0F, variant, true);
         }

         for (int i = 3; i < size * size * 4; i += 4) {
            out[i] = (byte)Math.round((out[i] & 0xFF) * Math.min(1.0F, visibility));
         }
      }
   }

   private static float edgePixels(int mask, int x, int y, int size) {
      float d = 99.0F;
      if ((mask & 1) != 0) {
         d = Math.min(d, y);
      }

      if ((mask & 2) != 0) {
         d = Math.min(d, size - 1 - y);
      }

      if ((mask & 4) != 0) {
         d = Math.min(d, x);
      }

      if ((mask & 8) != 0) {
         d = Math.min(d, size - 1 - x);
      }

      return d;
   }

   private static float smooth(float fx, float fy, int cells, int salt) {
      float gx = fx * cells;
      float gy = fy * cells;
      int x0 = (int)Math.floor(gx);
      int y0 = (int)Math.floor(gy);
      float tx = gx - x0;
      float ty = gy - y0;
      tx = tx * tx * (3.0F - 2.0F * tx);
      ty = ty * ty * (3.0F - 2.0F * ty);
      float a = hash(Math.floorMod(x0, cells), Math.floorMod(y0, cells), salt);
      float b = hash(Math.floorMod(x0 + 1, cells), Math.floorMod(y0, cells), salt);
      float c = hash(Math.floorMod(x0, cells), Math.floorMod(y0 + 1, cells), salt);
      float d = hash(Math.floorMod(x0 + 1, cells), Math.floorMod(y0 + 1, cells), salt);
      return a + (b - a) * tx + (c + (d - c) * tx - (a + (b - a) * tx)) * ty;
   }

   private static float wave(boolean wavy, int variant, int edge, float t) {
      if (!wavy) {
         return 1.0F;
      }

      float a = -0.35F + 0.9F * hash(variant, edge, 201);
      float b = -0.3F + 0.6F * hash(variant, edge, 202);
      float c = -0.2F + 0.4F * hash(variant, edge, 203);
      float pi = (float) Math.PI;
      return Math.max(0.3F, 1.0F + a * (float)Math.sin(pi * t) + b * (float)Math.sin(2.0F * pi * t) + c * (float)Math.sin(3.0F * pi * t));
   }

   public static int rimVariant(BlockPos pos, Direction side) {
      return (int)(hash(pos.getX() * 31 + pos.getZ(), pos.getY(), 300 + side.get2DDataValue()) * 4.0F) % 4;
   }

   private static float falloff(int distance, float reach) {
      return (float)Math.exp(-distance / reach);
   }

   private static float hash(int x, int y, int salt) {
      int h = x * 668265261 ^ y * 374761393 ^ salt * -1640531527;
      h ^= h >>> 15;
      h *= -2048144789;
      h ^= h >>> 13;
      return (h & 65535) / 65535.0F;
   }
}
