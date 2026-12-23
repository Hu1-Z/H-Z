package net.geforcemods.securitycraft.screen.components;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.gui.widget.ExtendedSlider;

public class CallbackSlider extends ExtendedSlider {
   private final Consumer<CallbackSlider> onApplyValue;

   public CallbackSlider(
      int x,
      int y,
      int width,
      int height,
      Component prefix,
      Component suffix,
      double minValue,
      double maxValue,
      double currentValue,
      boolean drawString,
      Consumer<CallbackSlider> onApplyValue
   ) {
      this(x, y, width, height, prefix, suffix, minValue, maxValue, currentValue, 1.0, 0, drawString, onApplyValue);
   }

   public CallbackSlider(
      int x,
      int y,
      int width,
      int height,
      Component prefix,
      Component suffix,
      double minValue,
      double maxValue,
      double currentValue,
      double stepSize,
      int precision,
      boolean drawString,
      Consumer<CallbackSlider> onApplyValue
   ) {
      super(x, y, width, height, prefix, suffix, minValue, maxValue, currentValue, stepSize, precision, drawString);
      this.onApplyValue = onApplyValue;
   }

   protected void applyValue() {
      super.applyValue();
      if (this.onApplyValue != null) {
         this.onApplyValue.accept(this);
      }
   }

   public double getMinValue() {
      return this.minValue;
   }

   public void setMinValue(double minValue) {
      this.minValue = minValue;
   }

   public double getMaxValue() {
      return this.maxValue;
   }

   public void setMaxValue(double maxValue) {
      this.maxValue = maxValue;
   }
}
