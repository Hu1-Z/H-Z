package net.luckystudio.cozyhome.block.custom.drawers;

import com.mojang.blaze3d.systems.RenderSystem;
import net.luckystudio.cozyhome.CozyHome;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class DrawerScreen extends AbstractContainerScreen<DrawerScreenHandler> {
   private static final ResourceLocation TEXTURE = CozyHome.id("textures/gui/container/drawer.png");

   public DrawerScreen(DrawerScreenHandler handler, Inventory inventory, Component title) {
      super(handler, inventory, title);
   }

   protected void renderBg(GuiGraphics context, float delta, int mouseX, int mouseY) {
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShaderTexture(0, TEXTURE);
      int x = (this.width - this.imageWidth) / 2;
      int y = (this.height - this.imageHeight) / 2;
      context.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);
   }

   public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
      this.renderBackground(context, mouseX, mouseY, delta);
      super.render(context, mouseX, mouseY, delta);
      this.renderTooltip(context, mouseX, mouseY);
   }

   protected void init() {
      super.init();
      this.titleLabelX = 8;
      this.titleLabelY = 42;
   }
}
