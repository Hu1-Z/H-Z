package com.raiiiden.fracturepoint.client.gui;

import com.raiiiden.fracturepoint.gear.GearMenu;
import com.raiiiden.fracturepoint.network.FPNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GearScreen extends AbstractContainerScreen<GearMenu> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/container/generic_54.png");
   private float smoothScroll;

   public GearScreen(GearMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
      this.imageWidth = 176;
      this.imageHeight = 114 + menu.visibleRows() * 18;
      this.inventoryLabelY = this.imageHeight - 94;
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      this.renderTooltip(graphics, mouseX, mouseY);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double delta) {
      int top = this.topPos + 18;
      if (!(mouseY < top) && !(mouseY > top + ((GearMenu)this.menu).visibleRows() * 18) && ((GearMenu)this.menu).maxScrollRow() != 0) {
         ((GearMenu)this.menu).setScrollRow(((GearMenu)this.menu).scrollRow() - (int)Math.signum(delta));
         FPNetwork.sendToServer(new FPNetwork.ScrollStorage(((GearMenu)this.menu).scrollRow()));
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, scrollX, delta);
      }
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      int rows = ((GearMenu)this.menu).visibleRows();
      graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, rows * 18 + 18);
      graphics.blit(TEXTURE, this.leftPos, this.topPos + rows * 18 + 18, 0, 126, this.imageWidth, 97);

      for (int row = 0; row < rows; row++) {
         for (int column = 0; column < 9; column++) {
            int storageSlot = (((GearMenu)this.menu).scrollRow() + row) * 9 + column;
            if (!((GearMenu)this.menu).isUnlocked(storageSlot)) {
               int x = this.leftPos + 8 + column * 18;
               int y = this.topPos + 18 + row * 18;
               graphics.fill(x - 1, y - 1, x + 17, y + 17, -1072689136);
            }
         }
      }

      int max = ((GearMenu)this.menu).maxScrollRow();
      if (max > 0) {
         int barX = this.leftPos + this.imageWidth - 7;
         int barY = this.topPos + 18;
         int barHeight = rows * 18;
         this.smoothScroll = this.smoothScroll + (((GearMenu)this.menu).scrollRow() - this.smoothScroll) * 0.35F;
         float progress = Math.max(0.0F, Math.min(1.0F, ((GearMenu)this.menu).scrollRow() == max ? 1.0F : this.smoothScroll / max));
         int knobY = barY + (int)((barHeight - 15) * progress);
         graphics.fill(barX, barY, barX + 7, barY + barHeight, -14671840);
         graphics.fill(barX, knobY, barX + 7, knobY + 15, -5592406);
      }
   }
}
