package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import java.util.List;

public final class TooltipLayer {
   private static final int ANCHOR_GAP = 2;
   private static final int SCREEN_MARGIN = 2;
   private static final int TITLE_GAP = 2;
   private Object owner;
   private String title;
   private String body;
   private int anchorX0;
   private int anchorY0;
   private int anchorX1;
   private int anchorY1;
   private int withinWidth;
   private boolean withinBelow;
   private float waitMs;
   private float alpha;
   private int boxX;
   private int boxY;
   private int boxW;
   private int boxH;

   public void render(UiCanvas c, UiContext ctx) {
      UiContext.TooltipRequest request = ctx.tooltip();
      float fadeStep = ctx.stepMs() / 100.0F;
      if (request.active()) {
         if (request.owner() != this.owner) {
            this.owner = request.owner();
            this.waitMs = 0.0F;
            this.alpha = 0.0F;
         }

         this.title = request.title();
         this.body = request.body();
         this.anchorX0 = request.x0();
         this.anchorY0 = request.y0();
         this.anchorX1 = request.x1();
         this.anchorY1 = request.y1();
         this.withinWidth = request.withinWidth();
         this.withinBelow = request.belowWithin();
         if (request.immediate()) {
            this.waitMs = 350.0F;
         } else if (this.waitMs < 350.0F) {
            this.waitMs = this.waitMs + ctx.dt();
         }

         if (this.waitMs >= 350.0F) {
            this.alpha = Math.min(1.0F, this.alpha + fadeStep);
         }
      } else if (this.owner != null) {
         this.alpha = Math.max(0.0F, this.alpha - fadeStep);
         if (this.alpha <= 0.0F) {
            this.owner = null;
            this.title = null;
            this.body = null;
         }
      }

      if (this.owner != null && !(this.alpha <= 0.0F)) {
         this.draw(c, ctx);
      }
   }

   public void hide() {
      this.owner = null;
      this.title = null;
      this.body = null;
      this.alpha = 0.0F;
      this.waitMs = 0.0F;
   }

   public boolean visible() {
      return this.owner != null && this.alpha > 0.0F;
   }

   public float alpha() {
      return this.alpha;
   }

   public Object owner() {
      return this.owner;
   }

   public int boxX() {
      return this.boxX;
   }

   public int boxY() {
      return this.boxY;
   }

   public int boxWidth() {
      return this.boxW;
   }

   public int boxHeight() {
      return this.boxH;
   }

   private void draw(UiCanvas c, UiContext ctx) {
      int pad = 5;
      int maxBox = this.withinWidth > 0 ? Math.min(200, this.withinWidth) : 200;
      int maxText = Math.max(1, maxBox - 2 * pad);
      List<String> titleLines = this.title != null && !this.title.isEmpty() ? ctx.wrap(this.title, maxText) : null;
      List<String> bodyLines = this.body != null && !this.body.isEmpty() ? ctx.wrap(this.body, maxText) : null;
      int lines = (titleLines == null ? 0 : titleLines.size()) + (bodyLines == null ? 0 : bodyLines.size());
      if (lines != 0) {
         int textW = Math.max(widest(ctx, titleLines), widest(ctx, bodyLines));
         this.boxW = textW + 2 * pad;
         this.boxH = 2 * pad + lines * 10 - 2 + (titleLines != null && bodyLines != null ? 2 : 0);
         int screenW = c.width();
         int screenH = c.height();
         int below = this.anchorY1 + 2;
         int above = this.anchorY0 - 2 - this.boxH;
         if (this.withinWidth > 0 && this.withinBelow) {
            this.boxX = Math.max(2, Math.min(this.anchorX0, screenW - 2 - this.boxW));
            this.boxY = Math.max(2, Math.min(below, screenH - 2 - this.boxH));
         } else if (this.withinWidth > 0) {
            this.boxX = Math.max(2, Math.min(this.anchorX1 - this.boxW, screenW - 2 - this.boxW));
            this.boxY = above >= 2 ? above : Math.min(below, screenH - 2 - this.boxH);
         } else {
            this.boxX = Math.max(2, Math.min(this.anchorX0, screenW - 2 - this.boxW));
            if (below + this.boxH <= screenH - 2) {
               this.boxY = below;
            } else if (above >= 2) {
               this.boxY = above;
            } else {
               this.boxY = Math.max(2, screenH - 2 - this.boxH);
            }
         }

         c.pushAlpha(this.alpha);
         Paint.dropShadow(c, this.boxX, this.boxY, this.boxW, this.boxH, 2, 1610612736);
         Paint.roundPanel(c, this.boxX, this.boxY, this.boxW, this.boxH, 2, -267055349, -4691438);
         int ty = this.boxY + pad;
         if (titleLines != null) {
            for (int i = 0; i < titleLines.size(); i++) {
               c.text(titleLines.get(i), this.boxX + pad, ty, -529187, false);
               ty += 10;
            }

            if (bodyLines != null) {
               ty += 2;
            }
         }

         if (bodyLines != null) {
            for (int i = 0; i < bodyLines.size(); i++) {
               c.text(bodyLines.get(i), this.boxX + pad, ty, -4018534, false);
               ty += 10;
            }
         }

         c.popAlpha();
      }
   }

   private static int widest(UiContext ctx, List<String> lines) {
      if (lines == null) {
         return 0;
      }

      int widest = 0;

      for (int i = 0; i < lines.size(); i++) {
         widest = Math.max(widest, ctx.textWidth(lines.get(i)));
      }

      return widest;
   }
}
