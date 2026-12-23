package top.cnpcplus.transport.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class TransportImage {
   private static final int MAX_TILES = 8192;

   private TransportImage() {
   }

   public static void draw(GuiGraphics g, ResourceLocation tex, int srcW, int srcH, int x, int y, int w, int h, int mode, int offX, int offY) {
      if (g != null && tex != null && w > 0 && h > 0) {
         if (srcW > 0 && srcH > 0) {
            if (mode == 0) {
               mode = 4;
            }

            switch (mode) {
               case 1:
                  g.blit(tex, x + offX, y + offY, w, h, 0.0F, 0.0F, srcW, srcH, srcW, srcH);
                  break;
               case 2: {
                  double s = Math.min(1.0, Math.min((double)w / srcW, (double)h / srcH));
                  int tileW = Math.max(1, (int)Math.round(srcW * s));
                  int tileH = Math.max(1, (int)Math.round(srcH * s));
                  int cols = (w + tileW - 1) / tileW + 1;
                  int rows = (h + tileH - 1) / tileH + 1;
                  if ((long)cols * rows > 8192L) {
                     drawFit(g, tex, srcW, srcH, x, y, w, h, offX, offY);
                     return;
                  }

                  int startX = x + offX;
                  int startY = y + offY;

                  while (startX > x) {
                     startX -= tileW;
                  }

                  while (startY > y) {
                     startY -= tileH;
                  }

                  for (int ty = startY; ty < y + h; ty += tileH) {
                     for (int tx = startX; tx < x + w; tx += tileW) {
                        g.blit(tex, tx, ty, tileW, tileH, 0.0F, 0.0F, srcW, srcH, srcW, srcH);
                     }
                  }
                  break;
               }
               case 3: {
                  double s = Math.min(1.0, Math.min((double)w / srcW, (double)h / srcH));
                  int dw = Math.max(1, (int)Math.round(srcW * s));
                  int dh = Math.max(1, (int)Math.round(srcH * s));
                  int dx = x + (w - dw) / 2 + offX;
                  int dy = y + (h - dh) / 2 + offY;
                  g.blit(tex, dx, dy, dw, dh, 0.0F, 0.0F, srcW, srcH, srcW, srcH);
                  break;
               }
               default:
                  drawFit(g, tex, srcW, srcH, x, y, w, h, offX, offY);
            }
         }
      }
   }

   private static void drawFit(GuiGraphics g, ResourceLocation tex, int srcW, int srcH, int x, int y, int w, int h, int offX, int offY) {
      double s = Math.min((double)w / srcW, (double)h / srcH);
      int dw = Math.max(1, (int)Math.round(srcW * s));
      int dh = Math.max(1, (int)Math.round(srcH * s));
      int dx = x + (w - dw) / 2 + offX;
      int dy = y + (h - dh) / 2 + offY;
      g.blit(tex, dx, dy, dw, dh, 0.0F, 0.0F, srcW, srcH, srcW, srcH);
   }
}
