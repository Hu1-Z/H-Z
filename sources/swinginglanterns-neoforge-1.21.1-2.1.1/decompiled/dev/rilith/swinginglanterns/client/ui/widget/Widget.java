package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.core.Rect;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;

public abstract class Widget {
   protected int x;
   protected int y;
   protected int w;
   protected int h;
   private boolean visible = true;
   private boolean enabled = true;
   private boolean focusable;
   private boolean hovered;
   private boolean focused;
   private String tooltipTitle;
   private String tooltipBody;

   public void setBounds(int x, int y, int w, int h) {
      this.x = x;
      this.y = y;
      this.w = Math.max(0, w);
      this.h = Math.max(0, h);
      this.onBoundsChanged();
   }

   public final void setBounds(Rect r) {
      this.setBounds(r.x(), r.y(), r.w(), r.h());
   }

   protected void onBoundsChanged() {
   }

   public int x() {
      return this.x;
   }

   public int y() {
      return this.y;
   }

   public int width() {
      return this.w;
   }

   public int height() {
      return this.h;
   }

   public int right() {
      return this.x + this.w;
   }

   public int bottom() {
      return this.y + this.h;
   }

   public int textBottom() {
      return this.y + this.h;
   }

   public Rect bounds() {
      return new Rect(this.x, this.y, this.w, this.h);
   }

   public boolean contains(double mx, double my) {
      return this.visible && mx >= this.x && my >= this.y && mx < this.x + this.w && my < this.y + this.h;
   }

   public boolean isVisible() {
      return this.visible;
   }

   public void setVisible(boolean visible) {
      this.visible = visible;
      if (!visible) {
         this.hovered = false;
      }
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
   }

   public boolean isFocusable() {
      return this.focusable && this.visible && this.enabled;
   }

   public void setFocusable(boolean focusable) {
      this.focusable = focusable;
   }

   public boolean isHovered() {
      return this.hovered;
   }

   public boolean isFocused() {
      return this.focused;
   }

   public final void setFocused(boolean focused) {
      if (this.focused != focused) {
         this.focused = focused;
         this.onFocusChanged(focused);
      }
   }

   protected void onFocusChanged(boolean focused) {
   }

   public boolean wantsTextInput() {
      return false;
   }

   public void setTooltip(String title, String body) {
      this.tooltipTitle = title;
      this.tooltipBody = body;
   }

   public String tooltipTitle() {
      return this.tooltipTitle;
   }

   public String tooltipBody() {
      return this.tooltipBody;
   }

   public final void draw(UiCanvas c, UiContext ctx) {
      if (!this.visible) {
         this.hovered = false;
      } else {
         this.hovered = ctx.mouseOver(this.x, this.y, this.w, this.h);
         this.tick(ctx.stepMs());
         this.render(c, ctx);
         if (this.hovered || this.showsFocusRing(ctx)) {
            this.offerTooltip(ctx);
         }
      }
   }

   public final void notDrawn() {
      this.hovered = false;
      this.onNotDrawn();
   }

   protected void onNotDrawn() {
   }

   protected abstract void render(UiCanvas var1, UiContext var2);

   public void tick(float dtMs) {
   }

   protected void offerTooltip(UiContext ctx) {
      if (this.tooltipTitle != null || this.tooltipBody != null) {
         ctx.requestTooltip(this, this.tooltipTitle, this.tooltipBody, this.x, this.y, this.w, this.h, !this.hovered);
      }
   }

   protected boolean showsFocusRing(UiContext ctx) {
      return this.focused && ctx.focus().ringVisible();
   }

   public String narration(UiContext ctx) {
      return this.tooltipTitle;
   }

   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      return false;
   }

   public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
      return false;
   }

   public boolean mouseDrag(double mx, double my, int button, double dx, double dy, UiContext ctx) {
      return false;
   }

   public boolean scroll(double mx, double my, double dx, double dy, UiContext ctx) {
      return false;
   }

   public boolean key(int key, int mods, UiContext ctx) {
      return false;
   }

   public boolean charTyped(int codepoint, UiContext ctx) {
      return false;
   }

   public void pointerCancelled(UiContext ctx) {
   }
}
