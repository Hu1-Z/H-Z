package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;

public class Toasts extends Widget {
   public static final int HEIGHT = 16;
   public static final int BOTTOM_MARGIN = 8;
   private static final int PAD_X = 8;
   private static final int ACTION_GAP = 8;
   private static final int TEXT_INSET_Y = 4;
   private static final int SIDE_MARGIN = 8;
   private Toasts.Phase phase = Toasts.Phase.HIDDEN;
   private String message = "";
   private String actionLabel;
   private Runnable action;
   private float visibility;
   private float holdLeftMs;
   private boolean narrationPending;
   private int pillX;
   private int pillY;
   private int pillW;
   private int actionX0;
   private int actionX1;
   private boolean pillHovered;
   private boolean actionHovered;
   private boolean actionPressed;

   public void show(String message) {
      this.show(message, null, null);
   }

   public void show(String message, String actionLabel, Runnable action) {
      this.message = message == null ? "" : message;
      boolean hasAction = actionLabel != null && !actionLabel.isEmpty() && action != null;
      this.actionLabel = hasAction ? actionLabel : null;
      this.action = hasAction ? action : null;
      this.holdLeftMs = hasAction ? 3000.0F : 1800.0F;
      this.phase = this.visibility >= 1.0F ? Toasts.Phase.HOLD : Toasts.Phase.IN;
      this.actionPressed = false;
      this.narrationPending = true;
   }

   public void dismiss() {
      if (this.phase != Toasts.Phase.HIDDEN) {
         this.phase = Toasts.Phase.OUT;
      }
   }

   public void clear() {
      this.phase = Toasts.Phase.HIDDEN;
      this.visibility = 0.0F;
      this.action = null;
      this.actionLabel = null;
      this.actionPressed = false;
   }

   public boolean isShowing() {
      return this.phase != Toasts.Phase.HIDDEN;
   }

   public boolean isHolding() {
      return this.phase == Toasts.Phase.HOLD;
   }

   public boolean isFadingOut() {
      return this.phase == Toasts.Phase.OUT;
   }

   public String message() {
      return this.message;
   }

   public String actionLabel() {
      return this.actionLabel;
   }

   public float visibility() {
      return this.visibility;
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      this.step(ctx.stepMs(), ctx.dt());
      if (this.phase == Toasts.Phase.HIDDEN) {
         this.pillHovered = false;
         this.actionHovered = false;
      } else {
         if (this.narrationPending) {
            this.narrationPending = false;
            ctx.narrate(this.message);
         }

         int maxW = Math.max(0, this.w - 16);
         int actionW = this.actionLabel != null ? ctx.textWidth(this.actionLabel) : 0;
         int actionPart = actionW > 0 ? 8 + actionW : 0;
         String shown = ctx.trim(this.message, Math.max(0, maxW - 16 - actionPart));
         int messageW = ctx.textWidth(shown);
         this.pillW = 16 + messageW + actionPart;
         this.pillX = this.x + (this.w - this.pillW) / 2;
         float eased = this.phase == Toasts.Phase.OUT ? 1.0F : Easing.OUT_CUBIC.apply(this.visibility);
         float alpha = this.phase == Toasts.Phase.OUT ? this.visibility : eased;
         int rise = Math.round((1.0F - eased) * 6.0F);
         this.pillY = this.y + this.h - 8 - 16 + rise;
         this.pillHovered = ctx.mouseOver(this.pillX, this.pillY, this.pillW, 16);
         this.actionX0 = this.pillX + 8 + messageW + 8;
         this.actionX1 = this.actionX0 + actionW;
         this.actionHovered = actionW > 0 && ctx.mouseOver(this.actionX0, this.pillY, actionW, 16);
         c.pushAlpha(alpha);
         Paint.dropShadow(c, this.pillX, this.pillY, this.pillW, 16, 3, 1610612736);
         Paint.roundPanel(c, this.pillX, this.pillY, this.pillW, 16, 3, -300083695, -10730187);
         int ty = this.pillY + 4;
         c.text(shown, this.pillX + 8, ty, -529187, false);
         if (actionW > 0) {
            int colour = this.actionHovered ? -14502 : -1467874;
            c.text(this.actionLabel, this.actionX0, ty, colour, false);
            if (this.actionHovered) {
               Paint.hairlineH(c, this.actionX0, this.actionX1, ty + 9, colour);
            }
         }

         c.popAlpha();
         if (this.actionHovered) {
            ctx.requestCursor(UiCursor.POINTER);
         }
      }
   }

   private void step(float motionMs, float realMs) {
      switch (this.phase) {
         case HIDDEN:
         default:
            break;
         case IN:
            this.visibility = Math.min(1.0F, this.visibility + motionMs / 150.0F);
            if (this.visibility >= 1.0F) {
               this.phase = Toasts.Phase.HOLD;
            }
            break;
         case HOLD:
            if (!this.pillHovered) {
               this.holdLeftMs -= realMs;
            }

            if (this.holdLeftMs <= 0.0F) {
               this.phase = Toasts.Phase.OUT;
            }
            break;
         case OUT:
            this.visibility = Math.max(0.0F, this.visibility - motionMs / 200.0F);
            if (this.visibility <= 0.0F) {
               this.phase = Toasts.Phase.HIDDEN;
               this.action = null;
               this.actionPressed = false;
            }
      }
   }

   private boolean onPill(double mx, double my) {
      return this.phase != Toasts.Phase.HIDDEN && mx >= this.pillX && my >= this.pillY && mx < this.pillX + this.pillW && my < this.pillY + 16;
   }

   private boolean onAction(double mx, double my) {
      return this.action != null && mx >= this.actionX0 && mx < this.actionX1 && my >= this.pillY && my < this.pillY + 16;
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      if (!this.onPill(mx, my)) {
         return false;
      }

      if (button == 0 && this.onAction(mx, my)) {
         this.actionPressed = true;
         ctx.capture(this, button, mx, my);
      }

      return true;
   }

   @Override
   public boolean mouseDrag(double mx, double my, int button, double dx, double dy, UiContext ctx) {
      return this.actionPressed;
   }

   @Override
   public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
      if (this.actionPressed && button == 0) {
         this.actionPressed = false;
         if (this.onAction(mx, my)) {
            Runnable run = this.action;
            this.action = null;
            this.dismiss();
            ctx.playClick();
            run.run();
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void pointerCancelled(UiContext ctx) {
      this.actionPressed = false;
   }

   private enum Phase {
      HIDDEN,
      IN,
      HOLD,
      OUT;
   }
}
