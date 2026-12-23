package com.concorddeco.client;

import com.concorddeco.menu.CrateMenu;
import com.concorddeco.platform.Ids;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class CrateScreen extends AbstractContainerScreen<CrateMenu> {
   private static final ResourceLocation BACKGROUND = Ids.parse("textures/gui/container/generic_54.png");
   private static final int BUTTON_WIDTH = 12;
   private static final int LABEL_WIDTH = 28;
   private static final int RIGHT_MARGIN = 6;
   private Button previous;
   private Button next;

   public CrateScreen(CrateMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
      this.imageHeight = 222;
      this.inventoryLabelY = this.imageHeight - 94;
   }

   protected void init() {
      super.init();
      int next = this.leftPos + this.imageWidth - 6 - 12;
      int previous = next - 28 - 12;
      this.previous = (Button)this.addRenderableWidget(
         Button.builder(Component.literal("<"), button -> this.turn(0)).bounds(previous, this.topPos + 4, 12, 11).build()
      );
      this.next = (Button)this.addRenderableWidget(Button.builder(Component.literal(">"), button -> this.turn(1)).bounds(next, this.topPos + 4, 12, 11).build());
   }

   private void turn(int button) {
      if (this.minecraft != null && this.minecraft.gameMode != null && ((CrateMenu)this.menu).clickMenuButton(this.minecraft.player, button)) {
         this.minecraft.gameMode.handleInventoryButtonClick(((CrateMenu)this.menu).containerId, button);
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.previous.active = ((CrateMenu)this.menu).page() > 0;
      this.next.active = ((CrateMenu)this.menu).page() < ((CrateMenu)this.menu).pages() - 1;
      super.render(graphics, mouseX, mouseY, partialTick);
      this.renderTooltip(graphics, mouseX, mouseY);
   }

   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
      int titleWidth = this.imageWidth - 6 - 24 - 28 - 4 - this.titleLabelX;
      String title = this.title.getString();
      if (this.font.width(title) > titleWidth) {
         title = this.font.plainSubstrByWidth(title, titleWidth - this.font.width("...")) + "...";
      }

      graphics.drawString(this.font, title, this.titleLabelX, this.titleLabelY, 4210752, false);
      graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
      String page = ((CrateMenu)this.menu).page() + 1 + "/" + ((CrateMenu)this.menu).pages();
      int middle = this.imageWidth - 6 - 12 - 14;
      graphics.drawString(this.font, page, middle - this.font.width(page) / 2, this.titleLabelY, 4210752, false);
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      int rows = 6;
      graphics.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, rows * 18 + 17);
      graphics.blit(BACKGROUND, this.leftPos, this.topPos + rows * 18 + 17, 0, 126, this.imageWidth, 96);
   }
}
