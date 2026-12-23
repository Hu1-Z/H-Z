package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.anim.Spring;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiCursor;
import dev.rilith.swinginglanterns.client.ui.core.UiItem;
import dev.rilith.swinginglanterns.client.ui.core.UiSound;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import java.util.Objects;

public class HeaderLanterns extends Widget {
   public static final int COUNT = 3;
   public static final int SPACING = 40;
   public static final int EDGE = 8;
   public static final int WIDTH = 96;
   public static final int HEIGHT = 34;
   public static final int MIN_SCREEN_WIDTH = 640;
   private static final int[] CHAIN = new int[]{16, 13, 18};
   private static final int ITEM_OVERLAP = 1;
   private static final float KICK_DEG_PER_S = 90.0F;
   private static final float KICK_OMEGA = 6.5F;
   private static final float KICK_ZETA = 0.15F;
   private static final float MAX_ANGLE_DEG = 30.0F;
   private final HeaderLanterns.WindSample wind;
   private final Spring[] kicks = new Spring[3];
   private final float[] angle = new float[3];
   private final int[] itemX = new int[3];
   private final int[] itemY = new int[3];
   private int hovered = -1;
   private boolean drawn;

   public HeaderLanterns(HeaderLanterns.WindSample wind) {
      this.wind = Objects.requireNonNull(wind, "wind");

      for (int i = 0; i < 3; i++) {
         this.kicks[i] = new Spring(6.5F, 0.15F).epsilon(0.05F);
      }
   }

   public static boolean shownAt(int screenWidth) {
      return screenWidth >= 640;
   }

   public void kick(int lantern, float degreesPerSecond) {
      this.kicks[lantern].kick(degreesPerSecond);
   }

   public float angle(int lantern) {
      return this.angle[lantern];
   }

   public int itemX(int lantern) {
      return this.itemX[lantern];
   }

   public int itemY(int lantern) {
      return this.itemY[lantern];
   }

   public boolean drawn() {
      return this.drawn;
   }

   @Override
   public void tick(float dtMs) {
      for (int i = 0; i < 3; i++) {
         this.kicks[i].step(dtMs);
      }
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      this.drawn = ctx.quality().extrasEnabled();
      this.hovered = -1;
      if (this.drawn) {
         boolean sway = ctx.ambientMotion();
         long now = ctx.now();

         for (int i = 0; i < 3; i++) {
            float degrees = this.kicks[i].value() + (sway ? this.wind.swayDegrees(i, now) : 0.0F);
            if (!Float.isFinite(degrees)) {
               degrees = 0.0F;
            }

            degrees = Math.max(-30.0F, Math.min(30.0F, degrees));
            this.angle[i] = degrees;
            double radians = Math.toRadians(degrees);
            int anchorX = this.x + 8 + i * 40;
            int endX = anchorX + (int)Math.round(CHAIN[i] * Math.sin(radians));
            int endY = this.y + (int)Math.round(CHAIN[i] * Math.cos(radians));
            Paint.steppedLine(c, anchorX, this.y, endX, endY, -12899037);
            this.itemX[i] = endX - 8;
            this.itemY[i] = endY - 1;
            c.item(UiItem.LANTERN, this.itemX[i], this.itemY[i]);
            if (ctx.mouseOver(this.itemX[i], this.itemY[i], 16, 16)) {
               this.hovered = i;
            }
         }

         if (this.hovered >= 0) {
            ctx.requestCursor(UiCursor.POINTER);
         }
      }
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      if (button == 0 && this.drawn && this.isVisible()) {
         for (int i = 0; i < 3; i++) {
            int ix = this.itemX[i];
            int iy = this.itemY[i];
            if (mx >= ix && my >= iy && mx < ix + 16 && my < iy + 16) {
               this.kick(i, mx < ix + 8.0 ? 90.0F : -90.0F);
               ctx.play(UiSound.HEADER_LANTERN);
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @FunctionalInterface
   public interface WindSample {
      float swayDegrees(int var1, long var2);
   }
}
