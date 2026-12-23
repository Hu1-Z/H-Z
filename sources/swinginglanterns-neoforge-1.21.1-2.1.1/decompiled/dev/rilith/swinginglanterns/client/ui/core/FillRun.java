package dev.rilith.swinginglanterns.client.ui.core;

import java.util.Arrays;

public final class FillRun {
   public static final int INTS = 5;
   private int[] rects = new int[320];
   private int count;

   public boolean isEmpty() {
      return this.count == 0;
   }

   public int count() {
      return this.count;
   }

   public void add(int x0, int y0, int x1, int y1, int argb) {
      int at = this.count * 5;
      if (at + 5 > this.rects.length) {
         this.rects = Arrays.copyOf(this.rects, this.rects.length * 2);
      }

      this.rects[at] = x0;
      this.rects[at + 1] = y0;
      this.rects[at + 2] = x1;
      this.rects[at + 3] = y1;
      this.rects[at + 4] = argb;
      this.count++;
   }

   public void flush(FillRun.Target target) {
      int n = this.count;
      if (n != 0) {
         this.count = 0;
         if (n == 1) {
            target.fillOne(this.rects[0], this.rects[1], this.rects[2], this.rects[3], this.rects[4]);
         } else {
            target.fillRun(Arrays.copyOf(this.rects, n * 5), n);
         }
      }
   }

   public void clear() {
      this.count = 0;
   }

   public static void vertices(int[] rects, int count, FillRun.Vertices out) {
      for (int i = 0; i < count; i++) {
         int at = i * 5;
         int x0 = rects[at];
         int y0 = rects[at + 1];
         int x1 = rects[at + 2];
         int y1 = rects[at + 3];
         int argb = rects[at + 4];
         if (x0 < x1) {
            int swap = x0;
            x0 = x1;
            x1 = swap;
         }

         if (y0 < y1) {
            int swap = y0;
            y0 = y1;
            y1 = swap;
         }

         out.vertex(x0, y0, argb);
         out.vertex(x0, y1, argb);
         out.vertex(x1, y1, argb);
         out.vertex(x1, y0, argb);
      }
   }

   public interface Target {
      void fillOne(int var1, int var2, int var3, int var4, int var5);

      void fillRun(int[] var1, int var2);
   }

   public interface Vertices {
      void vertex(float var1, float var2, int var3);
   }
}
