package bin.cnpcplus.transform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import noppes.npcs.shared.client.gui.components.GuiLabel;

public class GuiOutlinedLabel extends GuiLabel {
   private static final int PAD_X = 3;
   private static final int PAD_TOP = 2;
   private static final int PAD_BOTTOM = 2;
   private static final int BACKDROP = -1073741824;
   private static final int OUTLINE = -16777216;
   private final String cnpcplus$text;
   private final int cnpcplus$color;

   public GuiOutlinedLabel(int id, String translationKey, int x, int y, int color) {
      super(id, translationKey, x, y, color);
      this.cnpcplus$text = I18n.get(translationKey, new Object[0]);
      this.cnpcplus$color = color;
   }

   public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      if (this.enabled) {
         if (this.cnpcplus$text != null && !this.cnpcplus$text.isEmpty()) {
            Font font = Minecraft.getInstance().font;
            int x = this.getX();
            int y = this.getY();
            int w = font.width(this.cnpcplus$text);
            int h = 9;
            graphics.fill(x - 3, y - 2, x + w + 3, y + h + 2 - 1, -1073741824);
            graphics.drawString(font, this.cnpcplus$text, x - 1, y, -16777216, false);
            graphics.drawString(font, this.cnpcplus$text, x + 1, y, -16777216, false);
            graphics.drawString(font, this.cnpcplus$text, x, y - 1, -16777216, false);
            graphics.drawString(font, this.cnpcplus$text, x, y + 1, -16777216, false);
            graphics.drawString(font, this.cnpcplus$text, x, y, this.cnpcplus$color, false);
         }
      }
   }
}
