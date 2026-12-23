package dev.rilith.swinginglanterns.client.ui.preview;

import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.anim.Tween;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.state.UiStateStore;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;

public final class PreviewWeatherFx {
   public static final int RAIN_STREAKS = 40;
   public static final int SNOW_FLAKES = 30;
   public static final int STARS = 12;
   public static final float RAIN_SPEED = 220.0F;
   public static final float SNOW_SPEED = 25.0F;
   public static final float SNOW_SWAY_PX = 3.0F;
   public static final float FLASH_DECAY_MS = 200.0F;
   public static final float FLASH_MIN_GAP_MS = 6000.0F;
   public static final float FLASH_MAX_GAP_MS = 12000.0F;
   public static final float WINDOW_SHARE = 0.3F;
   public static final int SEAM_SPACING = 12;
   private static final float SKY_FADE_MS = 600.0F;
   private final float[] rainX = new float[40];
   private final float[] rainY = new float[40];
   private final float[] snowX = new float[30];
   private final float[] snowY = new float[30];
   private final float[] snowPhase = new float[30];
   private final float[] starX = new float[12];
   private final float[] starY = new float[12];
   private final float[] starPhase = new float[12];
   private int seed;
   private UiStateStore.Sky sky = UiStateStore.Sky.CLEAR;
   private boolean night;
   private boolean roof;
   private boolean initialised;
   private int fromTop;
   private int fromBottom;
   private int toTop = -13215366;
   private int toBottom = -6639425;
   private final Tween skyBlend = new Tween(1.0F);
   private final Tween indoor = new Tween(0.0F);
   private final Tween starAlpha = new Tween(0.0F);
   private final Tween rainAlpha = new Tween(0.0F);
   private final Tween snowAlpha = new Tween(0.0F);
   private float flashMs = -1.0F;
   private float untilFlashMs;
   private float slant;
   private UiCanvas batchCanvas;
   private int areaX;
   private int areaY;
   private int areaW;
   private int areaH;
   private int batchColour;
   private final Runnable rainBatch = this::drawRain;
   private final Runnable snowBatch = this::drawSnow;

   public PreviewWeatherFx(int seed) {
      this.seed = seed == 0 ? 625341585 : seed;

      for (int i = 0; i < 40; i++) {
         this.rainX[i] = this.random();
         this.rainY[i] = this.random();
      }

      for (int i = 0; i < 30; i++) {
         this.snowX[i] = this.random();
         this.snowY[i] = this.random();
         this.snowPhase[i] = this.random() * (float) (Math.PI * 2);
      }

      for (int i = 0; i < 12; i++) {
         this.starX[i] = 0.04F + this.random() * 0.92F;
         this.starY[i] = 0.03F + this.random() * 0.52F;
         this.starPhase[i] = this.random() * (float) (Math.PI * 2);
      }

      this.untilFlashMs = 6000.0F + this.random() * 6000.0F;
   }

   public void setState(UiStateStore.Sky sky, boolean night, boolean roof, long nowMs, boolean instant) {
      UiStateStore.Sky next = sky != null ? sky : UiStateStore.Sky.CLEAR;
      boolean changed = !this.initialised || next != this.sky || night != this.night || roof != this.roof;
      this.sky = next;
      this.night = night;
      this.roof = roof;
      float fade = instant ? 0.0F : 600.0F;
      if (changed) {
         int top = skyTop(next, night);
         int bottom = skyBottom(next, night);
         if (!this.initialised || instant) {
            this.fromTop = this.toTop = top;
            this.fromBottom = this.toBottom = bottom;
            this.skyBlend.snap(1.0F);
         } else if (top != this.toTop || bottom != this.toBottom) {
            float t = this.skyBlend.value(nowMs);
            this.fromTop = Theme.lerpArgb(this.fromTop, this.toTop, t);
            this.fromBottom = Theme.lerpArgb(this.fromBottom, this.toBottom, t);
            this.toTop = top;
            this.toBottom = bottom;
            this.skyBlend.start(0.0F, 1.0F, nowMs, fade, Easing.LINEAR);
         }

         this.initialised = true;
      }

      this.indoor.retarget(roof ? 1.0F : 0.0F, nowMs, fade, Easing.LINEAR);
      this.starAlpha.retarget(night ? 1.0F : 0.0F, nowMs, fade, Easing.LINEAR);
      this.rainAlpha.retarget(next != UiStateStore.Sky.RAIN && next != UiStateStore.Sky.STORM ? 0.0F : 1.0F, nowMs, fade, Easing.LINEAR);
      this.snowAlpha.retarget(next == UiStateStore.Sky.SNOW ? 1.0F : 0.0F, nowMs, fade, Easing.LINEAR);
   }

   public static int skyTop(UiStateStore.Sky sky, boolean night) {
      int day = switch (sky) {
         case RAIN -> -12958126;
         case STORM -> -14933463;
         case SNOW -> -10721160;
         default -> -13215366;
      };
      return night ? nightOf(day, -16052190, sky) : day;
   }

   public static int skyBottom(UiStateStore.Sky sky, boolean night) {
      int day = switch (sky) {
         case RAIN -> -9536378;
         case STORM -> -12958900;
         case SNOW -> -4668208;
         default -> -6639425;
      };
      return night ? nightOf(day, -14736320, sky) : day;
   }

   private static int nightOf(int weather, int nightColour, UiStateStore.Sky sky) {
      return sky == UiStateStore.Sky.CLEAR ? nightColour : Theme.lerpArgb(nightColour, weather, 0.3F);
   }

   public void step(float dtMs, int width, int height, boolean flashes, float slant, boolean motion) {
      this.slant = Math.max(-1.0F, Math.min(1.0F, slant));
      float dt = Math.max(0.0F, Math.min(50.0F, dtMs)) / 1000.0F;
      if (motion && width > 0 && height > 0) {
         float rainStep = 220.0F * dt / height;
         float rainDrift = 110.0F * this.slant * dt / width;

         for (int i = 0; i < 40; i++) {
            this.rainY[i] = this.rainY[i] + rainStep * (0.85F + 0.3F * (i * 7 % 5) / 4.0F);
            this.rainX[i] = this.rainX[i] + rainDrift;
            if (this.rainY[i] >= 1.0F) {
               this.rainY[i]--;
               this.rainX[i] = this.random();
            }

            this.rainX[i] = wrap01(this.rainX[i]);
         }

         float snowStep = 25.0F * dt / height;

         for (int i = 0; i < 30; i++) {
            this.snowY[i] = this.snowY[i] + snowStep * (0.8F + 0.4F * (i * 3 % 4) / 3.0F);
            this.snowPhase[i] = this.snowPhase[i] + dt * 1.6F;
            if (this.snowY[i] >= 1.0F) {
               this.snowY[i]--;
               this.snowX[i] = this.random();
            }
         }

         for (int i = 0; i < 12; i++) {
            this.starPhase[i] = this.starPhase[i] + dt * (1.2F + 0.15F * i);
         }
      }

      if (this.flashMs >= 0.0F) {
         this.flashMs += dtMs;
         if (this.flashMs >= 200.0F) {
            this.flashMs = -1.0F;
         }
      }

      if (flashes && motion) {
         this.untilFlashMs -= dtMs;
         if (this.untilFlashMs <= 0.0F) {
            this.flashMs = 0.0F;
            this.untilFlashMs = 6000.0F + this.random() * 6000.0F;
         }
      } else if (!flashes) {
         this.flashMs = -1.0F;
      }
   }

   public void renderBack(UiCanvas c, int x, int y, int w, int h, long nowMs) {
      float t = this.skyBlend.value(nowMs);
      int top = Theme.lerpArgb(this.fromTop, this.toTop, t);
      int bottom = Theme.lerpArgb(this.fromBottom, this.toBottom, t);
      c.gradientV(x, y, x + w, y + h, top, bottom);
      float stars = this.starAlpha.value(nowMs);
      if (stars > 0.01F) {
         for (int i = 0; i < 12; i++) {
            float twinkle = 0.55F + 0.45F * (float)Math.sin(this.starPhase[i]);
            int sx = x + Math.round(this.starX[i] * (w - 1));
            int sy = y + Math.round(this.starY[i] * (h - 1));
            c.fill(sx, sy, sx + 1, sy + 1, Theme.mulAlpha(-1056967460, stars * twinkle));
         }
      }

      float wall = this.indoor.value(nowMs);
      if (wall >= 0.5F) {
         this.drawPrecipitation(c, windowX(x, w), windowY(y, h), windowW(w), windowH(w, h), nowMs);
      }

      if (wall > 0.01F) {
         int wx = windowX(x, w);
         int wy = windowY(y, h);
         int ww = windowW(w);
         int wh = windowH(w, h);
         int wallTop = Theme.mulAlpha(-13951209, wall);
         int wallBottom = Theme.mulAlpha(-12899552, wall);
         gradientBand(c, x, y, x + w, wy, y, h, wallTop, wallBottom);
         gradientBand(c, x, wy + wh, x + w, y + h, y, h, wallTop, wallBottom);
         gradientBand(c, x, wy, wx, wy + wh, y, h, wallTop, wallBottom);
         gradientBand(c, wx + ww, wy, x + w, wy + wh, y, h, wallTop, wallBottom);
         int seam = Theme.mulAlpha(805306368, wall);

         for (int sy = y + 12; sy < y + h; sy += 12) {
            if (sy >= wy && sy < wy + wh) {
               c.fill(x, sy, wx, sy + 1, seam);
               c.fill(wx + ww, sy, x + w, sy + 1, seam);
            } else {
               c.fill(x, sy, x + w, sy + 1, seam);
            }
         }

         int frame = Theme.mulAlpha(-10730187, wall);
         c.fill(wx - 1, wy - 1, wx + ww + 1, wy, frame);
         c.fill(wx - 1, wy + wh, wx + ww + 1, wy + wh + 1, frame);
         c.fill(wx - 1, wy, wx, wy + wh, frame);
         c.fill(wx + ww, wy, wx + ww + 1, wy + wh, frame);
         c.fill(wx + ww / 2, wy, wx + ww / 2 + 1, wy + wh, frame);
         c.fill(wx, wy + wh / 2, wx + ww, wy + wh / 2 + 1, frame);
      }
   }

   private static void gradientBand(UiCanvas c, int x0, int y0, int x1, int y1, int areaY, int areaH, int top, int bottom) {
      if (x1 > x0 && y1 > y0) {
         float t0 = (float)(y0 - areaY) / Math.max(1, areaH);
         float t1 = (float)(y1 - areaY) / Math.max(1, areaH);
         c.gradientV(x0, y0, x1, y1, Theme.lerpArgb(top, bottom, t0), Theme.lerpArgb(top, bottom, t1));
      }
   }

   public void renderFront(UiCanvas c, int x, int y, int w, int h, long nowMs) {
      if (this.indoor.value(nowMs) < 0.5F) {
         this.drawPrecipitation(c, x, y, w, h, nowMs);
      }

      if (this.flashMs >= 0.0F) {
         float fade = 1.0F - this.flashMs / 200.0F;
         c.fill(x, y, x + w, y + h, Theme.mulAlpha(1358954495, fade));
      }

      int topH = Math.max(8, Math.round(h * 0.09F));
      int bottomH = Math.max(10, Math.round(h * 0.1F));
      c.gradientV(x, y, x + w, y + topH, 1610612736, Theme.transparent(1610612736));
      c.gradientV(x, y + h - bottomH, x + w, y + h, Theme.transparent(1610612736), 1610612736);

      for (int i = 0; i < 4; i++) {
         int side = Theme.mulAlpha(1610612736, 0.5F - i * 0.12F);
         c.fill(x + i * 2, y, x + i * 2 + 2, y + h, side);
         c.fill(x + w - i * 2 - 2, y, x + w - i * 2, y + h, side);
      }
   }

   private void drawPrecipitation(UiCanvas c, int x, int y, int w, int h, long nowMs) {
      float rain = this.rainAlpha.value(nowMs);
      float snow = this.snowAlpha.value(nowMs);
      if ((!(rain <= 0.01F) || !(snow <= 0.01F)) && w > 0 && h > 0) {
         c.pushClip(x, y, x + w, y + h);
         this.batchCanvas = c;
         this.areaX = x;
         this.areaY = y;
         this.areaW = w;
         this.areaH = h;
         if (rain > 0.01F) {
            this.batchColour = Theme.mulAlpha(1621674224, rain);
            c.batch(this.rainBatch);
         }

         if (snow > 0.01F) {
            this.batchColour = Theme.mulAlpha(-1056964609, snow);
            c.batch(this.snowBatch);
         }

         this.batchCanvas = null;
         c.popClip();
      }
   }

   private void drawRain() {
      UiCanvas c = this.batchCanvas;
      int s = Math.round(this.slant);

      for (int i = 0; i < 40; i++) {
         int rx = this.areaX + Math.round(this.rainX[i] * (this.areaW - 1));
         int ry = this.areaY + Math.round(this.rainY[i] * (this.areaH + 6)) - 6;
         c.fill(rx, ry, rx + 1, ry + 2, this.batchColour);
         c.fill(rx + s, ry + 2, rx + s + 1, ry + 4, this.batchColour);
         c.fill(rx + 2 * s, ry + 4, rx + 2 * s + 1, ry + 6, this.batchColour);
      }
   }

   private void drawSnow() {
      UiCanvas c = this.batchCanvas;

      for (int i = 0; i < 30; i++) {
         float sway = (float)Math.sin(this.snowPhase[i]) * 3.0F;
         int sx = this.areaX + Math.round(this.snowX[i] * (this.areaW - 2) + sway);
         int sy = this.areaY + Math.round(this.snowY[i] * (this.areaH + 2)) - 2;
         c.fill(sx, sy, sx + 2, sy + 2, this.batchColour);
      }
   }

   public static int windowX(int x, int w) {
      return x + Math.round(w * 0.12F);
   }

   public static int windowY(int y, int h) {
      return y + Math.round(h * 0.1F);
   }

   public static int windowW(int w) {
      return Math.max(6, Math.round(w * 0.3F));
   }

   public static int windowH(int w, int h) {
      return Math.max(6, Math.min(Math.round(windowW(w) * 1.25F), Math.round(h * 0.42F)));
   }

   public void flash() {
      this.flashMs = 0.0F;
   }

   public float skyProgress(long nowMs) {
      return this.skyBlend.value(nowMs);
   }

   public float indoorAmount(long nowMs) {
      return this.indoor.value(nowMs);
   }

   public boolean flashing() {
      return this.flashMs >= 0.0F;
   }

   private float random() {
      int s = this.seed;
      s ^= s << 13;
      s ^= s >>> 17;
      s ^= s << 5;
      this.seed = s;
      return (s >>> 8) / 1.6777216E7F;
   }

   private static float wrap01(float v) {
      return v - (float)Math.floor(v);
   }
}
