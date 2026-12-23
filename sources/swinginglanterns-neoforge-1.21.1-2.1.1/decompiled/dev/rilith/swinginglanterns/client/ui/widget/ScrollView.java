package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScrollView extends Widget {
   public static final float NOTCH_PX = 36.0F;
   public static final float EASE_TAU_MS = 55.0F;
   public static final float PAGE_FRACTION = 0.85F;
   public static final int FOCUS_PAD = 8;
   public static final int FADE_PX = 8;
   public static final int BAR_W = 3;
   public static final int BAR_HOVER_W = 5;
   public static final int MIN_THUMB = 16;
   public static final int BAR_INSET = 2;
   public static final int BAR_HIT_W = 8;
   private final ArrayList<Widget> children = new ArrayList<>();
   private final ArrayList<Widget> pinnables = new ArrayList<>();
   private final ArrayList<Widget> sectionBreaks = new ArrayList<>();
   private ScrollView.Content content;
   private boolean stacked;
   private int padTop;
   private int padBottom;
   private int fixedContentHeight = -1;
   private int stackHeight;
   private float pos;
   private float target;
   private boolean thumbDragging;
   private double thumbGrab;
   private float barHover;
   private boolean barWanted;
   private int fadeColour = -300083695;
   private int pinBackground = Theme.withAlpha(-300083695, 255);
   private Widget pin;
   private int pinDy;

   public ScrollView() {
   }

   public ScrollView(ScrollView.Content content) {
      this.content = content;
   }

   public void addChild(Widget child) {
      if (child != null) {
         this.children.add(child);
         this.layoutChildren();
      }
   }

   public void clearChildren() {
      this.children.clear();
      this.pinnables.clear();
      this.sectionBreaks.clear();
      this.pin = null;
   }

   public List<Widget> children() {
      return Collections.unmodifiableList(this.children);
   }

   public void addPinnedHeader(Widget header) {
      if (header != null && !this.pinnables.contains(header)) {
         this.pinnables.add(header);
      }
   }

   public void addSectionBreak(Widget start) {
      if (start != null && !this.sectionBreaks.contains(start)) {
         this.sectionBreaks.add(start);
      }
   }

   public void setContent(ScrollView.Content content) {
      this.content = content;
   }

   public void setStacked(boolean stacked, int padTop, int padBottom) {
      this.stacked = stacked;
      this.padTop = Math.max(0, padTop);
      this.padBottom = Math.max(0, padBottom);
      this.layoutChildren();
   }

   public void setContentHeight(int height) {
      this.fixedContentHeight = height;
   }

   public Widget pinnedHeader() {
      return this.pin;
   }

   public int pinnedBandBottom() {
      return this.pin == null ? this.y : this.pin.bottom() + this.pinDy;
   }

   public void setFadeColour(int argb) {
      this.fadeColour = argb;
   }

   public void setPinBackground(int argb) {
      this.pinBackground = argb;
   }

   public void layoutChildren() {
      this.layout(null);
   }

   public int contentHeight() {
      if (this.content != null) {
         return this.content.contentHeight();
      }

      if (this.fixedContentHeight >= 0) {
         return this.fixedContentHeight;
      }

      if (this.stacked) {
         return this.stackHeight;
      }

      int bottom = 0;

      for (Widget child : this.children) {
         if (child.isVisible()) {
            bottom = Math.max(bottom, child.bottom() - this.y);
         }
      }

      return bottom + this.padBottom;
   }

   public int maxScroll() {
      return Math.max(0, this.contentHeight() - this.h);
   }

   public boolean isScrollable() {
      return this.maxScroll() > 0;
   }

   public int scrollY() {
      return Math.round(this.pos);
   }

   public float scrollPosition() {
      return this.pos;
   }

   public float scrollTarget() {
      return this.target;
   }

   public boolean isThumbDragging() {
      return this.thumbDragging;
   }

   public void scrollBy(float dy) {
      this.target = this.clamp(this.target + dy);
   }

   public void scrollTo(float offset, boolean animate) {
      this.target = this.clamp(offset);
      if (!animate) {
         this.pos = this.target;
      }
   }

   public void pageDown() {
      this.scrollBy(this.h * 0.85F);
   }

   public void pageUp() {
      this.scrollBy(-this.h * 0.85F);
   }

   public void ensureVisible(Widget widget) {
      if (widget != null) {
         this.ensureVisible(widget.y() - this.y, widget.bottom() - this.y, widget);
      }
   }

   public void ensureVisible(int top, int bottom) {
      this.ensureVisible(top, bottom, null);
   }

   public int anchorIndex() {
      int top = this.y + Math.round(this.target);

      for (int i = 0; i < this.children.size(); i++) {
         Widget child = this.children.get(i);
         if (child.isVisible() && child.bottom() > top) {
            return i;
         }
      }

      return -1;
   }

   public int anchorOffset() {
      int index = this.anchorIndex();
      return index < 0 ? 0 : this.y + Math.round(this.target) - this.children.get(index).y();
   }

   public void restoreAnchor(int index, int offset) {
      this.layoutChildren();
      if (index >= 0 && index < this.children.size()) {
         this.scrollTo(this.children.get(index).y() - this.y + offset, false);
      }
   }

   @Override
   protected void onBoundsChanged() {
      this.layoutChildren();
   }

   @Override
   public void tick(float dtMs) {
      if (!this.thumbDragging && this.pos != this.target) {
         this.pos = Easing.approach(this.pos, this.target, dtMs, 55.0F);
      }

      float barTarget = this.barWanted ? 1.0F : 0.0F;
      if (this.barHover != barTarget) {
         this.barHover = Easing.approach(this.barHover, barTarget, dtMs, 30.0F);
      }
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      this.layout(ctx);
      this.target = this.clamp(this.target);
      this.pos = Math.max(0.0F, Math.min(this.pos, this.maxScroll()));
      int sy = Math.round(this.pos);
      this.choosePin(sy);
      int vx1 = this.x + this.w;
      int vy1 = this.y + this.h;
      c.pushClip(this.x, this.y, vx1, vy1);
      ctx.pushHoverClip(this.x, this.y, vx1, vy1);
      int bandBottom = this.pin == null ? this.y : this.pin.bottom() + this.pinDy - sy;
      c.push();
      c.translate(0.0F, -sy);
      ctx.pushOrigin(0, -sy);
      if (this.pin != null) {
         ctx.pushHoverClip(this.x, bandBottom + sy, vx1, vy1 + sy);
      }

      if (this.content != null) {
         this.content.render(c, ctx, this.y + sy, this.y + sy + this.h);
      } else {
         int top = this.y + sy;
         int bottom = top + this.h;
         int i = 0;

         for (int n = this.children.size(); i < n; i++) {
            Widget child = this.children.get(i);
            if (child != this.pin && child.isVisible()) {
               if (child.bottom() > top && child.y() < bottom) {
                  child.draw(c, ctx);
               } else {
                  child.notDrawn();
               }
            }
         }
      }

      if (this.pin != null) {
         ctx.popHoverClip();
         c.push();
         c.translate(0.0F, this.pinDy);
         ctx.pushOrigin(0, this.pinDy);
         c.fill(this.x, this.pin.y(), vx1, this.pin.bottom(), this.pinBackground);
         this.pin.draw(c, ctx);
         ctx.popOrigin();
         c.pop();
      }

      ctx.popOrigin();
      c.pop();
      int max = this.maxScroll();
      if (sy > 0) {
         int fadeTop = Math.max(this.y, bandBottom);
         c.gradientV(this.x, fadeTop, vx1, fadeTop + 8, this.fadeColour, Theme.transparent(this.fadeColour));
      }

      if (sy < max) {
         c.gradientV(this.x, vy1 - 8, vx1, vy1, Theme.transparent(this.fadeColour), this.fadeColour);
      }

      this.drawScrollbar(c, ctx, max);
      ctx.popHoverClip();
      c.popClip();
   }

   private void drawScrollbar(UiCanvas c, UiContext ctx, int max) {
      if (max <= 0) {
         this.barWanted = false;
      } else {
         this.barWanted = this.thumbDragging || ctx.mouseOver(this.x + this.w - 8, this.y, 8, this.h);
         int thumbH = this.thumbHeight();
         int thumbY = this.thumbTop(thumbH, max);
         int barW = Math.round(Easing.lerp(3.0F, 5.0F, this.barHover));
         int bx1 = this.x + this.w - 2;
         Paint.roundRect(c, bx1 - barW, thumbY, barW, thumbH, 1, Theme.lerpArgb(-2132174306, -1467874, this.barHover));
      }
   }

   @Override
   public boolean scroll(double mx, double my, double dx, double dy, UiContext ctx) {
      if (!this.contains(mx, my)) {
         return false;
      }

      if (this.isScrollable()) {
         this.scrollBy((float)(-dy * 36.0));
      }

      return true;
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      if (!this.contains(mx, my)) {
         return false;
      }

      int max = this.maxScroll();
      if (max > 0 && mx >= this.x + this.w - 8) {
         if (button == 0) {
            int thumbH = this.thumbHeight();
            int thumbY = this.thumbTop(thumbH, max);
            if (my >= thumbY && my < thumbY + thumbH) {
               this.thumbDragging = true;
               this.thumbGrab = my - thumbY;
               ctx.capture(this, button, mx, my);
            } else {
               this.scrollBy(my < thumbY ? -this.h * 0.85F : this.h * 0.85F);
            }
         }

         return true;
      } else {
         int sy = Math.round(this.pos);
         this.blurTextInputElsewhere(mx, my + sy, ctx);
         if (this.content != null) {
            ctx.pushOrigin(0, -sy);

            try {
               this.content.mouseDown(mx, my + sy, button, ctx);
            } finally {
               ctx.popOrigin();
            }

            return true;
         } else {
            this.choosePin(sy);
            if (this.pin != null) {
               int pinTop = this.pin.y() + this.pinDy - sy;
               if (my >= pinTop && my < pinTop + this.pin.height()) {
                  ctx.pushOrigin(0, this.pinDy - sy);

                  try {
                     this.pin.mouseDown(mx, my + sy - this.pinDy, button, ctx);
                  } finally {
                     ctx.popOrigin();
                  }

                  return true;
               }
            }

            ctx.pushOrigin(0, -sy);

            try {
               for (int i = this.children.size() - 1; i >= 0; i--) {
                  Widget child = this.children.get(i);
                  if (child != this.pin && child.isVisible() && child.mouseDown(mx, my + sy, button, ctx)) {
                     return true;
                  }
               }
            } finally {
               ctx.popOrigin();
            }

            return true;
         }
      }
   }

   @Override
   public boolean mouseDrag(double mx, double my, int button, double dx, double dy, UiContext ctx) {
      if (!this.thumbDragging) {
         return false;
      }

      int max = this.maxScroll();
      int travel = this.h - this.thumbHeight();
      if (max > 0 && travel > 0) {
         float offset = (float)((my - this.thumbGrab - this.y) / travel * max);
         this.target = this.clamp(offset);
         this.pos = this.target;
      }

      return true;
   }

   @Override
   public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
      if (!this.thumbDragging) {
         return false;
      }

      this.thumbDragging = false;
      return true;
   }

   @Override
   public void pointerCancelled(UiContext ctx) {
      this.thumbDragging = false;
   }

   @Override
   public boolean key(int key, int mods, UiContext ctx) {
      if (key == 267) {
         this.pageDown();
         return true;
      } else if (key == 266) {
         this.pageUp();
         return true;
      } else {
         return false;
      }
   }

   private float clamp(float offset) {
      return Math.max(0.0F, Math.min(offset, this.maxScroll()));
   }

   private int thumbHeight() {
      int total = Math.max(1, this.contentHeight());
      return Math.min(this.h, Math.max(16, Math.round((float)this.h * this.h / total)));
   }

   private int thumbTop(int thumbH, int max) {
      float f = max <= 0 ? 0.0F : Easing.clamp01(this.pos / max);
      return this.y + Math.round((this.h - thumbH) * f);
   }

   private void layout(UiContext ctx) {
      if (this.stacked && this.content == null) {
         int cy = this.y + this.padTop;
         int i = 0;

         for (int n = this.children.size(); i < n; i++) {
            Widget child = this.children.get(i);
            if (ctx != null && child instanceof ScrollView.Resizable resizable) {
               resizable.updateHeight(ctx);
            }

            if (child.isVisible()) {
               if (child.y() != cy) {
                  child.setBounds(child.x(), cy, child.width(), child.height());
               }

               cy += child.height();
            }
         }

         this.stackHeight = cy - this.y + this.padBottom;
      }
   }

   private void choosePin(int sy) {
      this.pin = null;
      this.pinDy = 0;
      if (this.content == null && !this.pinnables.isEmpty()) {
         int viewTop = this.y + sy;
         Widget current = this.lastPinnableAbove(viewTop, null);
         if (current != null) {
            int top = Math.min(viewTop, this.pinLimit(current) - current.height());
            int dy = top - current.y();
            if (dy > 0) {
               this.pin = current;
               this.pinDy = dy;
            }
         }
      }
   }

   private Widget lastPinnableAbove(int viewTop, Widget except) {
      Widget current = null;
      int i = 0;

      for (int n = this.pinnables.size(); i < n; i++) {
         Widget p = this.pinnables.get(i);
         if (p != except && p.isVisible() && p.y() < viewTop && (current == null || p.y() > current.y())) {
            current = p;
         }
      }

      return current;
   }

   private int sectionEnd(Widget header) {
      int end = Integer.MAX_VALUE;
      int i = 0;

      for (int n = this.pinnables.size(); i < n; i++) {
         Widget p = this.pinnables.get(i);
         if (p != header && p.isVisible() && p.y() > header.y()) {
            end = Math.min(end, p.y());
         }
      }

      i = 0;

      for (int n = this.sectionBreaks.size(); i < n; i++) {
         Widget b = this.sectionBreaks.get(i);
         if (b.isVisible() && b.y() > header.y()) {
            end = Math.min(end, b.y());
         }
      }

      return end;
   }

   private int pinLimit(Widget header) {
      int from = header.bottom();
      int to = this.sectionEnd(header);
      int text = from;
      int i = 0;

      for (int n = this.children.size(); i < n; i++) {
         Widget child = this.children.get(i);
         if (child.isVisible() && child != header && !this.pinnables.contains(child)) {
            if (child instanceof Disclosure fold) {
               int revealed = fold.bottom();
               if (!this.sectionBreaks.contains(fold) && fold.y() >= from && fold.y() < to) {
                  text = Math.max(text, Math.min(fold.y() + 16, revealed));
               }

               List<Widget> rows = fold.children();
               int r = 0;

               for (int m = rows.size(); r < m; r++) {
                  Widget row = rows.get(r);
                  if (row.isVisible()
                     && row != header
                     && row.y() >= from
                     && row.y() < to
                     && row.y() < revealed
                     && !this.pinnables.contains(row)
                     && row.textBottom() > row.y()) {
                     text = Math.max(text, Math.min(row.textBottom(), revealed));
                  }
               }
            } else if (!this.sectionBreaks.contains(child) && child.y() >= from && child.y() < to && child.textBottom() > child.y()) {
               text = Math.max(text, child.textBottom());
            }
         }
      }

      return text - 8;
   }

   private void ensureVisible(int top, int bottom, Widget widget) {
      float t = this.target;
      if (bottom + 8 > t + this.h) {
         t = bottom + 8 - this.h;
      }

      if (top - 8 < t) {
         t = top - 8;
      }

      int header = this.pinnedHeightAt(Math.round(t), widget);
      if (header > 0 && top - 8 < t + header) {
         t = top - 8 - header;
      }

      this.target = this.clamp(t);
   }

   private int pinnedHeightAt(int offset, Widget except) {
      int viewTop = this.y + offset;
      Widget current = this.lastPinnableAbove(viewTop, except);
      if (current == null) {
         return 0;
      }

      int top = Math.min(viewTop, this.pinLimit(current) - current.height());
      return top - current.y() <= 0 ? 0 : Math.max(0, top + current.height() - viewTop);
   }

   private void blurTextInputElsewhere(double mx, double contentY, UiContext ctx) {
      Widget focused = ctx.focus().focused();
      if (focused != null && focused.wantsTextInput() && this.owns(focused) && !focused.contains(mx, contentY)) {
         ctx.focus().blur();
      }
   }

   private boolean owns(Widget widget) {
      int i = 0;

      for (int n = this.children.size(); i < n; i++) {
         Widget child = this.children.get(i);
         if (child == widget || child instanceof Disclosure fold && fold.children().contains(widget)) {
            return true;
         }
      }

      return false;
   }

   public interface Content {
      int contentHeight();

      void render(UiCanvas var1, UiContext var2, int var3, int var4);

      default boolean mouseDown(double mx, double my, int button, UiContext ctx) {
         return false;
      }
   }

   public interface Resizable {
      void updateHeight(UiContext var1);
   }
}
