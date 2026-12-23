package net.mehvahdjukaar.supplementaries.client.screens;

import net.mehvahdjukaar.supplementaries.common.inventories.VariableSizeContainerMenu;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class VariableSizeContainerScreen extends AbstractContainerScreen<VariableSizeContainerMenu> {
   private final ResourceLocation backgroundTexture;

   public VariableSizeContainerScreen(VariableSizeContainerMenu container, Inventory inventory, Component text, ResourceLocation backgroundTexture) {
      super(container, inventory, text);
      this.imageWidth = 176;
      this.imageHeight = 166;
      this.backgroundTexture = backgroundTexture;
   }

   @Deprecated(forRemoval = true)
   public VariableSizeContainerScreen(VariableSizeContainerMenu container, Inventory inventory, Component text) {
      this(container, inventory, text, ModTextures.SACK_GUI_TEXTURE);
   }

   protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
      int x = this.leftPos;
      int y = this.topPos;
      graphics.blit(this.backgroundTexture, x, y, 0, 0, this.imageWidth, this.imageHeight);
      this.renderSlots(graphics);
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      this.renderTooltip(guiGraphics, mouseX, mouseY);
   }

   private void renderSlots(GuiGraphics graphics) {
      int k = -1 + this.leftPos;
      int l = -1 + this.topPos;
      int size = ((VariableSizeContainerMenu)this.menu).unlockedSlots;
      int[] dims = VariableSizeContainerMenu.getRatio(size);
      if (dims[0] > 9) {
         dims[0] = 9;
         dims[1] = (int)Math.ceil(size / 9.0F);
      }

      int yp = 44 - 9 * dims[1];

      for (int h = 0; h < dims[1]; h++) {
         int dimx = Math.min(dims[0], size);
         int xp = 89 - dimx * 18 / 2;

         for (int j = 0; j < dimx; j++) {
            graphics.blitSprite(ModTextures.SLOT_SPRITE, k + xp + j * 18, l + yp + 18 * h, 18, 18);
         }

         size -= dims[0];
      }
   }

   public boolean keyPressed(int key, int b, int c) {
      if (key == 256) {
         this.minecraft.player.closeContainer();
         return true;
      } else {
         return super.keyPressed(key, b, c);
      }
   }

   public void removed() {
      super.removed();
   }

   public void init() {
      super.init();
      this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
   }
}
