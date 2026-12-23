package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.anim.Spring;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiItem;
import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;
import java.util.List;

public class NavBar extends Widget {
   public static final String RESET_ALL_KEY = "gui.swinginglanterns.reset_all";
   public static final int ITEM_GAP = 2;
   public static final int INSET_X = 2;
   public static final int SIDEBAR_TOP = 4;
   public static final int RAIL_TOP = 3;
   public static final int BOTTOM_PAD = 4;
   private static final int ICON = 16;
   public static final int SIDEBAR_ICON_X = 4;
   public static final int LABEL_GAP = 4;
   private static final int BAR_W = 2;
   private static final int BAR_INSET_Y = 4;
   private static final int DOT = 4;
   private static final int DOT_RIGHT = 3;
   private static final int DOT_TOP = 9;
   private static final int DOT_CORNER_TOP = 2;
   private static final int DOT_LABEL_GAP = 2;
   private static final int LABEL_END_PAD = 2;
   private static final int RAIL_DOT_RIGHT = 2;
   private static final int RAIL_DOT_TOP = 3;
   private static final float ATTENTION_LO = 0.6F;
   private static final float INTRO_ITEM_MS = 160.0F;
   private static final int INTRO_PX = 6;
   private final List<NavBar.Item> items;
   private final String[] labels;
   private final int[] labelWidths;
   private final float[] hover;
   private final Spring bar = new Spring(30.0F, 1.0F).epsilon(0.05F);
   private final NavBar.ResetLink resetAll;
   private boolean barPlaced;
   private boolean resetPlaced;
   private int selected;
   private boolean rail;
   private int hoveredItem = -1;
   private NavBar.Listener listener;
   private NavBar.Status status;
   private int epoch = Integer.MIN_VALUE;
   private int measuredEpoch = Integer.MIN_VALUE;
   private NavBar.Listener reselectListener;
   private long introStart = Long.MIN_VALUE;
   private int fitTop = -1;
   private int fitHeight;
   private int fitGap = 2;

   public NavBar(List<NavBar.Item> items, NavBar.Listener listener) {
      if (items != null && !items.isEmpty()) {
         this.items = List.copyOf(items);
         this.labels = new String[this.items.size()];
         this.labelWidths = new int[this.items.size()];
         this.hover = new float[this.items.size()];
         this.listener = listener;
         this.resetAll = new NavBar.ResetLink();
         this.resetAll.setVisible(false);
         this.setFocusable(true);
      } else {
         throw new IllegalArgumentException("a navigation bar needs at least one page");
      }
   }

   public List<NavBar.Item> items() {
      return this.items;
   }

   public void setListener(NavBar.Listener listener) {
      this.listener = listener;
   }

   public void setStatus(NavBar.Status status) {
      this.status = status;
   }

   public void setReselectListener(NavBar.Listener reselectListener) {
      this.reselectListener = reselectListener;
   }

   public void setRail(boolean rail) {
      if (this.rail != rail) {
         this.rail = rail;
         this.barPlaced = false;
         this.resetPlaced = false;
      }
   }

   public boolean isRail() {
      return this.rail;
   }

   public void setResetAll(Runnable action) {
      this.resetAll.setOnClick(action);
      this.resetAll.setVisible(action != null);
   }

   public UiButton resetAllButton() {
      return this.resetAll;
   }

   public int selected() {
      return this.selected;
   }

   public NavBar.Item selectedItem() {
      return this.items.get(this.selected);
   }

   public int indexOf(String id) {
      for (int i = 0; i < this.items.size(); i++) {
         if (this.items.get(i).id().equals(id)) {
            return i;
         }
      }

      return -1;
   }

   public void select(int index) {
      if (index >= 0 && index < this.items.size()) {
         this.selected = index;
         this.bar.setTarget(this.itemTop(index) + 4);
      }
   }

   public void choose(int index, UiContext ctx) {
      if (index >= 0 && index < this.items.size() && index != this.selected) {
         this.select(index);
         if (ctx.reducedMotion()) {
            this.bar.snap(this.itemTop(index) + 4);
         }

         ctx.playClick();
         if (this.listener != null) {
            this.listener.pageSelected(index, this.items.get(index));
         }
      }
   }

   public void playIntro(UiContext ctx) {
      this.introStart = ctx.reducedMotion() ? Long.MIN_VALUE : ctx.now();
   }

   public int itemHeight() {
      return this.fitTop >= 0 ? this.fitHeight : this.standardItemHeight();
   }

   private int standardItemHeight() {
      return this.rail ? 20 : 22;
   }

   public int itemTop(int index) {
      return this.fitTop >= 0 ? this.y + this.fitTop + index * (this.fitHeight + this.fitGap) : this.y + (this.rail ? 3 : 4) + index * (this.itemHeight() + 2);
   }

   private void fitItems() {
      int standard = this.standardItemHeight();
      int top = this.rail ? 3 : 4;
      int gap = 2;
      int n = this.items.size();
      int limit = (this.resetAll.isVisible() ? this.resetAll.y() - 2 : this.y + this.h - 4) - this.y;
      int height = standard;
      boolean squeezed = top + n * height + (n - 1) * gap > limit;
      if (squeezed) {
         top = Math.min(top, 2);
         int span = Math.max(0, limit - top);
         height = (span - (n - 1) * gap) / n;
         if (height < 16) {
            gap = 0;
            height = span / n;
         }

         height = Math.max(0, Math.min(standard, height));
      }

      int newTop = squeezed ? top : -1;
      if (newTop != this.fitTop || height != this.fitHeight || gap != this.fitGap) {
         this.fitTop = newTop;
         this.fitHeight = height;
         this.fitGap = gap;
         this.barPlaced = false;
      }
   }

   public int itemAt(double mx, double my) {
      if (!(mx < this.x + 2) && !(mx >= this.x + this.w - 2)) {
         for (int i = 0; i < this.items.size(); i++) {
            int top = this.itemTop(i);
            if (my >= top && my < top + this.itemHeight()) {
               return i;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public float barY() {
      return this.bar.value();
   }

   @Override
   protected void onBoundsChanged() {
      this.barPlaced = false;
      this.resetPlaced = false;
   }

   @Override
   public void tick(float dtMs) {
      this.bar.step(dtMs);

      for (int i = 0; i < this.hover.length; i++) {
         float target = i == this.hoveredItem ? 1.0F : 0.0F;
         if (this.hover[i] != target) {
            this.hover[i] = Easing.approach(this.hover[i], target, dtMs, 30.0F);
         }
      }
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      this.translate(ctx);
      if (this.measuredEpoch != this.epoch) {
         for (int i = 0; i < this.labels.length; i++) {
            this.labelWidths[i] = ctx.textWidth(this.labels[i]);
         }

         this.measuredEpoch = this.epoch;
      }

      if (!this.resetPlaced) {
         this.layoutResetButton(ctx);
      }

      if (!this.barPlaced) {
         this.bar.snap(this.itemTop(this.selected) + 4);
         this.barPlaced = true;
      }

      this.hoveredItem = this.isHovered() ? this.itemAt(ctx.mouseX(), ctx.mouseY()) : -1;
      int ix = this.x + 2;
      int iw = this.w - 4;
      int ih = this.itemHeight();
      long now = ctx.now();
      boolean intro = this.introStart != Long.MIN_VALUE;
      boolean introRunning = false;

      for (int i = 0; i < this.items.size(); i++) {
         int iy = this.itemTop(i);
         float alpha = 1.0F;
         int offset = 0;
         if (intro) {
            float t = ((float)(now - this.introStart) - i * 30.0F) / 160.0F;
            if (t < 1.0F) {
               introRunning = true;
               alpha = Easing.clamp01(t);
               offset = Math.round(-6.0F * (1.0F - Easing.OUT_BACK.apply(t)));
            }

            if (alpha <= 0.0F) {
               continue;
            }
         }

         if (alpha < 1.0F) {
            c.pushAlpha(alpha);
         }

         this.drawItem(c, ctx, i, ix + offset, iy, iw, ih);
         if (alpha < 1.0F) {
            c.popAlpha();
         }
      }

      if (intro && !introRunning) {
         this.introStart = Long.MIN_VALUE;
      }

      int barTop = Math.round(this.bar.value());
      c.fill(ix, barTop, ix + 2, barTop + ih - 8, -1467874);
      if (this.showsFocusRing(ctx)) {
         Paint.focusRing(c, ix, this.itemTop(this.selected), iw, ih, 2);
      }

      if (this.resetAll.isVisible()) {
         this.resetAll.draw(c, ctx);
      }

      if (this.hoveredItem >= 0) {
         ctx.requestCursor(this.hoveredItem == this.selected ? UiCursor.DEFAULT : UiCursor.POINTER);
      }
   }

   private void drawItem(UiCanvas c, UiContext ctx, int i, int ix, int iy, int iw, int ih) {
      boolean active = i == this.selected;
      if (active) {
         Paint.roundRect(c, ix, iy, iw, ih, 2, -12964830);
      } else if (this.hover[i] > 0.0F) {
         Paint.roundRect(c, ix, iy, iw, ih, 2, Theme.mulAlpha(-14016487, this.hover[i]));
      }

      NavBar.Item item = this.items.get(i);
      boolean unsaved = this.status != null && this.status.unsaved(i);
      boolean attention = this.status != null && this.status.attention(i);
      int iconY = iy + (ih - 16) / 2;
      int dotX = this.rail ? ix + iw - 2 - 4 : ix + iw - 3 - 4;
      int dotY = this.rail ? iy + 3 : iy + 9;
      if (this.rail) {
         int iconX = ix + Math.max(2, (iw - 16) / 2 + 1);
         c.item(item.icon(), iconX, iconY);
      } else {
         c.item(item.icon(), ix + 4, iconY);
         int lx = ix + 4 + 16 + 4;
         int dots = (unsaved ? 1 : 0) + (attention ? 1 : 0);
         int labelW = this.labelWidths[i];
         int full = ix + iw - 2 - lx;
         int beside = dotX - 2 - (dots - 1) * 6 - lx;
         if (dots > 0 && labelW > beside) {
            dotY = iy + 2;
         }

         String shown = labelW <= full ? this.labels[i] : ctx.trim(this.labels[i], Math.max(0, full));
         int colour = active ? -14502 : Theme.lerpArgb(-4018534, -529187, this.hover[i]);
         c.text(shown, lx, iy + (ih - 8) / 2, colour, false);
      }

      if (attention) {
         float a = ctx.ambientMotion() ? Easing.pulse(ctx.now(), 1.2F, 0.6F, 1.0F) : 1.0F;
         Paint.dot(c, dotX, dotY, 4, Theme.mulAlpha(-6567090, a));
         dotX -= 6;
      }

      if (unsaved) {
         Paint.dot(c, dotX, dotY, 4, -1467874);
      }

      if (this.rail && (i == this.hoveredItem || active && this.showsFocusRing(ctx))) {
         ctx.requestTooltip(item, this.labels[i], null, ix, iy, iw, ih, i != this.hoveredItem);
      }
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      if (!this.resetPlaced) {
         this.layoutResetButton(ctx);
      }

      if (this.resetAll.isVisible() && this.resetAll.mouseDown(mx, my, button, ctx)) {
         return true;
      }

      if (!this.contains(mx, my)) {
         return false;
      }

      int index = this.itemAt(mx, my);
      if (index >= 0 && button == 0) {
         if (this.isFocusable()) {
            ctx.focus().focus(this, false);
         }

         if (index == this.selected) {
            if (this.reselectListener != null) {
               this.reselectListener.pageSelected(index, this.items.get(index));
            }

            return true;
         } else {
            this.choose(index, ctx);
            return true;
         }
      } else {
         return index >= 0;
      }
   }

   @Override
   public boolean key(int key, int mods, UiContext ctx) {
      if (!UiKeys.ctrl(mods) && !UiKeys.alt(mods)) {
         switch (key) {
            case 264:
               this.choose(Math.min(this.items.size() - 1, this.selected + 1), ctx);
               break;
            case 265:
               this.choose(Math.max(0, this.selected - 1), ctx);
               break;
            case 266:
            case 267:
            default:
               return false;
            case 268:
               this.choose(0, ctx);
               break;
            case 269:
               this.choose(this.items.size() - 1, ctx);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public String narration(UiContext ctx) {
      this.translate(ctx);
      return this.labels[this.selected];
   }

   private void translate(UiContext ctx) {
      if (this.epoch != ctx.textEpoch()) {
         for (int i = 0; i < this.items.size(); i++) {
            this.labels[i] = ctx.tr(this.items.get(i).labelKey());
         }

         this.measuredEpoch = Integer.MIN_VALUE;
         this.epoch = ctx.textEpoch();
         this.resetPlaced = false;
      }
   }

   private void layoutResetButton(UiContext ctx) {
      this.placeResetButton(ctx);
      this.fitItems();
   }

   private void placeResetButton(UiContext ctx) {
      this.translate(ctx);
      this.resetPlaced = true;
      this.resetAll.rail = this.rail;
      if (this.rail) {
         int bh = 16;
         this.resetAll.label("").icon(Sprites.RESET);
         this.resetAll.setTooltip(ctx.tr("gui.swinginglanterns.reset_all"), null);
         this.resetAll.setBounds(this.x + (this.w - 16) / 2, this.y + this.h - 4 - bh, 16, bh);
      } else {
         this.resetAll.icon(null).labelKey("gui.swinginglanterns.reset_all");
         this.resetAll.setTooltip(null, null);
         int bw = this.w - 4;
         int room = bw - 8;
         List<String> wrapped = ctx.wrap(this.resetAll.labelText(ctx), room);
         int shown = Math.min(2, wrapped.size());
         String[] lines = new String[shown];

         for (int i = 0; i < shown; i++) {
            lines[i] = wrapped.get(i);
         }

         if (wrapped.size() > shown) {
            lines[shown - 1] = ctx.trim(String.join(" ", wrapped.subList(shown - 1, wrapped.size())), room);
         }

         this.resetAll.lines = lines;
         int bh = Math.max(16, shown * 10 + 6);
         this.resetAll.setBounds(this.x + 2, this.y + this.h - 4 - bh, bw, bh);
      }
   }

   public record Item(String id, String labelKey, UiItem icon) {
   }

   @FunctionalInterface
   public interface Listener {
      void pageSelected(int var1, NavBar.Item var2);
   }

   private static final class ResetLink extends UiButton {
      static final int PAD_X = 4;
      static final int MAX_LINES = 2;
      boolean rail;
      String[] lines = new String[0];

      ResetLink() {
         super(UiButton.Variant.DANGER_GHOST, null);
      }

      @Override
      protected void render(UiCanvas c, UiContext ctx) {
         if (this.rail) {
            super.render(c, ctx);
         } else {
            boolean enabled = this.isEnabled();
            int bx = this.x + this.shakeOffset();
            int dy = this.pressOffset();
            if (this.isHovered() && enabled) {
               Paint.roundRect(c, bx, this.y + dy, this.w, this.h - dy, 2, -14016487);
            }

            int colour = enabled ? -1748163 : -8031649;
            int n = this.lines.length;
            int ty = this.y + (this.h - (n * 10 - 2)) / 2 + dy;

            for (int i = 0; i < n; i++) {
               c.text(this.lines[i], bx + 4, ty + i * 10, colour, false);
            }

            if (this.showsFocusRing(ctx)) {
               Paint.focusRing(c, bx, this.y + dy, this.w, this.h - dy, 2);
            }

            if (this.isHovered()) {
               ctx.requestCursor(enabled ? UiCursor.POINTER : UiCursor.NOT_ALLOWED);
            }
         }
      }
   }

   public interface Status {
      default boolean unsaved(int index) {
         return false;
      }

      default boolean attention(int index) {
         return false;
      }
   }
}
