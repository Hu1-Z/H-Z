package com.railwayteam.railways.content.bogey_menu.components;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public class BogeyMenuButton extends Button {
   public BogeyMenuButton(int x, int y, int width, int height, OnPress onPress) {
      super(x, y, width, height, Component.empty(), onPress, Button.DEFAULT_NARRATION);
   }

   protected void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
   }
}
