package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Sprites;
import java.util.Locale;

public class Badge extends Widget {
   private Badge.Variant variant;
   private String key;
   private String text = "";
   private int epoch = Integer.MIN_VALUE;
   private String upper = "";

   public Badge(Badge.Variant variant, String key) {
      this.variant = variant;
      this.key = key;
   }

   public static Badge literal(Badge.Variant variant, String text) {
      Badge badge = new Badge(variant, null);
      badge.setText(text);
      return badge;
   }

   public Badge.Variant variant() {
      return this.variant;
   }

   public void setVariant(Badge.Variant variant) {
      this.variant = variant;
   }

   public void setKey(String key) {
      this.key = key;
      this.epoch = Integer.MIN_VALUE;
   }

   public void setText(String text) {
      this.key = null;
      this.text = text == null ? "" : text;
      this.upper = this.text.toUpperCase(Locale.ROOT);
   }

   public String shownText(UiContext ctx) {
      if (this.key != null && this.epoch != ctx.textEpoch()) {
         this.text = ctx.tr(this.key);
         this.upper = this.text.toUpperCase(Locale.ROOT);
         this.epoch = ctx.textEpoch();
      }

      return this.upper;
   }

   public int preferredWidth(UiContext ctx) {
      return ctx.textWidth(this.shownText(ctx)) + 10;
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      String word = this.shownText(ctx);

      int fg = switch (this.variant) {
         case INSTALLED -> {
            this.filled(c, 811503406);
            yield -3740018;
         }
         case OFF, IDLE, MUTED -> {
            this.filled(c, -12964830);
            yield -8031649;
         }
         case UPDATE_NEEDED -> {
            this.filled(c, 870667069);
            yield -1748163;
         }
         case NEW, FREE -> {
            this.filled(c, 870947358);
            yield -14502;
         }
         case RESTART -> {
            Paint.roundBorder(c, this.x, this.y, this.w, 10, 2, -1467874);
            yield -14502;
         }
         case DEMO -> {
            Paint.roundRect(c, this.x + 1, this.y + 1, this.w - 2, 8, 1, 1929379840);
            Paint.dashedOutline(c, this.x, this.y, this.w, 10, 1, -1467874);
            yield -14502;
         }
         case SERVER_YES -> {
            Paint.roundBorder(c, this.x, this.y, this.w, 10, 2, -6567090);
            yield -3740018;
         }
         case SERVER_NO -> {
            Paint.roundBorder(c, this.x, this.y, this.w, 10, 2, -1748163);
            yield -1748163;
         }
         default -> throw new AssertionError(this.variant);
      };
      int tw = ctx.textWidth(word);
      if (tw > this.w - 10) {
         word = ctx.trim(word, Math.max(0, this.w - 10));
         tw = ctx.textWidth(word);
      }

      c.text(word, this.x + (this.w - tw) / 2, this.y + 1, fg, false);
   }

   private void filled(UiCanvas c, int argb) {
      Paint.pill(c, this.x, this.y, this.w, Sprites.BADGE_CAP_L, Sprites.BADGE_CAP_R, argb);
   }

   public enum Variant {
      INSTALLED,
      OFF,
      IDLE,
      MUTED,
      UPDATE_NEEDED,
      NEW,
      FREE,
      RESTART,
      DEMO,
      SERVER_YES,
      SERVER_NO;
   }
}
