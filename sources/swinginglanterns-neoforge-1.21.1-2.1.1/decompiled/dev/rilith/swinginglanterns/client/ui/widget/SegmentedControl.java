package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.anim.Tween;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.core.UiSound;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;

public class SegmentedControl extends Widget {
   public static final float SLIDE_MS = 140.0F;
   public static final int SEGMENT_PAD_X = 6;
   private static final float DISABLED_ALPHA = 0.45F;
   private final SegmentedControl.Model model;
   private final Tween slide = new Tween(0.0F);
   private String[] labels = new String[0];
   private int epoch = Integer.MIN_VALUE;
   private int shownSelection = -1;
   private int hoveredSegment = -1;
   private float hover;
   private float shakeMs = -1.0F;

   public SegmentedControl(SegmentedControl.Model model) {
      if (model == null) {
         throw new NullPointerException("model");
      }

      this.model = model;
      this.setFocusable(true);
   }

   public SegmentedControl.Model model() {
      return this.model;
   }

   public int preferredWidth(UiContext ctx) {
      this.translate(ctx);
      int widest = 0;

      for (String label : this.labels) {
         widest = Math.max(widest, ctx.textWidth(label));
      }

      return this.labels.length * (widest + 12) + 2;
   }

   public float highlightPosition(UiContext ctx) {
      return this.slide.value(ctx.now());
   }

   public int segmentAt(double mx, double my) {
      int n = this.model.count();
      if (n > 0 && this.contains(mx, my)) {
         int inner = Math.max(1, this.w - 2);
         int index = (int)Math.floor((mx - (this.x + 1)) * n / inner);
         return Math.max(0, Math.min(n - 1, index));
      } else {
         return -1;
      }
   }

   public void choose(int index, UiContext ctx) {
      if (!this.isEnabled()) {
         this.shake(ctx);
      } else {
         int n = this.model.count();
         if (index >= 0 && index < n && index != this.model.selected()) {
            this.model.select(index);
            ctx.playClick();
            this.slideTo(index, ctx);
         }
      }
   }

   @Override
   public void tick(float dtMs) {
      float target = this.isHovered() && this.isEnabled() ? 1.0F : 0.0F;
      if (this.hover != target) {
         this.hover = Easing.approach(this.hover, target, dtMs, 30.0F);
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
      int n = this.model.count();
      int selected = this.model.selected();
      if (this.shownSelection < 0) {
         this.shownSelection = selected;
         this.slide.snap(selected);
      } else if (selected != this.shownSelection) {
         this.slideTo(selected, ctx);
      }

      boolean enabled = this.isEnabled();
      if (!enabled) {
         c.pushAlpha(0.45F);
      }

      int bx = this.x + ToggleSwitch.shakePx(this.shakeMs);
      Paint.roundPanel(c, bx, this.y, this.w, this.h, 2, -12964830, -12899037);
      this.hoveredSegment = this.isHovered() && enabled ? this.segmentAt(ctx.mouseX(), ctx.mouseY()) : -1;
      float position = this.slide.value(ctx.now());
      if (this.hoveredSegment >= 0 && Math.abs(this.hoveredSegment - position) >= 0.5F && this.hover > 0.0F) {
         Paint.roundRect(
            c,
            this.segmentLeft(bx, this.hoveredSegment, n),
            this.y + 1,
            this.segmentLeft(bx, this.hoveredSegment + 1, n) - this.segmentLeft(bx, this.hoveredSegment, n),
            this.h - 2,
            1,
            Theme.mulAlpha(-14016487, this.hover)
         );
      }

      if (n > 0 && selected >= 0) {
         int hx0 = this.segmentLeftAt(bx, position, n);
         int hx1 = this.segmentLeftAt(bx, position + 1.0F, n);
         Paint.roundRect(c, hx0, this.y + 1, hx1 - hx0, this.h - 2, 1, -1467874);
      }

      int ty = this.y + (this.h - 8) / 2;

      for (int i = 0; i < n && i < this.labels.length; i++) {
         int sx0 = this.segmentLeft(bx, i, n);
         int sx1 = this.segmentLeft(bx, i + 1, n);
         String shown = ctx.trim(this.labels[i], Math.max(0, sx1 - sx0 - 4));
         boolean underHighlight = Math.abs(i - position) < 0.5F;
         int colour = underHighlight ? -13953531 : (i == this.hoveredSegment ? -529187 : -4018534);
         c.text(shown, sx0 + (sx1 - sx0 - ctx.textWidth(shown)) / 2, ty, colour, false);
      }

      if (this.showsFocusRing(ctx)) {
         Paint.focusRing(c, bx, this.y, this.w, this.h, 2);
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
      if (button == 0 && this.contains(mx, my)) {
         if (this.isFocusable()) {
            ctx.focus().focus(this, false);
         }

         if (!this.isEnabled()) {
            this.shake(ctx);
            return true;
         } else {
            this.choose(this.segmentAt(mx, my), ctx);
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int key, int mods, UiContext ctx) {
      if (!UiKeys.ctrl(mods) && !UiKeys.alt(mods)) {
         int n = this.model.count();
         int target;
         switch (key) {
            case 262:
               target = this.model.selected() + 1;
               break;
            case 263:
               target = this.model.selected() - 1;
               break;
            case 264:
            case 265:
            case 266:
            case 267:
            default:
               return false;
            case 268:
               target = 0;
               break;
            case 269:
               target = n - 1;
         }

         if (!this.isEnabled()) {
            this.shake(ctx);
            return true;
         } else {
            this.choose(Math.max(0, Math.min(n - 1, target)), ctx);
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public String narration(UiContext ctx) {
      this.translate(ctx);
      int selected = this.model.selected();
      return selected >= 0 && selected < this.labels.length ? this.labels[selected] : null;
   }

   private void slideTo(int index, UiContext ctx) {
      this.shownSelection = index;
      this.slide.retarget(index, ctx.now(), ctx.reducedMotion() ? 0.0F : 140.0F, Easing.OUT_CUBIC);
   }

   private void translate(UiContext ctx) {
      int n = this.model.count();
      if (this.epoch != ctx.textEpoch() || this.labels.length != n) {
         if (this.labels.length != n) {
            this.labels = new String[n];
         }

         for (int i = 0; i < n; i++) {
            this.labels[i] = ctx.tr(this.model.labelKey(i));
         }

         this.epoch = ctx.textEpoch();
      }
   }

   private int segmentLeft(int bx, int i, int n) {
      return bx + 1 + (int)((long)i * (this.w - 2) / Math.max(1, n));
   }

   private int segmentLeftAt(int bx, float position, int n) {
      return bx + 1 + Math.round(position * (this.w - 2) / Math.max(1, n));
   }

   private void shake(UiContext ctx) {
      this.shakeMs = 0.0F;
      ctx.play(UiSound.DISABLED);
   }

   public interface Model {
      int count();

      int selected();

      void select(int var1);

      String labelKey(int var1);
   }
}
