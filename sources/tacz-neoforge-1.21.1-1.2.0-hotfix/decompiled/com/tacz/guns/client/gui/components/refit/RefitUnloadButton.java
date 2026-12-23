package com.tacz.guns.client.gui.components.refit;

import com.mojang.blaze3d.systems.RenderSystem;
import com.tacz.guns.client.gui.GunRefitScreen;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.network.chat.Component;

public class RefitUnloadButton extends Button implements IComponentTooltip {
   public RefitUnloadButton(int pX, int pY, OnPress pOnPress) {
      super(pX, pY, 8, 8, Component.empty(), pOnPress, DEFAULT_NARRATION);
   }

   public void renderWidget(@Nonnull GuiGraphics graphics, int pMouseX, int pMouseY, float pPartialTick) {
      RenderSystem.disableDepthTest();
      RenderSystem.enableBlend();
      int x = this.getX();
      int y = this.getY();
      if (this.isHoveredOrFocused()) {
         graphics.blit(GunRefitScreen.UNLOAD_TEXTURE, x, y, this.width, this.height, 0.0F, 0.0F, 80, 80, 160, 80);
      } else {
         graphics.blit(GunRefitScreen.UNLOAD_TEXTURE, x, y, this.width, this.height, 80.0F, 0.0F, 80, 80, 160, 80);
      }

      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   @Override
   public void renderTooltip(Consumer<List<Component>> consumer) {
      if (this.isHoveredOrFocused()) {
         consumer.accept(Collections.singletonList(Component.translatable("tooltip.tacz.refit.unload")));
      }
   }
}
