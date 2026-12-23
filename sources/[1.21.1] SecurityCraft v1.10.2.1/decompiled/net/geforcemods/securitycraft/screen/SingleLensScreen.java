package net.geforcemods.securitycraft.screen;

import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.inventory.SingleLensMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class SingleLensScreen extends AbstractContainerScreen<SingleLensMenu> {
   private static final ResourceLocation TEXTURE = SecurityCraft.resLoc("textures/gui/container/single_lens.png");
   private static final ResourceLocation LENS_SLOT = SecurityCraft.resLoc("slot/lens");

   public SingleLensScreen(SingleLensMenu menu, Inventory inv, Component title) {
      super(menu, inv, title);
   }

   protected void init() {
      super.init();
      this.titleLabelX = this.imageWidth / 2 - this.font.width(this.title) / 2;
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      super.render(guiGraphics, mouseX, mouseY, partialTicks);
      this.renderTooltip(guiGraphics, mouseX, mouseY);
   }

   protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
      guiGraphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
      if (((SingleLensMenu.SingleLensContainer)((SingleLensMenu)this.menu).be).getLensContainer().getItem(0).isEmpty()) {
         guiGraphics.blitSprite(LENS_SLOT, this.leftPos + 80, this.topPos + 20, 16, 16);
      }
   }
}
