package bin.cnpcplus.smelting.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.listeners.IGuiInterface;

public class GuiIconToggleButton extends GuiButtonNop {
   public static final int COLOR_ON = -16711936;
   public static final int COLOR_SOUND = -11184641;
   private final ItemStack icon;
   private final Component tooltipText;
   private final int colorOn;

   public GuiIconToggleButton(IGuiInterface gui, int id, int x, int y, int width, int height, ItemStack icon, boolean on, Component tooltip) {
      this(gui, id, x, y, width, height, icon, on, tooltip, -16711936);
   }

   public GuiIconToggleButton(IGuiInterface gui, int id, int x, int y, int width, int height, ItemStack icon, boolean on, Component tooltip, int colorOn) {
      super(gui, id, x, y, width, height, new String[]{"", ""}, on ? 1 : 0);
      this.icon = icon;
      this.tooltipText = tooltip;
      this.colorOn = colorOn;
   }

   public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      if (!this.gui.hasSubGui()) {
         int x = this.getX();
         int y = this.getY();
         int w = this.getWidth();
         int h = this.getHeight();
         int border = this.getValue() == 1 ? this.colorOn : -65536;
         graphics.fill(x, y, x + w, y + h, -14671840);
         graphics.hLine(x, x + w - 1, y, border);
         graphics.hLine(x, x + w - 1, y + h - 1, border);
         graphics.vLine(x, y, y + h - 1, border);
         graphics.vLine(x + w - 1, y, y + h - 1, border);
         if (!this.icon.isEmpty()) {
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 100.0F);
            graphics.renderItem(this.icon, x + (w - 16) / 2, y + (h - 16) / 2);
            graphics.pose().popPose();
         }

         if (this.tooltipText != null && this.isHovered()) {
            graphics.renderTooltip(Minecraft.getInstance().font, this.tooltipText, mouseX, mouseY);
         }
      }
   }
}
