package fr.madu59.fwa.config.configscreen.entries.builders;

import fr.madu59.fwa.config.Option;
import fr.madu59.fwa.config.configscreen.MyConfigListWidget;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

public class SliderBuilder<N extends Number> extends AbstractEntryBuilder {
   private AbstractSliderButton button;
   private Option<N> option;
   private String indent = "";
   private N min;
   private N max;
   private N step;

   public SliderBuilder(MyConfigListWidget list, Option<N> option) {
      this.parent = list;
      this.option = option;
      this.name = option.getName();
      N sample = option.getDefaultValue();
      if (sample instanceof Integer) {
         this.min = (N)0;
         this.max = (N)100;
         this.step = (N)1;
      } else if (sample instanceof Float) {
         this.min = (N)0.0F;
         this.max = (N)1.0F;
         this.step = (N)0.1F;
      } else {
         this.min = (N)0.0;
         this.max = (N)1.0;
         this.step = (N)0.1;
      }
   }

   public SliderBuilder<N> isEnabled(BooleanSupplier supplier) {
      this.isEnabledSupplier = supplier;
      return this;
   }

   public SliderBuilder<N> indent(String indent) {
      this.indent = indent;
      return this;
   }

   public SliderBuilder<N> indent() {
      this.indent = this.getDefaultIndent();
      return this;
   }

   public SliderBuilder<N> range(N min, N max) {
      this.min = min;
      this.max = max;
      return this;
   }

   public SliderBuilder<N> step(N step) {
      this.step = step;
      return this;
   }

   public void build() {
      double dMin = this.min.doubleValue();
      double dMax = this.max.doubleValue();
      double dCurrent = this.option.getValue().doubleValue();
      double initialPosition = dMax <= dMin ? 0.0 : (dCurrent - dMin) / (dMax - dMin);
      this.button = new AbstractSliderButton(0, 0, 100, 20, Component.literal(this.option.getValue().toString()), initialPosition) {
         protected void updateMessage() {
            N value = SliderBuilder.this.option.getValue();
            String formattedValue;
            if (!(value instanceof Integer) && !(value instanceof Long)) {
               String stepStr = SliderBuilder.this.step.toString();
               int decimalPlaces = 0;
               if (stepStr.contains(".")) {
                  decimalPlaces = stepStr.length() - stepStr.indexOf(46) - 1;
               }

               String format = "%." + decimalPlaces + "f";
               formattedValue = String.format(Locale.ROOT, format, SliderBuilder.this.option.getValue());
            } else {
               formattedValue = String.format(Locale.ROOT, "%d", value);
            }

            this.setMessage(Component.literal(formattedValue));
         }

         protected void applyValue() {
            if (SliderBuilder.this.option.getValue() instanceof Integer) {
               int imax = SliderBuilder.this.max.intValue();
               int imin = SliderBuilder.this.min.intValue();
               int istep = SliderBuilder.this.step.intValue();
               int newValue = imin + Math.round((imax - imin) * (float)this.value / istep) * istep;
               SliderBuilder.this.option.setValue((N)Math.round(newValue));
            } else if (SliderBuilder.this.option.getValue() instanceof Double) {
               double dmax = SliderBuilder.this.max.doubleValue();
               double dmin = SliderBuilder.this.min.doubleValue();
               double dstep = SliderBuilder.this.step.doubleValue();
               double newValue = dmin + Math.round((dmax - dmin) * this.value / dstep) * dstep;
               SliderBuilder.this.option.setValue((N)newValue);
            } else if (SliderBuilder.this.option.getValue() instanceof Float) {
               float fmax = SliderBuilder.this.max.floatValue();
               float fmin = SliderBuilder.this.min.floatValue();
               float fstep = SliderBuilder.this.step.floatValue();
               float newValue = fmin + Math.round((fmax - fmin) * (float)this.value / fstep) * fstep;
               SliderBuilder.this.option.setValue((N)newValue);
            }
         }
      };
      this.parent.addBuiltEntry(new MyConfigListWidget.SliderEntry(this.parent, this.button, this.option, this.indent, this.isEnabledSupplier));
   }
}
