package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.anim.Tween;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Disclosure extends Widget implements ScrollView.Resizable {
   public static final String SHOW_KEY = "gui.swinginglanterns.advanced.show";
   public static final String HIDE_KEY = "gui.swinginglanterns.advanced.hide";
   public static final int HEADER_H = 16;
   private static final int CHEVRON_GAP = 4;
   private final ArrayList<Widget> children = new ArrayList<>();
   private final Tween reveal = new Tween(0.0F);
   private boolean open;
   private int count;
   private Disclosure.Listener listener;
   private String showText = "";
   private String hideText = "";
   private int epoch = Integer.MIN_VALUE;
   private int translatedCount = -1;
   private float hover;

   public Disclosure() {
      this.setFocusable(true);
   }

   public void setListener(Disclosure.Listener listener) {
      this.listener = listener;
   }

   public void setCount(int count) {
      this.count = count;
   }

   public void add(Widget child) {
      if (child != null) {
         this.children.add(child);
         child.setVisible(this.open || this.reveal.target() > 0.0F);
         this.positionChildren();
      }
   }

   public void clear() {
      this.children.clear();
   }

   public List<Widget> children() {
      return Collections.unmodifiableList(this.children);
   }

   public boolean isOpen() {
      return this.open;
   }

   public void setOpen(boolean open, UiContext ctx) {
      this.open = open;
      if (open) {
         this.setChildrenVisible(true);
      }

      if (ctx == null) {
         this.reveal.snap(open ? 1.0F : 0.0F);
      } else {
         this.reveal.retarget(open ? 1.0F : 0.0F, ctx.now(), ctx.reducedMotion() ? 0.0F : 180.0F, Easing.OUT_CUBIC);
      }

      if (ctx != null) {
         this.updateHeight(ctx);
      } else {
         this.applyHeight(open ? 1.0F : 0.0F);
      }
   }

   public void toggle(UiContext ctx) {
      this.setOpen(!this.open, ctx);
      ctx.playClick();
      if (this.listener != null) {
         this.listener.foldToggled(this, this.open);
      }
   }

   public float revealFraction(UiContext ctx) {
      return this.reveal.value(ctx.now());
   }

   public int contentHeight() {
      int total = 0;
      int i = 0;

      for (int n = this.children.size(); i < n; i++) {
         total += this.children.get(i).height();
      }

      return total;
   }

   @Override
   public void updateHeight(UiContext ctx) {
      this.applyHeight(this.reveal.value(ctx.now()));
   }

   @Override
   protected void onBoundsChanged() {
      this.positionChildren();
   }

   @Override
   public void tick(float dtMs) {
      float target = this.isHovered() ? 1.0F : 0.0F;
      if (this.hover != target) {
         this.hover = Easing.approach(this.hover, target, dtMs, 30.0F);
      }
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      this.translate(ctx);
      this.updateHeight(ctx);
      boolean overHeader = ctx.mouseOver(this.x, this.y, this.w, 16);
      int colour = Theme.lerpArgb(-1467874, -14502, overHeader ? this.hover : 0.0F);
      int cx = this.x + 8;
      int cy = this.y + 4;
      Sprites.Sprite chevron = this.open ? Sprites.CHEVRON_DOWN : Sprites.CHEVRON_RIGHT;
      Sprites.draw(c, chevron, cx, cy, colour);
      String label = this.open ? this.hideText : this.showText;
      int lx = cx + chevron.w() + 4;
      String shown = ctx.trim(label, Math.max(0, this.x + this.w - 8 - lx));
      c.text(shown, lx, cy, colour, false);
      if (this.showsFocusRing(ctx)) {
         Paint.focusRing(c, lx - 2, this.y + 2, ctx.textWidth(shown) + 4, 12, 2);
      }

      if (overHeader) {
         ctx.requestCursor(UiCursor.POINTER);
      }

      int revealed = this.h - 16;
      if (revealed > 0) {
         int top = this.y + 16;
         c.pushClip(this.x, top, this.x + this.w, top + revealed);
         ctx.pushHoverClip(this.x, top, this.x + this.w, top + revealed);
         int i = 0;

         for (int n = this.children.size(); i < n; i++) {
            Widget child = this.children.get(i);
            if (child.y() < top + revealed) {
               child.draw(c, ctx);
            } else {
               child.notDrawn();
            }
         }

         ctx.popHoverClip();
         c.popClip();
      } else {
         this.onNotDrawn();
      }
   }

   @Override
   protected void onNotDrawn() {
      int i = 0;

      for (int n = this.children.size(); i < n; i++) {
         this.children.get(i).notDrawn();
      }
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      if (!this.contains(mx, my)) {
         return false;
      }

      if (my < this.y + 16) {
         if (button == 0) {
            if (this.isFocusable()) {
               ctx.focus().focus(this, false);
            }

            this.toggle(ctx);
         }

         return true;
      } else {
         for (int i = this.children.size() - 1; i >= 0; i--) {
            Widget child = this.children.get(i);
            if (child.isVisible() && child.mouseDown(mx, my, button, ctx)) {
               return true;
            }
         }

         return true;
      }
   }

   @Override
   public boolean key(int key, int mods, UiContext ctx) {
      if (UiKeys.activate(key) && !UiKeys.ctrl(mods)) {
         this.toggle(ctx);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public String narration(UiContext ctx) {
      this.translate(ctx);
      return this.open ? this.hideText : this.showText;
   }

   private void translate(UiContext ctx) {
      if (this.epoch != ctx.textEpoch() || this.translatedCount != this.count) {
         this.showText = ctx.tr("gui.swinginglanterns.advanced.show", this.count);
         this.hideText = ctx.tr("gui.swinginglanterns.advanced.hide");
         this.epoch = ctx.textEpoch();
         this.translatedCount = this.count;
      }
   }

   private void applyHeight(float fraction) {
      int height = 16 + Math.round(fraction * this.contentHeight());
      if (fraction <= 0.0F && !this.open) {
         this.setChildrenVisible(false);
      }

      if (height != this.h) {
         this.setBounds(this.x, this.y, this.w, height);
      }
   }

   private void setChildrenVisible(boolean visible) {
      int i = 0;

      for (int n = this.children.size(); i < n; i++) {
         Widget child = this.children.get(i);
         if (child.isVisible() != visible) {
            child.setVisible(visible);
         }
      }
   }

   private void positionChildren() {
      int cy = this.y + 16;
      int i = 0;

      for (int n = this.children.size(); i < n; i++) {
         Widget child = this.children.get(i);
         if (child.y() != cy) {
            child.setBounds(child.x(), cy, child.width(), child.height());
         }

         cy += child.height();
      }
   }

   @FunctionalInterface
   public interface Listener {
      void foldToggled(Disclosure var1, boolean var2);
   }
}
