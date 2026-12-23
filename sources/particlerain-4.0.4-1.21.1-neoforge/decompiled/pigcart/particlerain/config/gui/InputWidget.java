package pigcart.particlerain.config.gui;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public class InputWidget extends EditBox {
   Function<Object, Component> valueFormatter;
   String formattedValue;
   int formattedColor;
   Pattern filteredChars;
   public static final Pattern NON_INTEGER = Pattern.compile("[^0-9-]");
   public static final Pattern NON_FLOAT = Pattern.compile("[^0-9.-]");
   public static final Pattern NON_PATH = Pattern.compile("[^a-z0-9#:/._-]");
   public static final Pattern NON_HEX = Pattern.compile("[^a-fA-F0-9#]");

   public InputWidget(int width, int x, String initialValue, Consumer<String> onValueChange, Function<Object, Component> valueFormatter) {
      super(Minecraft.getInstance().font, 0, 0, width, 20, Component.empty());
      ((AbstractWidgetAccess)this).pigcart$setOffset(x);
      this.valueFormatter = valueFormatter;
      this.setMaxLength(128);
      this.setValue(initialValue);
      this.setResponder(value -> {
         try {
            onValueChange.accept(value);
            this.setTextColor(14737632);
            this.formatValue();
         } catch (NumberFormatException ignored) {
            this.setTextColor(-43691);
         }
      });
   }

   public void setValue(String text) {
      super.setValue(text);
      this.formatValue();
   }

   public void setFocused(boolean focused) {
      super.setFocused(focused);
      this.formatValue();
   }

   public void formatValue() {
      if (this.isFocused()) {
         this.formattedColor = -11184811;
         this.setTextColor(14737632);
      } else {
         this.formattedColor = 14737632;
         this.setTextColor(0);
      }

      this.formattedValue = this.valueFormatter.apply(this.getValue()).getString();
   }

   public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
      if (!this.formattedValue.isEmpty()) {
         Font font = Minecraft.getInstance().font;
         int x = this.getX() + 4;
         int y = this.getY() + (this.height - 8) / 2;
         guiGraphics.drawString(font, this.formattedValue, x, y, this.formattedColor);
         if (this.isFocused()) {
            guiGraphics.drawString(font, this.getValue(), x, y, 14737632);
         }
      }
   }

   public void setFilter(Pattern pattern) {
      this.filteredChars = pattern;
      if (this.filteredChars != null) {
         this.setFilter(string -> !this.filteredChars.matcher(string).find());
      } else {
         this.setFilter(Objects::nonNull);
      }
   }
}
