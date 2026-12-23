package net.geforcemods.securitycraft.screen.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class ColorChooserButton extends Button {
   private final ColorChooser colorChooser;

   public ColorChooserButton(int x, int y, int width, int height, ColorChooser colorChooser) {
      super(x, y, width, height, Component.empty(), b -> {}, s -> Component.empty());
      this.colorChooser = colorChooser;
   }

   public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      int color = this.colorChooser.getARGBColor();
      super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
      guiGraphics.fillGradient(this.getX() + 2, this.getY() + 2, this.getX() + this.width - 2, this.getY() + this.height - 2, color, color);
   }

   public void onPress() {
      if (this.colorChooser.disabled) {
         Minecraft.getInstance().pushGuiLayer(this.colorChooser);
      } else {
         Minecraft.getInstance().popGuiLayer();
      }

      this.colorChooser.disabled = !this.colorChooser.disabled;
   }
}
