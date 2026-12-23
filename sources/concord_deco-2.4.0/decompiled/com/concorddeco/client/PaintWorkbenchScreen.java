package com.concorddeco.client;

import com.concorddeco.block.PaintableBlock;
import com.concorddeco.menu.PaintWorkbenchMenu;
import com.concorddeco.platform.Ids;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class PaintWorkbenchScreen extends AbstractContainerScreen<PaintWorkbenchMenu> {
   private static final ResourceLocation BACKGROUND = Ids.parse("textures/gui/container/crafting_table.png");
   private static final int PANEL = -3750202;
   private static final int SLOT = -7631989;
   private static final int SHADOW = -13158601;
   private static final int LIGHT = -1;
   private static final int SELECTED = -11702;
   private static final int BUTTON_X = 42;
   private static final int BUTTON_WIDTH = 44;
   private static final int BUTTON_HEIGHT = 18;
   private final Button[] parts = new Button[PaintableBlock.Part.values().length];

   public PaintWorkbenchScreen(PaintWorkbenchMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
   }

   protected void init() {
      super.init();

      for (PaintableBlock.Part part : PaintableBlock.Part.values()) {
         int y = part == PaintableBlock.Part.LIGHT ? 26 : 48;
         this.parts[part.ordinal()] = (Button)this.addRenderableWidget(
            Button.builder(Component.translatable("screen.concord_deco.paint_workbench.part." + part.key()), button -> this.choose(part))
               .bounds(this.leftPos + 42, this.topPos + y - 1, 44, 18)
               .tooltip(Tooltip.create(Component.translatable("screen.concord_deco.paint_workbench.part." + part.key() + ".hint")))
               .build()
         );
      }
   }

   private void choose(PaintableBlock.Part part) {
      if (this.minecraft != null && this.minecraft.gameMode != null && ((PaintWorkbenchMenu)this.menu).clickMenuButton(this.minecraft.player, part.ordinal())) {
         this.minecraft.gameMode.handleInventoryButtonClick(((PaintWorkbenchMenu)this.menu).containerId, part.ordinal());
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      for (Button button : this.parts) {
         button.active = ((PaintWorkbenchMenu)this.menu).isPainting();
      }

      super.render(graphics, mouseX, mouseY, partialTick);
      this.renderTooltip(graphics, mouseX, mouseY);
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      int x = this.leftPos;
      int y = this.topPos;
      graphics.blit(BACKGROUND, x, y, 0, 0, this.imageWidth, this.imageHeight);
      graphics.fill(x + 7, y + 15, x + 89, y + 72, -3750202);
      slot(graphics, x + 20 - 1, y + 26 - 1);
      slot(graphics, x + 20 - 1, y + 48 - 1);
      if (((PaintWorkbenchMenu)this.menu).isPainting()) {
         Button chosen = this.parts[((PaintWorkbenchMenu)this.menu).part().ordinal()];
         graphics.renderOutline(chosen.getX() - 1, chosen.getY() - 1, chosen.getWidth() + 2, chosen.getHeight() + 2, -11702);
      }
   }

   private static void slot(GuiGraphics graphics, int x, int y) {
      graphics.fill(x, y, x + 18, y + 18, -7631989);
      graphics.fill(x, y, x + 17, y + 1, -13158601);
      graphics.fill(x, y, x + 1, y + 17, -13158601);
      graphics.fill(x + 1, y + 17, x + 18, y + 18, -1);
      graphics.fill(x + 17, y + 1, x + 18, y + 18, -1);
   }

   protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
      if (((PaintWorkbenchMenu)this.menu).getCarried().isEmpty() && this.hoveredSlot != null && !this.hoveredSlot.hasItem() && this.hoveredSlot.index <= 1) {
         String key = this.hoveredSlot.index == 0 ? "input" : "dye";
         graphics.renderComponentTooltip(
            this.font,
            List.of(
               Component.translatable("screen.concord_deco.paint_workbench." + key),
               Component.translatable("screen.concord_deco.paint_workbench." + key + ".hint").withStyle(ChatFormatting.GRAY)
            ),
            mouseX,
            mouseY
         );
      } else {
         super.renderTooltip(graphics, mouseX, mouseY);
      }
   }
}
