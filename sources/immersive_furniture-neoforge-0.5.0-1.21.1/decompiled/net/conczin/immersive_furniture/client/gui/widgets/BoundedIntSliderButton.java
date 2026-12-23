package net.conczin.immersive_furniture.client.gui.widgets;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

public class BoundedIntSliderButton extends AbstractSliderButton {
   int integerValue;
   int minValue;
   int maxValue;
   String template;
   Consumer<Integer> callback;

   public BoundedIntSliderButton(int x, int y, int width, int height, String template, int value, int minValue, int maxValue) {
      super(x, y, width, height, Component.literal(""), (float)(value - minValue) / (maxValue - minValue));
      this.integerValue = value;
      this.minValue = minValue;
      this.maxValue = maxValue;
      this.template = template;
      this.updateMessage();
   }

   protected void updateMessage() {
      this.setMessage(Component.translatable(this.template, new Object[]{this.integerValue}));
   }

   protected void applyValue() {
      this.integerValue = Math.toIntExact(Math.round(this.value * (this.maxValue - this.minValue)) + this.minValue);
      if (this.callback != null) {
         this.callback.accept(this.integerValue);
      }
   }

   public int getIntegerValue() {
      return this.integerValue;
   }

   public void setCallback(Consumer<Integer> callback) {
      this.callback = callback;
   }
}
