package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.core.UiSound;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;

public class NumberField extends Widget {
   public static final int MAX_LENGTH = 12;
   public static final int PAD_X = 3;
   private static final long BLINK_MS = 530L;
   private final StringBuilder text = new StringBuilder(12);
   private String shown = "";
   private int caret;
   private boolean allSelected;
   private int caretPx;
   private int selectedPx;
   private long lastEditMs;
   private boolean open;
   private NumberField.Target target;
   private float shakeMs = -1.0F;

   public NumberField() {
      this.setFocusable(false);
   }

   public static double parse(String s) {
      if (s == null) {
         return Double.NaN;
      }

      String t = s.trim();
      int n = t.length();
      if (n == 0) {
         return Double.NaN;
      }

      int i = 0;
      if (t.charAt(0) == '-' || t.charAt(0) == '+') {
         i = 1;
      }

      int digits = 0;
      int separators = 0;

      for (int j = i; j < n; j++) {
         char ch = t.charAt(j);
         if (ch >= '0' && ch <= '9') {
            digits++;
         } else {
            if (ch != '.' && ch != ',') {
               return Double.NaN;
            }

            separators++;
         }
      }

      return digits != 0 && separators <= 1 ? Double.parseDouble(t.replace(',', '.')) : Double.NaN;
   }

   public void open(NumberField.Target target, UiContext ctx) {
      if (target == null) {
         throw new NullPointerException("target");
      }

      this.target = target;
      this.open = true;
      this.text.setLength(0);
      String initial = target.initialText(ctx);
      if (initial != null) {
         for (int i = 0; i < initial.length() && this.text.length() < 12; i++) {
            this.text.append(initial.charAt(i));
         }
      }

      this.caret = this.text.length();
      this.allSelected = this.text.length() > 0;
      this.edited(ctx);
   }

   public boolean isOpen() {
      return this.open;
   }

   public String text() {
      return this.shown;
   }

   public boolean allSelected() {
      return this.allSelected;
   }

   public boolean commit(UiContext ctx) {
      if (!this.open) {
         return true;
      } else {
         double value = parse(this.shown);
         if (Double.isNaN(value)) {
            this.shakeMs = 0.0F;
            ctx.play(UiSound.DISABLED);
            return false;
         } else {
            NumberField.Target t = this.close();
            t.commit(value, ctx);
            return true;
         }
      }
   }

   public void commitOrCancel(UiContext ctx) {
      if (this.open) {
         if (Double.isNaN(parse(this.shown))) {
            this.cancel(ctx);
         } else {
            this.commit(ctx);
         }
      }
   }

   public void cancel(UiContext ctx) {
      if (this.open) {
         this.close().cancelled(ctx);
      }
   }

   public int preferredWidth(UiContext ctx) {
      return ctx.textWidth(this.shown) + 6 + 1;
   }

   @Override
   public boolean wantsTextInput() {
      return this.open;
   }

   @Override
   public void tick(float dtMs) {
      if (this.shakeMs >= 0.0F) {
         this.shakeMs += dtMs;
         if (this.shakeMs >= 150.0F) {
            this.shakeMs = -1.0F;
         }
      }
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      if (this.open) {
         int bx = this.x + ToggleSwitch.shakePx(this.shakeMs);
         Paint.roundPanel(c, bx, this.y, this.w, this.h, 2, -15528437, -1467874);
         int tx = bx + 3;
         int ty = this.y + (this.h - 8) / 2;
         c.pushClip(bx + 1, this.y + 1, bx + this.w - 1, this.y + this.h - 1);
         if (this.allSelected && this.selectedPx > 0) {
            c.fill(tx - 1, ty - 1, tx + this.selectedPx + 1, ty + 9, -4691438);
         }

         c.text(this.shown, tx, ty, -529187, false);
         boolean caretOn = ctx.reducedMotion() || (ctx.now() - this.lastEditMs) / 530L % 2L == 0L;
         if (caretOn && !this.allSelected) {
            c.fill(tx + this.caretPx, ty - 1, tx + this.caretPx + 1, ty + 9, -529187);
         }

         c.popClip();
         if (this.isHovered()) {
            ctx.requestCursor(UiCursor.TEXT);
         }
      }
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      if (this.open && this.contains(mx, my)) {
         if (button == 0) {
            this.allSelected = false;
            this.caret = this.caretIndexAt(mx - (this.x + 3), ctx);
            this.edited(ctx);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int key, int mods, UiContext ctx) {
      if (!this.open || key == 258) {
         return false;
      }

      if (UiKeys.enter(key)) {
         this.commit(ctx);
         return true;
      }

      if (key == 256) {
         this.cancel(ctx);
         return true;
      }

      if (UiKeys.ctrlKey(key, mods, 65)) {
         this.allSelected = this.text.length() > 0;
         this.caret = this.text.length();
         this.edited(ctx);
         return true;
      }

      switch (key) {
         case 259:
            if (this.allSelected) {
               this.text.setLength(0);
               this.caret = 0;
            } else if (this.caret > 0) {
               this.text.deleteCharAt(this.caret - 1);
               this.caret--;
            }
            break;
         case 260:
         case 264:
         case 265:
         case 266:
         case 267:
         default:
            return true;
         case 261:
            if (this.allSelected) {
               this.text.setLength(0);
               this.caret = 0;
            } else if (this.caret < this.text.length()) {
               this.text.deleteCharAt(this.caret);
            }
            break;
         case 262:
            this.caret = this.allSelected ? this.text.length() : Math.min(this.text.length(), this.caret + 1);
            break;
         case 263:
            this.caret = this.allSelected ? 0 : Math.max(0, this.caret - 1);
            break;
         case 268:
            this.caret = 0;
            break;
         case 269:
            this.caret = this.text.length();
      }

      this.allSelected = false;
      this.edited(ctx);
      return true;
   }

   @Override
   public boolean charTyped(int codepoint, UiContext ctx) {
      if (!this.open) {
         return false;
      }

      boolean digit = codepoint >= 48 && codepoint <= 57;
      boolean separator = codepoint == 46 || codepoint == 44;
      boolean sign = codepoint == 45;
      if (!digit && !separator && !sign) {
         return true;
      }

      if (this.allSelected) {
         this.text.setLength(0);
         this.caret = 0;
         this.allSelected = false;
      }

      if (sign && this.caret != 0) {
         return true;
      }

      if (this.text.length() >= 12) {
         return true;
      }

      this.text.insert(this.caret, (char)codepoint);
      this.caret++;
      this.edited(ctx);
      return true;
   }

   private NumberField.Target close() {
      NumberField.Target t = this.target;
      this.open = false;
      this.target = null;
      this.allSelected = false;
      return t;
   }

   private void edited(UiContext ctx) {
      this.shown = this.text.toString();
      this.caretPx = ctx.textWidth(this.shown.substring(0, this.caret));
      this.selectedPx = ctx.textWidth(this.shown);
      this.lastEditMs = ctx.now();
   }

   private int caretIndexAt(double localX, UiContext ctx) {
      int best = 0;
      double bestDistance = Math.abs(localX);

      for (int i = 1; i <= this.shown.length(); i++) {
         double distance = Math.abs(localX - ctx.textWidth(this.shown.substring(0, i)));
         if (distance < bestDistance) {
            best = i;
            bestDistance = distance;
         }
      }

      return best;
   }

   public interface Target {
      String initialText(UiContext var1);

      void commit(double var1, UiContext var3);

      default void cancelled(UiContext ctx) {
      }
   }
}
