package com.github.rinorsi.cadeditor.client.theme;

import com.github.franckyi.guapi.api.node.Button;
import com.github.franckyi.guapi.base.theme.vanilla.delegate.VanillaButtonSkinDelegate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public class MonochromeButtonSkinDelegate<N extends Button> extends VanillaButtonSkinDelegate<N> {
   private static final int NORMAL_BG = -14013906;
   private static final int HOVER_BG = -12961216;
   private static final int DISABLED_BG = -14935009;
   private static final int BORDER_COLOR = -11184806;
   private static final int FOCUS_BORDER_COLOR = -8750464;
   private static final int NORMAL_TEXT = -1118482;
   private static final int DISABLED_TEXT = -8947844;

   public MonochromeButtonSkinDelegate(N node) {
      super(node);
   }

   protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
      int x = this.getX();
      int y = this.getY();
      int width = this.getWidth();
      int height = this.getHeight();
      int backgroundColor = this.resolveBackgroundColor();
      guiGraphics.fill(x, y, x + width, y + height, backgroundColor);
      this.drawBorders(guiGraphics, x, y, width, height);
      this.drawLabel(guiGraphics, x, y, width, height);
   }

   private int resolveBackgroundColor() {
      if (!this.active) {
         return -14935009;
      } else {
         return this.isHoveredOrFocused() ? -12961216 : -14013906;
      }
   }

   private void drawBorders(GuiGraphics guiGraphics, int x, int y, int width, int height) {
      int topColor = this.isFocused() ? -8750464 : -11184806;
      int bottomColor = this.isFocused() ? -8750464 : -11184806;
      guiGraphics.fill(x, y, x + width, y + 1, topColor);
      guiGraphics.fill(x, y + height - 1, x + width, y + height, bottomColor);
      guiGraphics.fill(x, y, x + 1, y + height, topColor);
      guiGraphics.fill(x + width - 1, y, x + width, y + height, bottomColor);
   }

   private void drawLabel(GuiGraphics guiGraphics, int x, int y, int width, int height) {
      Font font = Minecraft.getInstance().font;
      int textColor = this.active ? -1118482 : -8947844;
      int textY = y + (height - 8) / 2;
      guiGraphics.drawCenteredString(font, this.getMessage(), x + width / 2, textY, textColor);
   }
}
