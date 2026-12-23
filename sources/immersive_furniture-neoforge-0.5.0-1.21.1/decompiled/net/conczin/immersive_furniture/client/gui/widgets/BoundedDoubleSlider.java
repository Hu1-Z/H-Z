package net.conczin.immersive_furniture.client.gui.widgets;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

public class BoundedDoubleSlider extends AbstractSliderButton {
   double minValue;
   double maxValue;
   String template;
   Consumer<Double> callback;

   public BoundedDoubleSlider(int x, int y, int width, int height, String template, double value, double minValue, double maxValue) {
      super(x, y, width, height, Component.literal(""), (value - minValue) / (maxValue - minValue));
      this.minValue = minValue;
      this.maxValue = maxValue;
      this.template = template;
      this.updateMessage();
   }

   protected void updateMessage() {
      String val = String.format("%.2f", this.getValue());
      this.setMessage(Component.translatable(this.template + ".short", new Object[]{val}));
      this.setTooltip(Tooltip.create(Component.translatable(this.template, new Object[]{val})));
   }

   protected void applyValue() {
      if (this.callback != null) {
         this.callback.accept(this.getValue());
      }
   }

   public double getValue() {
      return this.value * (this.maxValue - this.minValue) + this.minValue;
   }

   public void setCallback(Consumer<Double> callback) {
      this.callback = callback;
   }
}
