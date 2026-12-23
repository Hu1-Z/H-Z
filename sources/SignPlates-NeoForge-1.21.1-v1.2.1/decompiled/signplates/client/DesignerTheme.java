package signplates.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import signplates.SignPlatesConfig;

final class DesignerTheme {
   private static final ResourceLocation PANEL = texture("panel");
   private static final ResourceLocation INSET = texture("inset");
   private static final ResourceLocation SLOT = texture("slot");
   private static final ResourceLocation SCROLL = texture("scrollbar");

   private static ResourceLocation texture(String name) {
      return ResourceLocation.fromNamespaceAndPath("sign_plates", "textures/gui/designer/vanilla/" + name + ".png");
   }

   private DesignerTheme() {
   }

   static boolean vanilla() {
      return SignPlatesConfig.vanillaGui();
   }

   static int label() {
      return vanilla() ? -12566464 : -2563605;
   }

   static int title() {
      return vanilla() ? -12566464 : -985864;
   }

   static int secondary() {
      return vanilla() ? -10461088 : -4866877;
   }

   static int required(boolean missing) {
      return missing ? (vanilla() ? -5636096 : -38808) : (vanilla() ? -12566464 : -2038035);
   }

   static void panel(GuiGraphics g, int x, int y, int w, int h) {
      if (vanilla()) {
         nine(g, PANEL, x - 1, y - 1, w + 2, h + 2, 16, 16, 4);
      } else {
         g.fill(x - 1, y - 1, x + w + 1, y + h + 1, -8615014);
         g.fill(x, y, x + w, y + h, -14341068);
      }
   }

   static void inset(GuiGraphics g, int x, int y, int w, int h) {
      if (vanilla()) {
         nine(g, INSET, x, y, w, h, 8, 8, 1);
      } else {
         g.fill(x, y, x + w, y + h, -15394272);
      }
   }

   static void scrollbar(GuiGraphics g, int x, int y, int h, boolean dragging) {
      if (vanilla()) {
         nine(g, SCROLL, x, y, 6, h, 6, 15, 1);
      } else {
         g.fill(x, y, x + 6, y + h, dragging ? -1905934 : -8022619);
      }
   }

   static void slot(GuiGraphics g, int x, int y, int w, int h, boolean hover, boolean selected, boolean original) {
      if (vanilla()) {
         g.blit(SLOT, x, y, 0.0F, 0.0F, 22, 22, 22, 22);
         if (hover) {
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 1442840575);
         }

         if (original || selected) {
            outline(g, x, y, w, h, original ? -11165953 : -11930);
         }
      } else {
         int border = original ? -11165953 : (selected ? -11930 : (hover ? -2893086 : -10919058));
         g.fill(x, y, x + w, y + h, border);
         g.fill(x + 1, y + 1, x + w - 1, y + h - 1, -13617345);
      }

      if (original && selected) {
         outline(g, x + 2, y + 2, w - 4, h - 4, -11930);
      }
   }

   private static void outline(GuiGraphics g, int x, int y, int w, int h, int colour) {
      g.fill(x, y, x + w, y + 1, colour);
      g.fill(x, y + h - 1, x + w, y + h, colour);
      g.fill(x, y + 1, x + 1, y + h - 1, colour);
      g.fill(x + w - 1, y + 1, x + w, y + h - 1, colour);
   }

   private static void nine(GuiGraphics g, ResourceLocation tex, int x, int y, int w, int h, int tw, int th, int b) {
      int[] sx = new int[]{0, b, tw - b};
      int[] sy = new int[]{0, b, th - b};
      int[] sw = new int[]{b, tw - 2 * b, b};
      int[] sh = new int[]{b, th - 2 * b, b};
      int[] dx = new int[]{x, x + b, x + w - b};
      int[] dy = new int[]{y, y + b, y + h - b};
      int[] dw = new int[]{b, w - 2 * b, b};
      int[] dh = new int[]{b, h - 2 * b, b};

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 3; col++) {
            if (dw[col] > 0 && dh[row] > 0) {
               g.pose().pushPose();
               g.pose().translate(dx[col], dy[row], 0.0F);
               g.pose().scale((float)dw[col] / sw[col], (float)dh[row] / sh[row], 1.0F);
               g.blit(tex, 0, 0, sx[col], sy[row], sw[col], sh[row], tw, th);
               g.pose().popPose();
            }
         }
      }
   }
}
