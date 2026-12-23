package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.anim.Spring;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.core.UiSound;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;

public class ToggleSwitch extends Widget {
   public static final String ON_KEY = "options.on";
   public static final String OFF_KEY = "options.off";
   public static final int SWITCH_W = 22;
   public static final int SWITCH_H = 12;
   public static final int WORD_GAP = 4;
   private static final float DISABLED_ALPHA = 0.4F;
   private static final int KNOB_INSET = 2;
   private static final int KNOB = 8;
   private static final int KNOB_PRESSED_W = 10;
   private static final int KNOB_TRAVEL = 10;
   private static final float HOVER_BRIGHTEN = 0.15F;
   private static final int RING_GROW_PX = 6;
   private static final float RING_ALPHA = 0.6F;
   private static final int[] SPARK_DX = new int[]{-1, 1, -1, 1};
   private static final int[] SPARK_DY = new int[]{-1, -1, 1, 1};
   private static final int[] SPARK_DISTANCE = new int[]{5, 6, 4, 5};
   private static final int SPARK_START = 3;
   private final ToggleSwitch.Model model;
   private final Spring knob = new Spring(28.0F, 0.7F).epsilon(0.002F);
   private boolean shown;
   private boolean synced;
   private float colour;
   private float hover;
   private boolean held;
   private float ringMs = -1.0F;
   private float sparkMs = -1.0F;
   private float shakeMs = -1.0F;
   private String onWord = "";
   private String offWord = "";
   private int epoch = Integer.MIN_VALUE;

   public ToggleSwitch(ToggleSwitch.Model model) {
      if (model == null) {
         throw new NullPointerException("model");
      }

      this.model = model;
      this.setFocusable(true);
   }

   public ToggleSwitch.Model model() {
      return this.model;
   }

   public boolean isOn() {
      return this.model.get();
   }

   public int preferredWidth(UiContext ctx) {
      this.translate(ctx);
      return 26 + Math.max(ctx.textWidth(this.onWord), ctx.textWidth(this.offWord));
   }

   public void toggle(UiContext ctx) {
      if (!this.isEnabled()) {
         this.shake(ctx);
      } else {
         boolean on = !this.model.get();
         this.model.set(on);
         ctx.play(on ? UiSound.TOGGLE_ON : UiSound.TOGGLE_OFF);
         this.shown = on;
         this.synced = true;
         this.knob.setTarget(on ? 1.0F : 0.0F);
         if (on) {
            this.ringMs = 0.0F;
            this.sparkMs = ctx.reducedMotion() ? -1.0F : 0.0F;
         }
      }
   }

   public void setOn(boolean on, UiContext ctx) {
      if (!this.isEnabled()) {
         this.shake(ctx);
      } else {
         if (this.model.get() != on) {
            this.toggle(ctx);
         }
      }
   }

   public float knobPosition() {
      return this.knob.value();
   }

   public int shakeOffset() {
      return shakePx(this.shakeMs);
   }

   @Override
   public void tick(float dtMs) {
      float hoverTarget = this.isHovered() && this.isEnabled() ? 1.0F : 0.0F;
      if (this.hover != hoverTarget) {
         this.hover = Easing.approach(this.hover, hoverTarget, dtMs, 30.0F);
      }

      this.knob.step(dtMs);
      float colourTarget = this.shown ? 1.0F : 0.0F;
      if (this.colour != colourTarget) {
         float step = dtMs / 120.0F;
         this.colour = this.colour < colourTarget ? Math.min(colourTarget, this.colour + step) : Math.max(colourTarget, this.colour - step);
      }

      if (this.ringMs >= 0.0F) {
         this.ringMs += dtMs;
         if (this.ringMs >= 220.0F) {
            this.ringMs = -1.0F;
         }
      }

      if (this.sparkMs >= 0.0F) {
         this.sparkMs += dtMs;
         if (this.sparkMs >= 250.0F) {
            this.sparkMs = -1.0F;
         }
      }

      if (this.shakeMs >= 0.0F) {
         this.shakeMs += dtMs;
         if (this.shakeMs >= 150.0F) {
            this.shakeMs = -1.0F;
         }
      }
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      this.translate(ctx);
      this.sync(ctx);
      boolean enabled = this.isEnabled();
      if (!enabled) {
         c.pushAlpha(0.4F);
      }

      int dx = shakePx(this.shakeMs);
      int sx = this.x + this.w - 22 + dx;
      int sy = this.y + (this.h - 12) / 2;
      boolean on = this.shown;
      String word = on ? this.onWord : this.offWord;
      int wordWidth = ctx.textWidth(word);
      c.text(word, sx - 4 - wordWidth, this.y + (this.h - 8) / 2, -4018534, false);
      if (this.ringMs >= 0.0F) {
         float p = this.ringMs / 220.0F;
         int grow = Math.round(Easing.OUT_CUBIC.apply(p) * 6.0F);
         int ring = Theme.withAlpha(-6567090, 0.6F * (1.0F - p));
         Paint.roundBorder(c, sx - grow, sy - grow, 22 + 2 * grow, 12 + 2 * grow, 3, ring);
      }

      int track = Theme.lerpArgb(-12964830, -11568606, this.colour);
      int edge = Theme.lerpArgb(Theme.lerpArgb(-10730187, -6567090, this.colour), -14502, this.hover);
      int knobColour = Theme.lerpArgb(-4018534, -3740018, this.colour);
      if (this.hover > 0.0F) {
         knobColour = Theme.brighten(knobColour, 0.15F * this.hover);
      }

      Paint.pill(c, sx, sy, 22, Sprites.PILL_CAP_L, Sprites.PILL_CAP_R, edge);
      Paint.pill(c, sx + 1, sy + 1, 20, Sprites.BADGE_CAP_L, Sprites.BADGE_CAP_R, track);
      float travel = Math.max(-1.0F, Math.min(11.0F, this.knob.value() * 10.0F));
      int kx = sx + 2 + Math.round(travel);
      int ky = sy + 2;
      if (this.held && enabled) {
         int left = on ? kx - 2 : kx;
         Sprites.draw(c, Sprites.KNOB, left, ky, knobColour);
         Sprites.draw(c, Sprites.KNOB, left + 10 - 8, ky, knobColour);
      } else {
         Sprites.draw(c, Sprites.KNOB, kx, ky, knobColour);
      }

      if (this.sparkMs >= 0.0F) {
         float p = this.sparkMs / 250.0F;
         float out = Easing.OUT_CUBIC.apply(p);
         int spark = Theme.withAlpha(-1467874, 1.0F - p);
         int cx = kx + 4;
         int cy = ky + 4;

         for (int i = 0; i < SPARK_DX.length; i++) {
            int d = 3 + Math.round(out * SPARK_DISTANCE[i]);
            int px = cx + SPARK_DX[i] * d - (SPARK_DX[i] < 0 ? 1 : 0);
            int py = cy + SPARK_DY[i] * d - (SPARK_DY[i] < 0 ? 1 : 0);
            c.fill(px, py, px + 1, py + 1, spark);
         }
      }

      if (this.showsFocusRing(ctx)) {
         Paint.focusRing(c, sx, sy, 22, 12, 3);
      }

      if (!enabled) {
         c.popAlpha();
      }

      if (this.isHovered()) {
         ctx.requestCursor(enabled ? UiCursor.POINTER : UiCursor.NOT_ALLOWED);
      }
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      if (button != 0 || !this.contains(mx, my)) {
         return false;
      }

      if (!this.isEnabled()) {
         this.shake(ctx);
         return true;
      }

      this.held = true;
      ctx.capture(this, button, mx, my);
      if (this.isFocusable()) {
         ctx.focus().focus(this, false);
      }

      return true;
   }

   @Override
   public boolean mouseDrag(double mx, double my, int button, double dx, double dy, UiContext ctx) {
      return this.held;
   }

   @Override
   public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
      if (this.held && button == 0) {
         this.held = false;
         if (this.contains(mx, my)) {
            this.toggle(ctx);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void pointerCancelled(UiContext ctx) {
      this.held = false;
   }

   @Override
   public boolean key(int key, int mods, UiContext ctx) {
      if (UiKeys.ctrl(mods) || UiKeys.alt(mods)) {
         return false;
      }

      if (UiKeys.activate(key)) {
         this.toggle(ctx);
         return true;
      }

      if (key != 263 && key != 262) {
         return false;
      }

      this.setOn(key == 262, ctx);
      return true;
   }

   @Override
   public String narration(UiContext ctx) {
      this.translate(ctx);
      return this.model.get() ? this.onWord : this.offWord;
   }

   private void translate(UiContext ctx) {
      if (this.epoch != ctx.textEpoch()) {
         this.onWord = ctx.tr("options.on");
         this.offWord = ctx.tr("options.off");
         this.epoch = ctx.textEpoch();
      }
   }

   private void sync(UiContext ctx) {
      boolean on = this.model.get();
      if (!this.synced) {
         this.synced = true;
         this.shown = on;
         this.knob.snap(on ? 1.0F : 0.0F);
         this.colour = on ? 1.0F : 0.0F;
      } else {
         if (on != this.shown) {
            this.shown = on;
            this.knob.setTarget(on ? 1.0F : 0.0F);
            if (ctx.reducedMotion()) {
               this.knob.snap(on ? 1.0F : 0.0F);
               this.colour = on ? 1.0F : 0.0F;
            }
         }
      }
   }

   private void shake(UiContext ctx) {
      this.shakeMs = 0.0F;
      ctx.play(UiSound.DISABLED);
   }

   static int shakePx(float shakeMs) {
      if (shakeMs < 0.0F) {
         return 0;
      }

      float p = Math.min(1.0F, shakeMs / 150.0F);
      return Math.round((float)Math.sin(p * 4.0 * Math.PI) * 2.0F * (1.0F - p));
   }

   public interface Model {
      boolean get();

      void set(boolean var1);
   }
}
