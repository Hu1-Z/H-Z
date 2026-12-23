package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;

public class SearchField extends Widget {
   public static final String PLACEHOLDER_KEY = "gui.swinginglanterns.search";
   public static final int MAX_LENGTH = 64;
   public static final int HEIGHT = 16;
   private static final int TEXT_X = 16;
   private static final int ICON_X = 4;
   private static final int CLEAR_W = 12;
   private static final long BLINK_MS = 530L;
   private final StringBuilder text = new StringBuilder();
   private String value = "";
   private int caret;
   private boolean allSelected;
   private int viewStart;
   private String visible = "";
   private int caretPx;
   private long lastEditMs;
   private boolean compact;
   private SearchField.Listener listener;
   private String placeholder = "";
   private String placeholderShort = "";
   private int placeholderW;
   private int placeholderShortW;
   private boolean placeholderShortened;
   private int epoch = Integer.MIN_VALUE;
   private float hover;

   public SearchField() {
      this.setFocusable(true);
   }

   public static boolean isFocusShortcut(int key, int mods) {
      return UiKeys.ctrlKey(key, mods, 70);
   }

   public static boolean isSlashShortcut(int codepoint) {
      return codepoint == 47;
   }

   public void setListener(SearchField.Listener listener) {
      this.listener = listener;
   }

   public String text() {
      return this.value;
   }

   public void setText(String s, boolean notify, UiContext ctx) {
      this.text.setLength(0);
      if (s != null) {
         int end = Math.min(s.length(), 64);
         if (end > 0 && end < s.length() && Character.isHighSurrogate(s.charAt(end - 1)) && Character.isLowSurrogate(s.charAt(end))) {
            end--;
         }

         this.text.append(s, 0, end);
      }

      this.caret = this.text.length();
      this.allSelected = false;
      this.changed(ctx, notify);
   }

   public void clear(UiContext ctx) {
      if (this.text.length() > 0) {
         this.setText("", true, ctx);
      }
   }

   public void setCompact(boolean compact) {
      this.compact = compact;
   }

   public boolean isCompact() {
      return this.compact;
   }

   public boolean isExpanded() {
      return !this.compact || this.isFocused() || this.text.length() > 0;
   }

   public boolean escape(UiContext ctx) {
      if (this.text.length() > 0) {
         this.clear(ctx);
         return true;
      } else if (this.isFocused()) {
         ctx.focus().blur();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean wantsTextInput() {
      return true;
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
      if (this.epoch != ctx.textEpoch()) {
         this.placeholder = ctx.tr("gui.swinginglanterns.search");
         this.placeholderShort = withoutShortcut(this.placeholder);
         this.placeholderW = ctx.textWidth(this.placeholder);
         this.placeholderShortW = ctx.textWidth(this.placeholderShort);
         this.epoch = ctx.textEpoch();
         this.changed(ctx, false);
      }

      boolean focused = this.isFocused();
      if (!this.isExpanded()) {
         int fill = Theme.lerpArgb(-14016487, -12964830, this.hover);
         Paint.roundPanel(c, this.x, this.y, this.w, this.h, 2, fill, -12899037);
         Sprites.draw(
            c,
            Sprites.SEARCH,
            this.x + (this.w - Sprites.SEARCH.w()) / 2,
            this.y + (this.h - Sprites.SEARCH.h()) / 2,
            Theme.lerpArgb(-4018534, -529187, this.hover)
         );
         if (this.isHovered()) {
            ctx.requestCursor(UiCursor.POINTER);
         }
      } else {
         int border = focused ? -4691438 : Theme.lerpArgb(-10730187, -4691438, this.hover * 0.5F);
         Paint.roundPanel(c, this.x, this.y, this.w, this.h, 2, -15528437, border);
         int ty = this.y + (this.h - 8) / 2;
         Sprites.draw(c, Sprites.SEARCH, this.x + 4, ty, focused ? -4018534 : -8031649);
         int tx = this.x + 16;
         int textRight = this.textRight();
         c.pushClip(tx - 1, this.y + 1, textRight, this.y + this.h - 1);
         this.placeholderShortened = false;
         if (this.text.length() == 0) {
            int room = Math.max(0, textRight - tx);
            String shown = this.placeholder;
            if (this.placeholderW > room) {
               this.placeholderShortened = this.placeholderShort.length() < this.placeholder.length();
               shown = this.placeholderShortW <= room ? this.placeholderShort : ctx.trim(this.placeholderShort, room);
            }

            c.text(shown, tx, ty, -8031649, false);
         } else {
            if (this.allSelected) {
               c.fill(tx - 1, ty - 1, tx + ctx.textWidth(this.visible) + 1, ty + 9, -4691438);
            }

            c.text(this.visible, tx, ty, -529187, false);
         }

         boolean caretOn = ctx.reducedMotion() || (ctx.now() - this.lastEditMs) / 530L % 2L == 0L;
         if (focused && caretOn && !this.allSelected) {
            c.fill(tx + this.caretPx, ty - 1, tx + this.caretPx + 1, ty + 9, -529187);
         }

         c.popClip();
         if (this.text.length() > 0) {
            boolean overClear = ctx.mouseOver(this.x + this.w - 12, this.y, 12, this.h);
            Sprites.draw(c, Sprites.CLOSE, this.x + this.w - 12 + (12 - Sprites.CLOSE.w()) / 2 - 1, ty, overClear ? -529187 : -8031649);
            if (overClear) {
               ctx.requestCursor(UiCursor.POINTER);
               return;
            }
         }

         if (this.isHovered()) {
            ctx.requestCursor(UiCursor.TEXT);
         }
      }
   }

   @Override
   protected void offerTooltip(UiContext ctx) {
      if ((!this.isExpanded() || this.placeholderShortened) && !this.placeholder.isEmpty()) {
         ctx.requestTooltip(this, this.placeholder, null, this.x, this.y, this.w, this.h, !this.isHovered());
      }
   }

   public boolean placeholderShortened() {
      return this.placeholderShortened;
   }

   static String withoutShortcut(String placeholder) {
      int open = placeholder.lastIndexOf(40);
      return open > 0 && placeholder.endsWith(")") ? placeholder.substring(0, open).stripTrailing() : placeholder;
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      if (!this.contains(mx, my)) {
         return false;
      }

      if (this.isFocusable()) {
         ctx.focus().focus(this, false);
      }

      if (button != 0) {
         return true;
      } else if (this.text.length() > 0 && mx >= this.x + this.w - 12) {
         this.clear(ctx);
         return true;
      } else {
         this.allSelected = false;
         this.caret = this.caretIndexAt(mx - (this.x + 16), ctx);
         this.changed(ctx, false);
         return true;
      }
   }

   @Override
   public boolean key(int key, int mods, UiContext ctx) {
      if (key == 256) {
         return this.escape(ctx);
      }

      if (key != 258 && key != 265 && key != 264 && key != 266 && key != 267) {
         boolean ctrl = UiKeys.ctrl(mods);
         if (!ctrl || key != 65 && key != 70) {
            if (ctrl && key != 259 && key != 263 && key != 262) {
               return false;
            }

            boolean notify = false;
            switch (key) {
               case 259:
                  if (this.allSelected) {
                     this.text.setLength(0);
                     this.caret = 0;
                  } else if (this.caret > 0) {
                     int from = ctrl ? this.wordStart(this.caret) : this.previousCodePoint(this.caret);
                     this.text.delete(from, this.caret);
                     this.caret = from;
                  }

                  notify = true;
                  break;
               case 260:
               case 264:
               case 265:
               case 266:
               case 267:
               default:
                  return !UiKeys.isModifier(key);
               case 261:
                  if (this.allSelected) {
                     this.text.setLength(0);
                     this.caret = 0;
                  } else if (this.caret < this.text.length()) {
                     this.text.delete(this.caret, this.nextCodePoint(this.caret));
                  }

                  notify = true;
                  break;
               case 262:
                  this.caret = this.allSelected ? this.text.length() : (ctrl ? this.wordEnd(this.caret) : this.nextCodePoint(this.caret));
                  break;
               case 263:
                  this.caret = this.allSelected ? 0 : (ctrl ? this.wordStart(this.caret) : this.previousCodePoint(this.caret));
                  break;
               case 268:
                  this.caret = 0;
                  break;
               case 269:
                  this.caret = this.text.length();
            }

            this.allSelected = false;
            this.changed(ctx, notify);
            return true;
         } else {
            this.allSelected = this.text.length() > 0;
            this.caret = this.text.length();
            this.changed(ctx, false);
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean charTyped(int codepoint, UiContext ctx) {
      if (codepoint >= 32 && codepoint != 127 && Character.isValidCodePoint(codepoint)) {
         if (this.allSelected) {
            this.text.setLength(0);
            this.caret = 0;
            this.allSelected = false;
         }

         int units = Character.charCount(codepoint);
         if (this.text.length() + units > 64) {
            return true;
         }

         this.text.insert(this.caret, Character.toChars(codepoint));
         this.caret += units;
         this.changed(ctx, true);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public String narration(UiContext ctx) {
      return this.text.length() > 0 ? this.value : this.placeholder;
   }

   private int textRight() {
      return this.x + this.w - (this.text.length() > 0 ? 12 : 3);
   }

   private void changed(UiContext ctx, boolean notify) {
      String before = this.value;
      this.value = this.text.toString();
      this.caret = boundary(this.value, Math.max(0, Math.min(this.caret, this.value.length())));
      int room = Math.max(1, this.textRight() - (this.x + 16) - 1);
      if (this.caret < this.viewStart) {
         this.viewStart = this.caret;
      }

      this.viewStart = boundary(this.value, Math.min(this.viewStart, this.value.length()));

      while (this.viewStart < this.caret && ctx.textWidth(this.value.substring(this.viewStart, this.caret)) > room) {
         this.viewStart = this.value.offsetByCodePoints(this.viewStart, 1);
      }

      while (this.viewStart > 0 && ctx.textWidth(this.value.substring(this.value.offsetByCodePoints(this.viewStart, -1))) <= room) {
         this.viewStart = this.value.offsetByCodePoints(this.viewStart, -1);
      }

      this.visible = this.value.substring(this.viewStart);
      this.caretPx = ctx.textWidth(this.value.substring(this.viewStart, this.caret));
      this.lastEditMs = ctx.now();
      if (notify && this.listener != null && !this.value.equals(before)) {
         this.listener.searchChanged(this.value);
      }
   }

   private int caretIndexAt(double localX, UiContext ctx) {
      int best = this.viewStart;
      double bestDistance = Math.abs(localX);
      int i = this.viewStart;

      while (i < this.value.length()) {
         i = this.value.offsetByCodePoints(i, 1);
         double distance = Math.abs(localX - ctx.textWidth(this.value.substring(this.viewStart, i)));
         if (distance < bestDistance) {
            best = i;
            bestDistance = distance;
         }
      }

      return best;
   }

   private int previousCodePoint(int from) {
      return from <= 0 ? 0 : Character.offsetByCodePoints(this.text, from, -1);
   }

   private int nextCodePoint(int from) {
      return from >= this.text.length() ? this.text.length() : Character.offsetByCodePoints(this.text, from, 1);
   }

   private static int boundary(String s, int index) {
      return index > 0 && index < s.length() && Character.isLowSurrogate(s.charAt(index)) && Character.isHighSurrogate(s.charAt(index - 1)) ? index - 1 : index;
   }

   private int wordStart(int from) {
      int i = from;

      while (i > 0 && this.text.charAt(i - 1) == ' ') {
         i--;
      }

      while (i > 0 && this.text.charAt(i - 1) != ' ') {
         i--;
      }

      return i;
   }

   private int wordEnd(int from) {
      int i = from;
      int n = this.text.length();

      while (i < n && this.text.charAt(i) == ' ') {
         i++;
      }

      while (i < n && this.text.charAt(i) != ' ') {
         i++;
      }

      return i;
   }

   @FunctionalInterface
   public interface Listener {
      void searchChanged(String var1);
   }
}
