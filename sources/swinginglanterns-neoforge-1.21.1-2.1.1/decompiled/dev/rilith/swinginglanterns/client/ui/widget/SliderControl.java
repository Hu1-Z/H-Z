package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.anim.Tween;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.core.UiSound;
import dev.rilith.swinginglanterns.client.ui.schema.ValueFormat;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class SliderControl extends Widget {
   public static final int TRACK_H = 4;
   public static final int THUMB_W = 6;
   public static final int THUMB_H = 12;
   public static final int THUMB_HOVER_W = 8;
   public static final int THUMB_HOVER_H = 14;
   public static final int TICK_H = 6;
   public static final int VALUE_PAD = 4;
   public static final float DEFAULT_SNAP_PX = 2.0F;
   public static final long DOUBLE_CLICK_MS = 400L;
   private static final float DISABLED_ALPHA = 0.45F;
   private static final int BUBBLE_H = 12;
   private static final int BUBBLE_PAD = 4;
   private static final int BUBBLE_POINTER_ROWS = 3;
   private static final int BUBBLE_RISE_PX = 3;
   private static final float CONTINUOUS_KEY_STEP = 0.01F;
   private final SliderControl.Model model;
   private final Tween roll = new Tween(0.0F);
   private final SliderControl.FieldTarget fieldTarget = new SliderControl.FieldTarget();
   private NumberField field;
   private UiContext editCtx;
   private int epoch = Integer.MIN_VALUE;
   private String separator = ".";
   private int reservedWidth;
   private int textIdentity;
   private int textEpoch = Integer.MIN_VALUE;
   private String text = "";
   private int rollTextBits;
   private int rollTextEpoch = Integer.MIN_VALUE;
   private String rollText = "";
   private boolean detached;
   private int valueX;
   private int valueY;
   private int valueW;
   private int valueH;
   private boolean synced;
   private int lastIdentity;
   private float rollDelayMs;
   private boolean dragging;
   private float preDrag;
   private double grab;
   private int lastSide;
   private int lastDecile;
   private long lastValueClickMs = Long.MIN_VALUE;
   private float grow;
   private float bubble;
   private boolean bubbleWanted;
   private float flashMs = -1.0F;
   private float shakeMs = -1.0F;

   public SliderControl(SliderControl.Model model) {
      if (model == null) {
         throw new NullPointerException("model");
      }

      this.model = model;
      this.setFocusable(true);
   }

   public SliderControl.Model model() {
      return this.model;
   }

   public static float snapToGrid(float value, float min, float max, float step) {
      if (Float.isNaN(value)) {
         return min;
      }

      float clamped = Math.max(min, Math.min(max, value));
      if (!(step > 0.0F)) {
         return clamped;
      }

      BigDecimal gridMin = new BigDecimal(Float.toString(min));
      BigDecimal gridStep = new BigDecimal(Float.toString(step));
      BigDecimal steps = new BigDecimal(Float.toString(clamped)).subtract(gridMin).divide(gridStep, 0, RoundingMode.HALF_UP);
      float snapped = Float.parseFloat(gridMin.add(gridStep.multiply(steps)).toString());
      return Math.max(min, Math.min(max, snapped));
   }

   public int valueWidth(UiContext ctx) {
      this.measure(ctx);
      return this.reservedWidth;
   }

   public void setValueArea(int x, int y, int w, int h) {
      this.detached = true;
      this.valueX = x;
      this.valueY = y;
      this.valueW = w;
      this.valueH = h;
   }

   public void clearValueArea() {
      this.detached = false;
   }

   public boolean hasDetachedValue() {
      return this.detached;
   }

   public void setRollDelay(float delayMs) {
      this.rollDelayMs = Math.max(0.0F, delayMs);
   }

   public boolean isDragging() {
      return this.dragging;
   }

   public boolean isEditing() {
      return this.field != null && this.field.isOpen();
   }

   public NumberField numberField() {
      return this.isEditing() ? this.field : null;
   }

   public void openNumberField(UiContext ctx) {
      if (!this.isEnabled()) {
         this.shake(ctx);
      } else {
         if (this.field == null) {
            this.field = new NumberField();
         }

         this.editCtx = ctx;
         this.field.open(this.fieldTarget, ctx);
      }
   }

   public void commitEditing(UiContext ctx) {
      if (this.isEditing()) {
         this.field.commitOrCancel(ctx);
      }
   }

   public void cancelEditing(UiContext ctx) {
      if (this.isEditing()) {
         this.field.cancel(ctx);
      }
   }

   public String valueText(UiContext ctx) {
      this.measure(ctx);
      return this.shownText(ctx, this.roll.value(ctx.now()));
   }

   public float thumbFraction(UiContext ctx) {
      return this.fractionOf(this.roll.running(ctx.now()) ? this.roll.value(ctx.now()) : this.model.get());
   }

   public int shakeOffset() {
      return ToggleSwitch.shakePx(this.shakeMs);
   }

   public boolean snapFlashing() {
      return this.flashMs >= 0.0F;
   }

   @Override
   public boolean contains(double mx, double my) {
      return super.contains(mx, my) || this.isVisible() && this.detached && this.inDetachedValue(mx, my);
   }

   @Override
   public boolean wantsTextInput() {
      return this.isEditing();
   }

   @Override
   protected void onFocusChanged(boolean focused) {
      if (!focused && this.isEditing() && this.editCtx != null) {
         this.field.commitOrCancel(this.editCtx);
      }
   }

   protected String formatValue(UiContext ctx, float value, boolean current) {
      return this.model.format().format(value, this.separator, ctx.platform());
   }

   protected int measureValueWidth(UiContext ctx) {
      int widest = Math.max(ctx.textWidth(this.formatValue(ctx, this.model.min(), false)), ctx.textWidth(this.formatValue(ctx, this.model.max(), false)));
      widest = Math.max(widest, ctx.textWidth(this.formatValue(ctx, this.model.defaultValue(), false)));
      return widest + 4;
   }

   protected String numberText(UiContext ctx) {
      ValueFormat format = this.model.format();
      return ValueFormat.number(format.toShown(this.model.get()), format.decimals(), this.separator);
   }

   protected void commitNumber(double typed, UiContext ctx) {
      this.write(this.model.snap((float)this.model.format().toStored(typed)));
      ctx.playClick();
   }

   protected int valueIdentity() {
      return Float.floatToIntBits(this.model.get());
   }

   protected boolean needsWrite(float value) {
      return Float.compare(value, this.model.get()) != 0;
   }

   protected final String separator() {
      return this.separator;
   }

   @Override
   public void tick(float dtMs) {
      float growTarget = (this.isHovered() || this.dragging) && this.isEnabled() ? 1.0F : 0.0F;
      if (this.grow != growTarget) {
         this.grow = Easing.approach(this.grow, growTarget, dtMs, 30.0F);
      }

      float bubbleTarget = this.bubbleWanted ? 1.0F : 0.0F;
      if (this.bubble != bubbleTarget) {
         float duration = this.bubbleWanted ? 120.0F : 150.0F;
         float step = dtMs / duration;
         this.bubble = this.bubble < bubbleTarget ? Math.min(bubbleTarget, this.bubble + step) : Math.max(bubbleTarget, this.bubble - step);
      }

      if (this.flashMs >= 0.0F) {
         this.flashMs += dtMs;
         if (this.flashMs >= 200.0F) {
            this.flashMs = -1.0F;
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
      this.measure(ctx);
      this.sync(ctx);
      boolean enabled = this.isEnabled();
      boolean editing = this.isEditing();
      if (!enabled) {
         c.pushAlpha(0.45F);
      }

      int dx = ToggleSwitch.shakePx(this.shakeMs);
      long now = ctx.now();
      float shownValue = this.roll.value(now);
      int x0 = this.trackX0() + dx;
      int tw = this.trackWidth();
      int ty = this.y + (this.h - 4) / 2;
      int cx = x0 + Math.round(this.fractionOf(shownValue) * (tw - 1));
      if (cx > x0) {
         Paint.roundGradientV(c, x0, ty, cx - x0, 4, 1, -14502, -1467874);
      }

      Paint.roundRect(c, cx, ty, x0 + tw - cx, 4, 1, -12964830);
      float def = this.model.defaultValue();
      if (def >= this.model.min() && def <= this.model.max()) {
         int tickX = x0 + Math.round(this.fractionOf(def) * (tw - 1));
         int tickColour = this.flashMs >= 0.0F ? Theme.lerpArgb(-14502, -8031649, this.flashMs / 200.0F) : -8031649;
         int tickTop = ty + -1;
         c.fill(tickX, tickTop, tickX + 1, tickTop + 6, tickColour);
      }

      boolean big = this.grow > 0.5F;
      int thumbW = big ? 8 : 6;
      int thumbH = big ? 14 : 12;
      int thumbX = cx - thumbW / 2;
      int thumbY = this.y + (this.h - thumbH) / 2;
      Paint.roundPanel(c, thumbX, thumbY, thumbW, thumbH, 1, -2846, -4691438);
      if (this.showsFocusRing(ctx)) {
         Paint.focusRing(c, thumbX, thumbY, thumbW, thumbH, 1);
      }

      int areaX = this.valueAreaX();
      int areaY = this.valueAreaY();
      int areaW = this.valueAreaW();
      int areaH = this.valueAreaH();
      String shown = this.shownText(ctx, shownValue);
      if (editing) {
         int fw = Math.max(areaW, this.field.preferredWidth(ctx));
         this.field.setBounds(areaX + areaW - fw, areaY, fw, areaH);
         this.field.draw(c, ctx);
      } else {
         int colour = this.model.atDefault() ? -529187 : -14502;
         c.text(shown, areaX + areaW - ctx.textWidth(shown) + dx, areaY + (areaH - 8) / 2, colour, false);
      }

      this.bubbleWanted = enabled && !editing && (this.isHovered() || this.dragging || this.showsFocusRing(ctx));
      if (this.bubble > 0.0F && enabled && !editing) {
         this.drawBubble(c, ctx, shown, cx);
      }

      if (!enabled) {
         c.popAlpha();
      }

      if (this.dragging) {
         ctx.requestCursor(UiCursor.RESIZE_EW);
      } else if (this.isHovered() || this.detached && ctx.mouseOver(this.valueX, this.valueY, this.valueW, this.valueH)) {
         ctx.requestCursor(!enabled ? UiCursor.NOT_ALLOWED : (this.inValueArea(ctx.mouseX(), ctx.mouseY()) ? UiCursor.TEXT : UiCursor.RESIZE_EW));
      }
   }

   private void drawBubble(UiCanvas c, UiContext ctx, String shown, int cx) {
      c.pushAlpha(this.bubble);
      int bw = ctx.textWidth(shown) + 8;
      int rise = Math.round((1.0F - this.bubble) * 3.0F);
      int thumbTop = this.y + (this.h - 12) / 2;
      int tipY = thumbTop - 2 + rise;
      int pointerTop = tipY - 2;
      int by = pointerTop - 12;
      int bx = cx - bw / 2;
      Paint.roundPanel(c, bx, by, bw, 12, 2, -15528437, -999876);
      Paint.triangleDown(c, cx, pointerTop, 3, -999876);
      c.text(shown, bx + 4, by + 2, -529187, false);
      c.popAlpha();
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      if (!this.isVisible()) {
         return false;
      }

      this.measure(ctx);
      if (this.isEditing()) {
         if (this.field.contains(mx, my)) {
            return this.field.mouseDown(mx, my, button, ctx);
         }

         this.field.commitOrCancel(ctx);
      }

      boolean inValue = this.inValueArea(mx, my);
      boolean inTrack = this.inTrackArea(mx, my);
      if ((inValue || inTrack) && button == 0) {
         if (this.isFocusable()) {
            ctx.focus().focus(this, false);
         }

         if (!this.isEnabled()) {
            this.shake(ctx);
            return true;
         }

         if (inValue && !inTrack) {
            long now = ctx.platform().millis();
            if (this.lastValueClickMs != Long.MIN_VALUE && now - this.lastValueClickMs <= 400L) {
               this.lastValueClickMs = Long.MIN_VALUE;
               this.openNumberField(ctx);
            } else {
               this.lastValueClickMs = now;
            }

            return true;
         } else {
            this.sync(ctx);
            this.dragging = true;
            this.preDrag = this.model.get();
            this.model.beginGesture();
            int thumbX = this.trackX0() + Math.round(this.fractionOf(this.model.get()) * (this.trackWidth() - 1));
            this.grab = Math.abs(mx - thumbX) <= 4.0 ? mx - thumbX : 0.0;
            this.lastSide = this.sideOf(this.preDrag);
            this.lastDecile = this.decileOf(this.preDrag);
            ctx.capture(this, button, mx, my);
            this.dragTo(mx, ctx, true);
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean mouseDrag(double mx, double my, int button, double dx, double dy, UiContext ctx) {
      if (!this.dragging) {
         return false;
      }

      this.dragTo(mx, ctx, false);
      return true;
   }

   @Override
   public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
      if (this.dragging && button == 0) {
         this.dragging = false;
         ctx.play(UiSound.SLIDER_RELEASE);
         this.model.endGesture(true);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void pointerCancelled(UiContext ctx) {
      if (this.dragging) {
         this.dragging = false;
         if (this.needsWrite(this.preDrag)) {
            this.write(this.preDrag);
         }

         this.model.endGesture(false);
      }
   }

   @Override
   public boolean key(int key, int mods, UiContext ctx) {
      this.measure(ctx);
      if (this.isEditing()) {
         return this.field.key(key, mods, ctx);
      }

      if (key == 256 && this.dragging && ctx.pointer().isOwner(this)) {
         ctx.pointer().cancel(ctx);
         return true;
      }

      if (!UiKeys.ctrl(mods) && !UiKeys.alt(mods)) {
         switch (key) {
            case 257:
            case 335:
               this.openNumberField(ctx);
               return true;
            case 262:
            case 263:
               if (!this.isEnabled()) {
                  this.shake(ctx);
                  return true;
               }

               this.stepBy((key == 262 ? 1 : -1) * (UiKeys.shift(mods) ? 10 : 1), ctx);
               return true;
            case 268:
            case 269:
               if (!this.isEnabled()) {
                  this.shake(ctx);
                  return true;
               }

               this.keyWrite(this.model.snap(key == 268 ? this.model.min() : this.model.max()), ctx);
               return true;
            default:
               return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean charTyped(int codepoint, UiContext ctx) {
      return this.isEditing() && this.field.charTyped(codepoint, ctx);
   }

   @Override
   public String narration(UiContext ctx) {
      return this.valueText(ctx);
   }

   private void measure(UiContext ctx) {
      if (this.epoch != ctx.textEpoch()) {
         this.epoch = ctx.textEpoch();
         this.separator = ValueFormat.decimalSeparator(ctx.platform());
         this.reservedWidth = this.measureValueWidth(ctx);
      }
   }

   private void sync(UiContext ctx) {
      int identity = this.valueIdentity();
      if (!this.synced) {
         this.synced = true;
         this.lastIdentity = identity;
         this.roll.snap(this.model.get());
      } else {
         if (identity != this.lastIdentity) {
            this.lastIdentity = identity;
            float to = this.model.get();
            if (this.dragging) {
               this.roll.snap(to);
            } else {
               float from = this.roll.value(ctx.now());
               this.roll.startDelayed(from, to, ctx.now(), this.rollDelayMs, ctx.reducedMotion() ? 0.0F : 350.0F, Easing.OUT_CUBIC);
            }
         }
      }
   }

   protected final void write(float value) {
      this.model.set(value);
      this.lastIdentity = this.valueIdentity();
      this.roll.snap(this.model.get());
   }

   private void keyWrite(float value, UiContext ctx) {
      if (this.needsWrite(value)) {
         this.write(value);
         ctx.playSliderTick(this.fractionOf(value));
      }
   }

   private void stepBy(int steps, UiContext ctx) {
      float step = this.model.step();
      float range = this.model.max() - this.model.min();
      if (!(step > 0.0F)) {
         step = range * 0.01F;
      }

      float v = this.model.get();
      float base = this.model.snap(v);
      int dir = steps > 0 ? 1 : -1;
      int count = Math.abs(steps);
      float target;
      if (Math.abs(base - v) <= 1.0E-6F * Math.max(1.0F, Math.abs(range))) {
         target = this.model.snap(v + steps * step);
      } else {
         float first = dir > 0 ? (base > v ? base : this.model.snap(base + step)) : (base < v ? base : this.model.snap(base - step));
         target = this.model.snap(first + dir * (count - 1) * step);
      }

      this.keyWrite(target, ctx);
   }

   private void dragTo(double mx, UiContext ctx, boolean press) {
      int x0 = this.trackX0();
      int span = Math.max(1, this.trackWidth() - 1);
      double thumbPx = mx - this.grab;
      float f = Easing.clamp01((float)((thumbPx - x0) / span));
      float v = this.model.snap(this.model.min() + f * (this.model.max() - this.model.min()));
      float def = this.model.defaultValue();
      boolean shift = UiKeys.shift(ctx.platform().heldModifiers());
      if (!shift && def >= this.model.min() && def <= this.model.max()) {
         int tickX = x0 + Math.round(this.fractionOf(def) * span);
         if (Math.abs(thumbPx - tickX) <= 2.0) {
            v = def;
         }
      }

      int side = this.sideOf(v);
      boolean snapped = false;
      if (!press && side != this.lastSide && (side == 0 || this.lastSide != 0)) {
         this.flashMs = 0.0F;
         ctx.play(UiSound.SLIDER_SNAP);
         snapped = true;
      }

      this.lastSide = side;
      if (this.needsWrite(v)) {
         this.write(v);
      }

      int decile = this.decileOf(v);
      if (!press && !snapped && decile != this.lastDecile) {
         ctx.playSliderTick(this.fractionOf(v));
      }

      this.lastDecile = decile;
   }

   private int sideOf(float value) {
      float def = this.model.defaultValue();
      return value == def ? 0 : (value < def ? -1 : 1);
   }

   private int decileOf(float value) {
      return Math.min(10, (int)Math.floor(this.fractionOf(value) * 10.0F));
   }

   private float fractionOf(float value) {
      float range = this.model.max() - this.model.min();
      return !(range > 0.0F) ? 0.0F : Easing.clamp01((value - this.model.min()) / range);
   }

   private String shownText(UiContext ctx, float shownValue) {
      if (this.roll.running(ctx.now())) {
         float g = this.rollGrid(shownValue);
         int bits = Float.floatToIntBits(g);
         if (this.rollTextEpoch != this.epoch || bits != this.rollTextBits) {
            this.rollTextEpoch = this.epoch;
            this.rollTextBits = bits;
            this.rollText = this.formatValue(ctx, g, false);
         }

         return this.rollText;
      } else {
         int identity = this.valueIdentity();
         if (this.textEpoch != this.epoch || identity != this.textIdentity) {
            this.textEpoch = this.epoch;
            this.textIdentity = identity;
            this.text = this.formatValue(ctx, this.model.get(), true);
         }

         return this.text;
      }
   }

   private float rollGrid(float value) {
      float step = this.model.step();
      float min = this.model.min();
      return !(step > 0.0F) ? value : Math.max(min, Math.min(this.model.max(), min + Math.round((value - min) / step) * step));
   }

   private int trackX0() {
      return this.x;
   }

   private int trackWidth() {
      int right = this.detached ? this.x + this.w : this.x + this.w - this.reservedWidth;
      return Math.max(1, right - this.x);
   }

   private int valueAreaX() {
      return this.detached ? this.valueX : this.x + this.w - this.reservedWidth;
   }

   private int valueAreaY() {
      return this.detached ? this.valueY : this.y;
   }

   private int valueAreaW() {
      return this.detached ? this.valueW : this.reservedWidth;
   }

   private int valueAreaH() {
      return this.detached ? this.valueH : this.h;
   }

   private boolean inValueArea(double mx, double my) {
      if (this.detached) {
         return this.inDetachedValue(mx, my);
      }

      int ax = this.valueAreaX();
      return mx >= ax && mx < this.x + this.w && my >= this.y && my < this.y + this.h;
   }

   private boolean inDetachedValue(double mx, double my) {
      return mx >= this.valueX && mx < this.valueX + this.valueW && my >= this.valueY && my < this.valueY + this.valueH;
   }

   private boolean inTrackArea(double mx, double my) {
      int x0 = this.trackX0() - 4;
      int x1 = this.trackX0() + this.trackWidth() + 4;
      if (!this.detached) {
         x1 = Math.min(x1, this.valueAreaX());
      }

      return mx >= x0 && mx < x1 && my >= this.y && my < this.y + this.h;
   }

   private void shake(UiContext ctx) {
      this.shakeMs = 0.0F;
      ctx.play(UiSound.DISABLED);
   }

   private final class FieldTarget implements NumberField.Target {
      @Override
      public String initialText(UiContext ctx) {
         return SliderControl.this.numberText(ctx);
      }

      @Override
      public void commit(double typed, UiContext ctx) {
         SliderControl.this.commitNumber(typed, ctx);
      }
   }

   public interface Model {
      float get();

      void set(float var1);

      float min();

      float max();

      float step();

      float defaultValue();

      ValueFormat format();

      default float snap(float value) {
         return SliderControl.snapToGrid(value, this.min(), this.max(), this.step());
      }

      default boolean atDefault() {
         float step = this.step();
         double tolerance = step > 0.0F ? step * 0.5 : 1.0E-6 * Math.max(1.0E-6, this.max() - this.min());
         return Math.abs((double)this.get() - this.defaultValue()) <= tolerance;
      }

      default void beginGesture() {
      }

      default void endGesture(boolean committed) {
      }
   }
}
