package dev.fieldmed.client;

import dev.fieldmed.StoveMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

final class StoveScreen extends AbstractContainerScreen<StoveMenu> {
   private static final ResourceLocation PANEL = ResourceLocation.withDefaultNamespace("textures/gui/container/furnace.png");
   private static final ResourceLocation FLAME = ResourceLocation.withDefaultNamespace("container/furnace/lit_progress");

   StoveScreen(StoveMenu var1, Inventory var2, Component var3) {
      super(var1, var2, var3);
   }

   protected void init() {
      super.init();
      this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
   }

   protected void renderBg(GuiGraphics var1, float var2, int var3, int var4) {
      var1.blit(PANEL, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
      var1.fill(this.leftPos + 40, this.topPos + 14, this.leftPos + 146, this.topPos + 71, -3750202);
      var1.blit(PANEL, this.leftPos + 79, this.topPos + 47, 55, 52, 18, 18);
      var1.blit(PANEL, this.leftPos + 81, this.topPos + 28, 56, 36, 14, 14);
      int var5 = ((StoveMenu)this.menu).flameHeight();
      if (var5 > 0) {
         var1.blitSprite(FLAME, 14, 14, 0, 14 - var5, this.leftPos + 81, this.topPos + 42 - var5, 14, var5);
      }
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      this.renderTooltip(var1, var2, var3);
   }
}
