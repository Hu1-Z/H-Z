package net.mehvahdjukaar.moonlight.api.client.gui.widget;

import java.util.function.Function;
import net.mehvahdjukaar.moonlight.api.client.gui.AnchoredPopup;
import net.mehvahdjukaar.moonlight.api.client.gui.GuiHelper;
import net.mehvahdjukaar.moonlight.api.client.gui.misc.ConfigGuiColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class NumberPickerFieldWidget extends AbstractWidget {
   private final String separator;
   private final ResourceLocation icon;
   private final AnchoredPopup picker;
   private final NumberPickerFieldWidget.Sink onChange;
   private int first;
   private int second;

   public NumberPickerFieldWidget(
      int width,
      int height,
      String separator,
      int first,
      int second,
      ResourceLocation icon,
      Function<NumberPickerFieldWidget, AnchoredPopup> picker,
      NumberPickerFieldWidget.Sink onChange
   ) {
      super(0, 0, width, height, Component.empty());
      this.separator = separator;
      this.first = first;
      this.second = second;
      this.icon = icon;
      this.picker = picker.apply(this);
      this.onChange = onChange;
   }

   public void setValues(int first, int second) {
      this.first = first;
      this.second = second;
      this.onChange.accept(first, second);
   }

   public int firstValue() {
      return this.first;
   }

   public int secondValue() {
      return this.second;
   }

   static String twoDigits(int v) {
      return v < 10 ? "0" + v : String.valueOf(v);
   }

   public void onClick(double mouseX, double mouseY) {
      this.picker.open();
      GuiHelper.playClickSound();
   }

   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      int x = this.getX();
      int y = this.getY();
      int w = this.getWidth();
      int h = this.getHeight();
      boolean open = this.picker.isOpen();
      graphics.blitSprite(EditBox.SPRITES.get(true, open), x, y, w, h);
      int iconBox = h;
      int sepX = x + w - iconBox;
      graphics.fill(sepX, y + 1, sepX + 1, y + h - 1, open ? -1 : -6250336);
      int iconSize = 9;
      graphics.blitSprite(this.icon, sepX + 1 + (iconBox - 1 - iconSize) / 2, y + (h - iconSize) / 2, iconSize, iconSize);
      Font font = Minecraft.getInstance().font;
      String text = twoDigits(this.first) + " " + this.separator + " " + twoDigits(this.second);
      graphics.drawCenteredString(font, text, x + (w - iconBox) / 2, y + (h - 9) / 2 + 1, this.active ? 14737632 : ConfigGuiColors.DISABLED);
   }

   protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
   }

   @FunctionalInterface
   public interface Sink {
      void accept(int var1, int var2);
   }
}
