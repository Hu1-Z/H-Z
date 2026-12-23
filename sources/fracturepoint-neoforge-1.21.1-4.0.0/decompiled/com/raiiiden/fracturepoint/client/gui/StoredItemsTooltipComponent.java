package com.raiiiden.fracturepoint.client.gui;

import com.raiiiden.fracturepoint.gear.GearTooltips;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;

public class StoredItemsTooltipComponent implements ClientTooltipComponent {
   private static final int SLOT = 18;
   private final List<ItemStack> items;
   private final int columns;

   public StoredItemsTooltipComponent(GearTooltips.StoredItemsTooltip data) {
      this.items = data.items();
      this.columns = Math.max(1, data.columns());
   }

   private int rows() {
      return Math.max(1, (this.items.size() + this.columns - 1) / this.columns);
   }

   public int getHeight() {
      return this.rows() * 18 + 4;
   }

   public int getWidth(Font font) {
      return this.columns * 18 + 2;
   }

   public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
      for (int i = 0; i < this.items.size(); i++) {
         int slotX = x + i % this.columns * 18;
         int slotY = y + i / this.columns * 18;
         graphics.fill(slotX, slotY, slotX + 18 - 1, slotY + 18 - 1, Integer.MIN_VALUE);
         ItemStack stack = this.items.get(i);
         if (!stack.isEmpty()) {
            graphics.renderItem(stack, slotX + 1, slotY + 1);
            graphics.renderItemDecorations(font, stack, slotX + 1, slotY + 1);
         }
      }
   }
}
