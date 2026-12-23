package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.core.UiSound;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;

public class UiButton extends Widget {
   private static final float STORE_HOVER_BRIGHTEN = 0.1F;
   private static final float PRESS_DARKEN = 0.1F;
   private UiButton.Variant variant;
   private Runnable onClick;
   private UiSound sound = UiSound.CLICK;
   private String labelKey;
   private String label = "";
   private int labelEpoch = Integer.MIN_VALUE;
   private Sprites.Sprite icon;
   private boolean glow;
   private int padX = 8;
   private float hover;
   private float press;
   private boolean held;
   private float shakeMs = -1.0F;

   public UiButton(UiButton.Variant variant, Runnable onClick) {
      this.variant = variant;
      this.onClick = onClick;
      this.setFocusable(true);
   }

   public static UiButton of(UiButton.Variant variant, String labelKey, Runnable onClick) {
      return new UiButton(variant, onClick).labelKey(labelKey);
   }

   public static UiButton icon(Sprites.Sprite icon, Runnable onClick) {
      return new UiButton(UiButton.Variant.ICON, onClick).icon(icon);
   }

   public UiButton labelKey(String key) {
      this.labelKey = key;
      this.labelEpoch = Integer.MIN_VALUE;
      return this;
   }

   public UiButton label(String text) {
      this.labelKey = null;
      this.label = text == null ? "" : text;
      return this;
   }

   public UiButton icon(Sprites.Sprite icon) {
      this.icon = icon;
      return this;
   }

   public UiButton sound(UiSound sound) {
      this.sound = sound;
      return this;
   }

   public UiButton padX(int padX) {
      this.padX = Math.max(0, padX);
      return this;
   }

   public int padX() {
      return this.padX;
   }

   public UiButton glow(boolean glow) {
      this.glow = glow;
      return this;
   }

   public void setOnClick(Runnable onClick) {
      this.onClick = onClick;
   }

   public UiButton.Variant variant() {
      return this.variant;
   }

   public void setVariant(UiButton.Variant variant) {
      this.variant = variant;
   }

   public boolean glowing() {
      return this.glow;
   }

   public String labelText(UiContext ctx) {
      if (this.labelKey != null && this.labelEpoch != ctx.textEpoch()) {
         this.label = ctx.tr(this.labelKey);
         this.labelEpoch = ctx.textEpoch();
      }

      return this.label;
   }

   public int preferredWidth(UiContext ctx) {
      return this.variant == UiButton.Variant.ICON ? 18 : 2 * this.padX + this.contentWidth(ctx.textWidth(this.labelText(ctx)));
   }

   public void activate(UiContext ctx) {
      if (this.isEnabled()) {
         ctx.play(this.sound);
         if (this.onClick != null) {
            this.onClick.run();
         }
      }
   }

   public boolean isHeld() {
      return this.held;
   }

   public int pressOffset() {
      return this.press > 0.0F ? 1 : 0;
   }

   public int shakeOffset() {
      if (this.shakeMs < 0.0F) {
         return 0;
      }

      float p = this.shakeMs / 150.0F;
      return Math.round((float)Math.sin(p * 4.0 * Math.PI) * 2.0F * (1.0F - p));
   }

   @Override
   public void tick(float dtMs) {
      float target = this.isHovered() && this.isEnabled() ? 1.0F : 0.0F;
      if (this.hover != target) {
         this.hover = Easing.approach(this.hover, target, dtMs, 30.0F);
      }

      if (!this.held && this.press > 0.0F) {
         this.press = Math.max(0.0F, this.press - dtMs / 80.0F);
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
      boolean enabled = this.isEnabled();
      int dy = this.pressOffset();
      int bx = this.x + this.shakeOffset();
      int by = this.y + dy;
      int bh = this.h - dy;
      int radius = 2;
      if (this.glow && enabled && this.variant == UiButton.Variant.PRIMARY) {
         float breath = ctx.ambientMotion() ? Easing.wave01(ctx.now(), 2400.0F) : 0.5F;
         Sprites.drawWhole(c, Sprites.GLOW, this.x - 10, this.y - 8, this.w + 20, this.h + 16, Theme.mulAlpha(1442820935, 0.6F + 0.4F * breath));
      }

      int textColour;
      switch (this.variant) {
         case PRIMARY:
            if (enabled) {
               int top = this.sink(Theme.lerpArgb(-874182, -14502, this.hover));
               int bottom = this.sink(Theme.lerpArgb(-1467874, -14502, this.hover * 0.5F));
               Paint.roundGradientV(c, bx, by, this.w, bh, radius, top, bottom, dy == 0 ? -4691438 : 0);
               textColour = -13953531;
            } else {
               Paint.roundRect(c, bx, by, this.w, bh, radius, -12964830);
               textColour = -8031649;
            }
            break;
         case SECONDARY:
            int fill = enabled ? this.sink(Theme.lerpArgb(-14016487, -12964830, this.hover)) : -14016487;
            Paint.roundPanel(c, bx, by, this.w, bh, radius, fill, enabled ? -10730187 : -12899037);
            textColour = enabled ? -529187 : -8031649;
            break;
         case GHOST:
         case DANGER_GHOST:
            Paint.roundRect(c, bx, by, this.w, bh, radius, Theme.mulAlpha(-14016487, this.hover));
            int idle = this.variant == UiButton.Variant.GHOST ? -4018534 : -1748163;
            int hot = this.variant == UiButton.Variant.GHOST ? -529187 : -1748163;
            textColour = enabled ? Theme.lerpArgb(idle, hot, this.hover) : -8031649;
            break;
         case DANGER_CONFIRM:
            Paint.roundRect(c, bx, by, this.w, bh, radius, enabled ? this.sink(Theme.brighten(-1748163, 0.1F * this.hover)) : -12964830);
            textColour = enabled ? -1 : -8031649;
            break;
         case MODRINTH:
         case CURSEFORGE:
            boolean modrinth = this.variant == UiButton.Variant.MODRINTH;
            int brand = modrinth ? -14952086 : -957386;
            Paint.roundRect(c, bx, by, this.w, bh, radius, enabled ? this.sink(Theme.brighten(brand, 0.1F * this.hover)) : -12964830);
            textColour = enabled ? (modrinth ? -16375537 : -1) : -8031649;
            break;
         case ICON:
            if (!enabled) {
               c.pushAlpha(0.5F);
            }

            int fill = enabled ? this.sink(Theme.lerpArgb(-14016487, -12964830, this.hover)) : -14016487;
            Paint.roundPanel(c, bx, by, this.w, bh, radius, fill, -12899037);
            if (this.icon != null) {
               int tint = enabled ? Theme.lerpArgb(-4018534, -529187, this.hover) : -8031649;
               Sprites.draw(c, this.icon, bx + (this.w - this.icon.w()) / 2, this.y + (this.h - this.icon.h()) / 2 + dy, tint);
            }

            if (!enabled) {
               c.popAlpha();
            }

            this.finish(c, ctx, bx, by, bh);
            return;
         default:
            throw new AssertionError(this.variant);
      }

      this.drawContent(c, ctx, bx, dy, textColour);
      this.finish(c, ctx, bx, by, bh);
   }

   private void drawContent(UiCanvas c, UiContext ctx, int bx, int dy, int colour) {
      String full = this.labelText(ctx);
      int iconSpace = this.contentWidth(1) - 1;
      int maxLabel = Math.max(0, this.w - 2 * this.padX - iconSpace);
      String shown = ctx.trim(full, maxLabel);
      int labelWidth = ctx.textWidth(shown);
      int content = this.contentWidth(labelWidth);
      int cx = bx + (this.w - content) / 2;
      int ty = this.y + (this.h - 8) / 2 + dy;
      if (this.icon != null) {
         Sprites.draw(c, this.icon, cx, ty, colour);
         cx += this.icon.w() + (labelWidth > 0 ? 4 : 0);
      }

      if (labelWidth > 0) {
         c.text(shown, cx, ty, colour, false);
         cx += labelWidth;
      }

      if (this.isStore()) {
         Sprites.draw(c, Sprites.LINK_OUT, cx + 4, ty, colour);
      }
   }

   private void finish(UiCanvas c, UiContext ctx, int bx, int by, int bh) {
      if (this.showsFocusRing(ctx)) {
         Paint.focusRing(c, bx, by, this.w, bh, 2);
      }

      if (this.isHovered()) {
         ctx.requestCursor(this.isEnabled() ? UiCursor.POINTER : UiCursor.NOT_ALLOWED);
      }
   }

   private int contentWidth(int labelWidth) {
      int width = labelWidth;
      if (this.icon != null) {
         width += this.icon.w() + (labelWidth > 0 ? 4 : 0);
      }

      if (this.isStore()) {
         width += 4 + Sprites.LINK_OUT.w();
      }

      return width;
   }

   private int sink(int argb) {
      return this.press > 0.0F ? Theme.darken(argb, 0.1F * this.press) : argb;
   }

   private boolean isStore() {
      return this.variant == UiButton.Variant.MODRINTH || this.variant == UiButton.Variant.CURSEFORGE;
   }

   private void shake(UiContext ctx) {
      this.shakeMs = 0.0F;
      ctx.play(UiSound.DISABLED);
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
      this.press = 1.0F;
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
            this.activate(ctx);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int key, int mods, UiContext ctx) {
      if (!this.isFocused() || !UiKeys.activate(key) || UiKeys.ctrl(mods)) {
         return false;
      } else if (!this.isEnabled()) {
         this.shake(ctx);
         return true;
      } else {
         this.press = 1.0F;
         this.activate(ctx);
         return true;
      }
   }

   @Override
   public void pointerCancelled(UiContext ctx) {
      this.held = false;
   }

   @Override
   public String narration(UiContext ctx) {
      String text = this.labelText(ctx);
      return !text.isEmpty() ? text : this.tooltipTitle();
   }

   public enum Variant {
      PRIMARY,
      SECONDARY,
      GHOST,
      DANGER_GHOST,
      DANGER_CONFIRM,
      MODRINTH,
      CURSEFORGE,
      ICON;
   }
}
