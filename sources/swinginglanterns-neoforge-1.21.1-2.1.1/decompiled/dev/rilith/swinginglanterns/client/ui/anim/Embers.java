package dev.rilith.swinginglanterns.client.ui.anim;

import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;

public final class Embers {
   public static final int MAX = 24;
   private static final float MIN_RISE = 6.0F;
   private static final float MAX_RISE = 14.0F;
   private static final float SWAY_PX = 3.0F;
   private static final float MIN_LIFE_MS = 5000.0F;
   private static final float MAX_LIFE_MS = 9000.0F;
   private static final float MIN_ALPHA = 0.15F;
   private static final float MAX_ALPHA = 0.5F;
   private static final float FADE_IN_MS = 800.0F;
   private static final float FADE_OUT_MS = 1500.0F;
   private final float[] x = new float[24];
   private final float[] y = new float[24];
   private final float[] rise = new float[24];
   private final float[] swayPhase = new float[24];
   private final float[] swaySpeed = new float[24];
   private final float[] age = new float[24];
   private final float[] life = new float[24];
   private final float[] alpha = new float[24];
   private final int[] size = new int[24];
   private final int[] rgb = new int[24];
   private final Runnable drawAll = this::drawAll;
   private int seed;
   private int width;
   private int height;
   private int active;
   private boolean enabled = true;
   private UiCanvas target;

   public Embers(int seed) {
      this.seed = seed == 0 ? 625341585 : seed;
   }

   public static int countFor(int screenWidth) {
      if (screenWidth < 400) {
         return 0;
      } else {
         return screenWidth < 560 ? 12 : 24;
      }
   }

   public void setArea(int screenWidth, int screenHeight) {
      int count = countFor(screenWidth);
      boolean resized = screenWidth != this.width || screenHeight != this.height;
      this.width = screenWidth;
      this.height = screenHeight;

      for (int i = resized ? 0 : this.active; i < count; i++) {
         if (i >= this.active || this.x[i] >= this.width || this.y[i] > this.height + 4) {
            this.spawn(i, true);
         }
      }

      this.active = count;
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
   }

   public boolean enabled() {
      return this.enabled;
   }

   public int activeCount() {
      return this.active;
   }

   public void step(float dtMs) {
      if (this.enabled && this.active != 0 && !(dtMs <= 0.0F)) {
         float seconds = dtMs / 1000.0F;

         for (int i = 0; i < this.active; i++) {
            this.age[i] = this.age[i] + dtMs;
            this.y[i] = this.y[i] - this.rise[i] * seconds;
            if (this.age[i] >= this.life[i] || this.y[i] < -4.0F) {
               this.spawn(i, false);
            }
         }
      }
   }

   public void render(UiCanvas c) {
      if (this.enabled && this.active != 0) {
         this.target = c;

         try {
            c.batch(this.drawAll);
         } finally {
            this.target = null;
         }
      }
   }

   private void drawAll() {
      UiCanvas c = this.target;

      for (int i = 0; i < this.active; i++) {
         float envelope = Math.min(1.0F, this.age[i] / 800.0F) * Math.min(1.0F, (this.life[i] - this.age[i]) / 1500.0F);
         int a = Math.round(this.alpha[i] * envelope * 255.0F);
         if (a > 0) {
            float sway = (float)Math.sin(this.swayPhase[i] + this.age[i] * this.swaySpeed[i]) * 3.0F;
            int px = Math.round(this.x[i] + sway);
            int py = Math.round(this.y[i]);
            c.fill(px, py, px + this.size[i], py + this.size[i], Math.min(a, 255) << 24 | this.rgb[i]);
         }
      }
   }

   private void spawn(int i, boolean scatter) {
      this.x[i] = this.next() * Math.max(1, this.width);
      this.life[i] = 5000.0F + this.next() * 4000.0F;
      if (scatter) {
         this.y[i] = this.next() * Math.max(1, this.height);
         this.age[i] = this.next() * this.life[i] * 0.6F;
      } else {
         this.y[i] = this.height * (0.35F + this.next() * 0.65F) + 4.0F;
         this.age[i] = 0.0F;
      }

      this.rise[i] = 6.0F + this.next() * 8.0F;
      this.swayPhase[i] = this.next() * (float) (Math.PI * 2);
      this.swaySpeed[i] = (float) (Math.PI * 2) / (2500.0F + this.next() * 2500.0F);
      this.alpha[i] = 0.15F + this.next() * 0.35F;
      this.size[i] = this.next() < 0.7F ? 1 : 2;
      this.rgb[i] = Theme.lerpArgb(-1467874, -3643892, this.next()) & 16777215;
   }

   private float next() {
      int s = this.seed;
      s ^= s << 13;
      s ^= s >>> 17;
      s ^= s << 5;
      this.seed = s;
      return (s >>> 8) * 5.9604645E-8F;
   }
}
