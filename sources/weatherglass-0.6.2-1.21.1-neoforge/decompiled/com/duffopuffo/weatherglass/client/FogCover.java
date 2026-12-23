package com.duffopuffo.weatherglass.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.BlockAndTintGetter;

public final class FogCover {
   public static final int CELLS = 8;
   public static final int STEPS = 16;
   private static final float GROW = 5.5555557E-4F;
   private static final float CLEAR = 8.3333335E-4F;
   private static final float SOFT = 0.8F;
   private static final int SCAN = 12;
   private static float cover;
   private static volatile int step;
   private static boolean wanted;
   public static volatile boolean devHeld;

   private FogCover() {
   }

   public static float cover() {
      return cover;
   }

   public static float meshCover() {
      return step / 16.0F;
   }

   public static boolean wanted() {
      return wanted;
   }

   public static void set(float value) {
      cover = value;
      step = -1;
      devHeld = true;
   }

   public static boolean tick(ClientLevel level, float weather, boolean jump) {
      boolean storm = weather > 0.05F && level.getThunderLevel(1.0F) > 0.5F;
      wanted = night(level) || storm;
      if (!devHeld) {
         float target = wanted ? 1.0F : 0.0F;
         if (jump) {
            cover = target;
         } else {
            cover = cover < target ? Math.min(target, cover + 5.5555557E-4F) : Math.max(target, cover - 8.3333335E-4F);
         }
      }

      int now = cover >= 1.0F ? 16 : (cover <= 0.0F ? 0 : Math.max(1, Math.min(15, Math.round(cover * 16.0F))));
      if (now != step) {
         step = now;
         return true;
      } else {
         return false;
      }
   }

   public static boolean night(ClientLevel level) {
      if (level.dimensionType().hasFixedTime()) {
         return false;
      }

      long time = Math.floorMod(level.getDayTime(), 24000L);
      return time >= 12542L && time <= 23460L;
   }

   public static float[] distances(BlockAndTintGetter view, BlockPos pos, Direction side) {
      Direction along = side.getAxis() == Axis.X ? Direction.SOUTH : Direction.EAST;
      int size = 27;
      boolean[] glass = new boolean[size * size];
      boolean[] seen = new boolean[size * size];
      int[] queue = new int[size * size];
      int head = 0;
      int tail = 0;
      int origin = 13 * size + 13;
      glass[origin] = true;
      seen[origin] = true;
      queue[tail++] = origin;
      MutableBlockPos cell = new MutableBlockPos();

      while (head < tail) {
         int at = queue[head++];
         int u = at % size;
         int v = at / size;

         for (int k = 0; k < 4; k++) {
            int nu = u + (k == 0 ? 1 : (k == 1 ? -1 : 0));
            int nv = v + (k == 2 ? 1 : (k == 3 ? -1 : 0));
            if (nu >= 1 && nv >= 1 && nu <= size - 2 && nv <= size - 2) {
               int n = nv * size + nu;
               if (!seen[n]) {
                  seen[n] = true;
                  cell.set(pos).move(along, nu - 13).move(Direction.UP, nv - 13);
                  if (GlassBlocks.is(view.getBlockState(cell))) {
                     glass[n] = true;
                     queue[tail++] = n;
                  }
               }
            }
         }
      }

      boolean[] edge = new boolean[size * size];

      for (int i = 0; i < tail; i++) {
         int u = queue[i] % size;
         int v = queue[i] / size;

         for (int dv = -1; dv <= 1; dv++) {
            for (int du = -1; du <= 1; du++) {
               int nu = u + du;
               int nv = v + dv;
               if (nu >= 1 && nv >= 1 && nu <= size - 2 && nv <= size - 2 && !glass[nv * size + nu]) {
                  edge[nv * size + nu] = true;
               }
            }
         }
      }

      int points = size + 1;
      int[] far = new int[points * points];
      Arrays.fill(far, -1);
      int[] walk = new int[points * points];
      int first = 0;
      int last = 0;

      for (int n = 0; n < size * size; n++) {
         if (edge[n]) {
            int u = n % size;
            int v = n / size;

            for (int c = 0; c < 4; c++) {
               int p = (v + (c >> 1)) * points + u + (c & 1);
               if (far[p] < 0) {
                  far[p] = 0;
                  walk[last++] = p;
               }
            }
         }
      }

      while (first < last) {
         int p = walk[first++];
         int pu = p % points;
         int pv = p / points;

         for (int dv = -1; dv <= 1; dv++) {
            for (int du = -1; du <= 1; du++) {
               int nu = pu + du;
               int nv = pv + dv;
               if (nu >= 0 && nv >= 0 && nu < points && nv < points && far[nv * points + nu] < 0) {
                  far[nv * points + nu] = far[p] + 1;
                  walk[last++] = nv * points + nu;
               }
            }
         }
      }

      float most = 13.0F;
      float half = 0.0F;

      for (int i = 0; i < tail; i++) {
         int u = queue[i] % size;
         int v = queue[i] / size;
         float nearest = most;

         for (int c = 0; c < 4; c++) {
            int d = far[(v + (c >> 1)) * points + u + (c & 1)];
            float corner = d < 0 ? most : Math.min(most, d);
            nearest = Math.min(nearest, corner);
            half = Math.max(half, corner);
         }

         half = Math.max(half, Math.min(most, nearest + 0.5F));
      }

      float[] r = new float[4];
      int ou = 13;
      int ov = 13;

      for (int cy = 0; cy <= 1; cy++) {
         for (int ca = 0; ca <= 1; ca++) {
            int d = far[(ov + cy) * points + ou + ca];
            float corner = d < 0 ? most : Math.min(most, d);
            r[cy * 2 + ca] = half <= 0.0F ? 0.0F : Math.min(1.0F, corner / half);
         }
      }

      return r;
   }

   public static float[] factors(float[] r, float cover) {
      float[] f = new float[4];

      for (int i = 0; i < 4; i++) {
         f[i] = cover <= 0.0F ? 0.0F : Math.clamp((cover * 1.8F - r[i]) / 0.8F, 0.0F, 1.0F);
      }

      return f;
   }

   public static float at(float[] f, float along, float y) {
      float a = Math.clamp(along, 0.0F, 1.0F);
      float t = Math.clamp(y, 0.0F, 1.0F);
      float bottom = f[0] + (f[1] - f[0]) * a;
      float top = f[2] + (f[3] - f[2]) * a;
      return bottom + (top - bottom) * t;
   }

   public static long covered(float[] r, float cover) {
      float[] f = factors(r, cover);
      if (Math.min(Math.min(f[0], f[1]), Math.min(f[2], f[3])) >= 1.0F) {
         return -1L;
      }

      long cells = 0L;

      for (int row = 0; row < 8; row++) {
         for (int col = 0; col < 8; col++) {
            if (at(f, (col + 0.5F) / 8.0F, (row + 0.5F) / 8.0F) >= 0.5F) {
               cells |= 1L << row * 8 + col;
            }
         }
      }

      return cells;
   }

   public static List<float[]> runs(long cells, float from, float to) {
      List<float[]> out = new ArrayList<>();
      if (cells == 0L) {
         return out;
      }

      if (cells == -1L) {
         out.add(new float[]{from, to, 0.0F, 1.0F});
         return out;
      }

      for (int row = 0; row < 8; row++) {
         int col = 0;

         while (col < 8) {
            if ((cells & 1L << row * 8 + col) == 0L) {
               col++;
            } else {
               int end = col + 1;

               while (end < 8 && (cells & 1L << row * 8 + end) != 0L) {
                  end++;
               }

               float a0 = Math.max(from, col / 8.0F);
               float a1 = Math.min(to, end / 8.0F);
               if (a1 > a0) {
                  out.add(new float[]{a0, a1, row / 8.0F, (row + 1) / 8.0F});
               }

               col = end;
            }
         }
      }

      return out;
   }
}
