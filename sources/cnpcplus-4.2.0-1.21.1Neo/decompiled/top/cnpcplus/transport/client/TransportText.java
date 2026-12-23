package top.cnpcplus.transport.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import top.cnpcplus.text.StyledText;

public final class TransportText {
   private TransportText() {
   }

   public static void draw(GuiGraphics g, Font font, String text, int x, int y, int size, int color) {
      draw(g, font, text, x, y, size / 9.0F, color, false);
   }

   public static void draw(GuiGraphics g, Font font, String text, int x, int y, float scale, int color, boolean shadow) {
      if (text != null && !text.isEmpty() && !(scale <= 0.0F)) {
         if (Math.abs(scale - 1.0F) < 0.02F) {
            g.drawString(font, text, x, y, color, shadow);
         } else {
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(x, y, 0.0F);
            pose.scale(scale, scale, 1.0F);
            g.drawString(font, text, 0, 0, color, shadow);
            pose.popPose();
         }
      }
   }

   public static float fit(Font font, String text, int maxWidth) {
      int w = font.width(text == null ? "" : text);
      return w <= 0 ? 1.0F : Math.min(1.0F, (float)maxWidth / w);
   }

   public static int width(Font font, String text, float scale) {
      return Math.round(font.width(text == null ? "" : text) * scale);
   }

   public static int drawMultiline(GuiGraphics g, Font font, String text, int x, int y, int size, int color, int maxWidth) {
      return drawStyled(g, font, text, "", x, y, size, color, maxWidth);
   }

   public static int lineHeight(int size) {
      return Math.max(1, size) + Math.max(2, size / 4);
   }

   public static int drawStyled(GuiGraphics g, Font font, String text, String spans, int x, int y, int size, int baseColor, int maxWidth) {
      if (text != null && !text.isEmpty() && size > 0) {
         float scale = size / 9.0F;
         List<StyledText.Line> lines = new StyledText(text, spans).legacy().lines(maxWidth > 0 ? maxWidth / scale : 0.0, component -> font.width(component));
         PoseStack pose = g.pose();
         pose.pushPose();

         try {
            pose.translate(x, y, 0.0F);
            pose.scale(scale, scale, 1.0F);

            for (int row = 0; row < lines.size(); row++) {
               g.drawString(font, lines.get(row).component(), 0, Math.round(row * lineHeight(size) / scale), baseColor, false);
            }
         } finally {
            pose.popPose();
         }

         return lines.size() * lineHeight(size);
      } else {
         return 0;
      }
   }

   public static String stylePrefix(int flags) {
      StringBuilder sb = new StringBuilder();
      if ((flags & 1) != 0) {
         sb.append('§').append('l');
      }

      if ((flags & 2) != 0) {
         sb.append('§').append('n');
      }

      if ((flags & 4) != 0) {
         sb.append('§').append('o');
      }

      return sb.toString();
   }
}
