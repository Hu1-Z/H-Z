package dev.swingingsigns.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

public abstract class SwingingSignsOptionsScreen extends OptionsSubScreen {
   protected SwingingSignsOptionsScreen(Screen lastScreen, Options options, Component title) {
      super(lastScreen, options, title);
   }

   protected static Button button(Component label, int width, OnPress onPress) {
      return Button.builder(label, onPress).width(width).build();
   }

   protected <T extends AbstractWidget> T tooltip(T widget, Component text) {
      widget.setTooltip(Tooltip.create(text));
      return widget;
   }

   protected void addHeader(Component text) {
      this.list.addSmall(new SwingingSignsOptionsScreen.Header(text), null);
   }

   protected void addRow(AbstractWidget left, AbstractWidget right) {
      this.list.addSmall(left, right);
   }

   private static final class Header extends AbstractWidget {
      Header(Component text) {
         super(0, 0, 310, 20, text);
         this.active = false;
      }

      protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
         Font font = Minecraft.getInstance().font;
         graphics.drawCenteredString(font, this.getMessage(), this.getX() + this.getWidth() / 2, this.getY() + (this.getHeight() - 9) / 2 + 1, -1);
      }

      protected void updateWidgetNarration(NarrationElementOutput output) {
         output.add(NarratedElementType.TITLE, this.getMessage());
      }
   }
}
