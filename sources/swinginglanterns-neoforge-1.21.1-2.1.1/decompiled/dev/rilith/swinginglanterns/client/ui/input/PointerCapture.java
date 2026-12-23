package dev.rilith.swinginglanterns.client.ui.input;

import dev.rilith.swinginglanterns.client.ui.widget.UiContext;
import dev.rilith.swinginglanterns.client.ui.widget.Widget;

public final class PointerCapture {
   private Widget owner;
   private int button;
   private double pressX;
   private double pressY;
   private int originX;
   private int originY;
   private boolean movedBeyondSlop;

   public void begin(Widget owner, int button, double localX, double localY, int originX, int originY) {
      this.owner = owner;
      this.button = button;
      this.pressX = localX;
      this.pressY = localY;
      this.originX = originX;
      this.originY = originY;
      this.movedBeyondSlop = false;
   }

   public boolean active() {
      return this.owner != null;
   }

   public Widget owner() {
      return this.owner;
   }

   public boolean isOwner(Widget widget) {
      return widget != null && widget == this.owner;
   }

   public int button() {
      return this.button;
   }

   public double pressX() {
      return this.pressX;
   }

   public double pressY() {
      return this.pressY;
   }

   public double localX(double screenX) {
      return screenX - this.originX;
   }

   public double localY(double screenY) {
      return screenY - this.originY;
   }

   public boolean movedBeyond(double localX, double localY, float slopPx) {
      if (!this.movedBeyondSlop) {
         double dx = localX - this.pressX;
         double dy = localY - this.pressY;
         this.movedBeyondSlop = dx * dx + dy * dy > (double)slopPx * slopPx;
      }

      return this.movedBeyondSlop;
   }

   public void end() {
      this.owner = null;
      this.movedBeyondSlop = false;
   }

   public boolean cancel(UiContext ctx) {
      Widget was = this.owner;
      if (was == null) {
         return false;
      }

      this.end();
      was.pointerCancelled(ctx);
      return true;
   }
}
