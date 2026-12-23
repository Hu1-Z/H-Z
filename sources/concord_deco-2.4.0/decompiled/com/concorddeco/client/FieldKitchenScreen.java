package com.concorddeco.client;

import com.concorddeco.menu.FieldKitchenMenu;
import com.concorddeco.platform.Ids;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class FieldKitchenScreen extends AbstractContainerScreen<FieldKitchenMenu> {
   private static final ResourceLocation BACKGROUND = Ids.parse("textures/gui/container/smoker.png");
   private static final int PANEL = -3750202;
   private static final int SLOT = -7631989;
   private static final int SHADOW = -13158601;
   private static final int LIGHT = -1;
   private static final int BAR = -2065628;
   private static final int BAR_WIDTH = 90;
   private static final int BAR_Y = 56;

   public FieldKitchenScreen(FieldKitchenMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      this.renderTooltip(graphics, mouseX, mouseY);
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      int x = this.leftPos;
      int y = this.topPos;
      graphics.blit(BACKGROUND, x, y, 0, 0, this.imageWidth, this.imageHeight);
      graphics.fill(x + 7, y + 14, x + 169, y + 73, -3750202);

      for (int slot = 0; slot < 10; slot++) {
         frame(graphics, x + 62 + slot % 5 * 18 - 1, y + 17 + slot / 5 * 18 - 1);
      }

      frame(graphics, x + 26 - 1, y + 53 - 1);
      int flameX = x + 26 + 1;
      int flameY = y + 53 - 18;
      if (((FieldKitchenMenu)this.menu).isLit()) {
         int height = Math.round(((FieldKitchenMenu)this.menu).fire() * 13.0F);
         graphics.blit(BACKGROUND, flameX, flameY + 12 - height, 176, 12 - height, 14, height + 1);
      }

      int barX = x + 62 - 1;
      graphics.fill(barX, y + 56, barX + 90, y + 56 + 4, -13158601);
      graphics.fill(barX, y + 56, barX + Math.round(90.0F * ((FieldKitchenMenu)this.menu).smoking()), y + 56 + 4, -2065628);
   }

   private static void frame(GuiGraphics graphics, int x, int y) {
      graphics.fill(x, y, x + 18, y + 18, -7631989);
      graphics.fill(x, y, x + 17, y + 1, -13158601);
      graphics.fill(x, y, x + 1, y + 17, -13158601);
      graphics.fill(x + 1, y + 17, x + 18, y + 18, -1);
      graphics.fill(x + 17, y + 1, x + 18, y + 18, -1);
   }
}
