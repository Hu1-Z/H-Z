package com.raiiiden.fracturepoint.client.gui;

import com.raiiiden.fracturepoint.workstation.WorkstationBlock;
import com.raiiiden.fracturepoint.workstation.WorkstationMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class WorkstationScreen extends AbstractContainerScreen<WorkstationMenu> {
   private static final ResourceLocation PRESS_TEXTURE = ResourceLocation.fromNamespaceAndPath("fracturepoint", "textures/gui/industrial_press.png");
   private static final ResourceLocation BENCH_TEXTURE = ResourceLocation.fromNamespaceAndPath("fracturepoint", "textures/gui/ballistics_bench.png");
   private static final int FLAME_U = 176;
   private static final int FLAME_V = 0;
   private static final int FLAME_SIZE = 14;
   private static final int ARROW_U = 176;
   private static final int ARROW_V = 14;
   private static final int ARROW_WIDTH = 24;
   private static final int ARROW_HEIGHT = 17;
   private final ResourceLocation texture;
   private final int arrowX;
   private final int arrowY;

   public WorkstationScreen(WorkstationMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
      this.imageWidth = 176;
      this.imageHeight = 166;
      this.inventoryLabelY = this.imageHeight - 91;
      boolean press = menu.getKind() == WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS;
      this.texture = press ? PRESS_TEXTURE : BENCH_TEXTURE;
      this.arrowX = press ? 84 : 88;
      this.arrowY = 34;
   }

   protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      graphics.blit(this.texture, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
      if (((WorkstationMenu)this.menu).getKind() == WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS && ((WorkstationMenu)this.menu).isBurning()) {
         int height = ((WorkstationMenu)this.menu).getFuelScaled(14);
         graphics.blit(this.texture, this.leftPos + 45, this.topPos + 40 + 14 - height, 176, 14 - height, 14, height);
      }

      int progress = ((WorkstationMenu)this.menu).getProgressScaled(24);
      if (progress > 0) {
         graphics.blit(this.texture, this.leftPos + this.arrowX, this.topPos + this.arrowY, 176, 14, progress, 17);
      }
   }

   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      if (this.isHovering(this.arrowX, this.arrowY, 24, 17, mouseX, mouseY)) {
         int percent = ((WorkstationMenu)this.menu).getProgressScaled(100);
         graphics.renderTooltip(this.font, Component.translatable("gui.fracturepoint.progress", new Object[]{percent}), mouseX, mouseY);
      }

      this.renderTooltip(graphics, mouseX, mouseY);
   }
}
