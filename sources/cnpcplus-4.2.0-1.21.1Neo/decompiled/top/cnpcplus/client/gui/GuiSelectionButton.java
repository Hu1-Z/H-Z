package top.cnpcplus.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.listeners.IGuiInterface;
import top.cnpcplus.mixin.GuiButtonOptionsAccess;

public final class GuiSelectionButton extends GuiButtonNop {
   private final GuiButtonNop original;
   private final int value;

   private GuiSelectionButton(IGuiInterface gui, GuiButtonNop original, int value, int x, int width, String label) {
      super(gui, 4000 + original.id * 4 + value, x, original.getY(), width, original.getHeight(), label, pressed -> {
         if (original.active && original.getValue() != value) {
            original.setDisplay(value);
            gui.buttonEvent(original);
         }
      });
      this.original = original;
      this.value = value;
      this.active = original.active;
   }

   public static void add(GuiBasic gui, GuiButtonNop original, int width) {
      String[] options = ((GuiButtonOptionsAccess)original).cnpcplus$options();
      original.visible = false;
      original.shown = false;

      for (int i = 0; i < options.length; i++) {
         int left = width * i / options.length;
         int right = width * (i + 1) / options.length;
         gui.addButton(new GuiSelectionButton(gui, original, i, original.getX() + left, right - left, options[i]));
      }
   }

   public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
      this.active = this.original.active;
      if (this.original.getValue() != this.value) {
         super.renderWidget(g, mouseX, mouseY, partial);
      } else {
         int x = this.getX();
         int y = this.getY();
         int w = this.getWidth();
         int h = this.getHeight();
         g.fill(x, y, x + w, y + h, this.active && this.isHoveredOrFocused() ? -6908266 : -7631989);
         g.hLine(x, x + w - 2, y, -13158601);
         g.vLine(x, y, y + h - 2, -13158601);
         g.hLine(x + 1, x + w - 2, y + 1, -10066330);
         g.vLine(x + 1, y + 1, y + h - 2, -10066330);
         g.hLine(x, x + w - 1, y + h - 1, -1);
         g.vLine(x + w - 1, y, y + h - 1, -1);
         Font font = Minecraft.getInstance().font;
         String label = font.plainSubstrByWidth(this.getMessage().getString(), w - 4);
         g.drawCenteredString(font, label, x + w / 2, y + (h - 8) / 2 + 1, this.active ? -1 : -5197648);
      }
   }
}
