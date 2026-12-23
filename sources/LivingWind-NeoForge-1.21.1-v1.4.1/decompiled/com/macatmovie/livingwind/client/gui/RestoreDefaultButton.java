package com.macatmovie.livingwind.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class RestoreDefaultButton extends Button {
   private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath("livingwind", "textures/gui/restore_default.png");
   private static final int TEXTURE_SIZE = 16;
   private static final int ICON_RENDER_SIZE = 10;

   public RestoreDefaultButton(int x, int y, int width, int height, OnPress action, String hint) {
      super(x, y, width, height, Component.empty(), action, DEFAULT_NARRATION);
      this.setTooltip(Tooltip.create(Component.literal(hint)));
   }

   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.renderWidget(graphics, mouseX, mouseY, partialTick);
      graphics.blit(ICON, this.getX() + (this.getWidth() - 10) / 2, this.getY() + (this.getHeight() - 10) / 2, 0.0F, 0.0F, 10, 10, 16, 16);
   }
}
