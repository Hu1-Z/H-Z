package bin.cnpcplus.gui;

import net.minecraft.client.gui.GuiGraphics;

public final class TextScrollBar {
   public static final int WIDTH = 6;

   private TextScrollBar() {
   }

   public static int clamp(int row, int totalRows, int visibleRows) {
      return Math.max(0, Math.min(row, Math.max(0, totalRows - visibleRows)));
   }

   public static int rowForMouse(int mouseY, int top, int bottom, int totalRows, int visibleRows) {
      if (totalRows > visibleRows && visibleRows > 0 && bottom > top) {
         int track = bottom - top;
         int thumb = Math.min(track, Math.max(10, track * visibleRows / totalRows));
         int travel = track - thumb;
         if (travel <= 0) {
            return 0;
         }

         int maxScroll = totalRows - visibleRows;
         return clamp((mouseY - top - thumb / 2) * maxScroll / travel, totalRows, visibleRows);
      } else {
         return 0;
      }
   }

   public static void draw(GuiGraphics graphics, int x, int top, int bottom, int totalRows, int visibleRows, int rowStart) {
      if (totalRows > visibleRows && visibleRows > 0 && bottom > top) {
         int track = bottom - top;
         int maxScroll = totalRows - visibleRows;
         int thumb = Math.min(track, Math.max(10, track * visibleRows / totalRows));
         int thumbTop = top + (track - thumb) * clamp(rowStart, totalRows, visibleRows) / maxScroll;
         graphics.pose().pushPose();
         graphics.pose().translate(0.0F, 0.0F, 200.0F);
         graphics.fill(x, top, x + 6, bottom, -534765536);
         graphics.fill(x + 1, thumbTop, x + 6 - 1, thumbTop + thumb, -3092272);
         graphics.fill(x + 1, thumbTop, x + 2, thumbTop + thumb, -1);
         graphics.pose().popPose();
      }
   }
}
