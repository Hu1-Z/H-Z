package top.cnpcplus.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.listeners.IGuiInterface;

final class GuiQuestItemSlotButton extends GuiButtonNop {
   private ItemStack icon;
   private final Component tooltip;
   private boolean selected;

   GuiQuestItemSlotButton(IGuiInterface gui, int id, int x, int y, ItemStack icon, Component tooltip) {
      super(gui, id, x, y, 20, 20, " ");
      this.icon = icon;
      this.tooltip = tooltip;
   }

   void setItem(ItemStack item) {
      this.icon = item;
   }

   void setSelected(boolean value) {
      this.selected = value;
   }

   public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (this.visible) {
         int x = this.getX();
         int y = this.getY();
         graphics.fill(x, y, x + 20, y + 20, -13158601);
         graphics.fill(x + 1, y + 1, x + 20, y + 20, -1);
         graphics.fill(x + 1, y + 1, x + 19, y + 19, this.isHoveredOrFocused() ? -6250336 : -7631989);
         if (!this.icon.isEmpty()) {
            graphics.renderItem(this.icon, x + 2, y + 2);
         }

         if (this.selected || this.isFocused()) {
            graphics.renderOutline(x - 1, y - 1, 22, 22, -724772);
         }

         if (this.isHovered()) {
            if (this.icon.isEmpty() && this.tooltip != null) {
               graphics.renderTooltip(Minecraft.getInstance().font, this.tooltip, mouseX, mouseY);
            } else {
               graphics.renderTooltip(Minecraft.getInstance().font, this.icon, mouseX, mouseY);
            }

            graphics.renderOutline(x, y, 20, 20, -724772);
         }
      }
   }
}
