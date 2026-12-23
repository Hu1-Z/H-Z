package com.tryken.trydeas_meleez.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.network.chat.Component;

public class CustomColorButton extends Button {
   private final int baseColor;
   private final int hoverColor;
   private final int outerBorderColor;

   public CustomColorButton(int pX, int pY, int pWidth, int pHeight, Component pMessage, OnPress pOnPress, int baseColor, int hoverColor, int outerBorderColor) {
      super(pX, pY, pWidth, pHeight, pMessage, pOnPress, DEFAULT_NARRATION);
      this.baseColor = baseColor;
      this.hoverColor = hoverColor;
      this.outerBorderColor = outerBorderColor;
   }

   public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      guiGraphics.fill(this.getX() - 1, this.getY() - 1, this.getX() + this.width + 1, this.getY() + this.height + 1, this.outerBorderColor);
      int currentColor = this.isHoveredOrFocused() ? this.hoverColor : this.baseColor;
      guiGraphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, currentColor);
      guiGraphics.drawCenteredString(
         Minecraft.getInstance().font, this.getMessage(), this.getX() + this.width / 2, this.getY() + (this.height - 8) / 2, 16777215
      );
   }
}
