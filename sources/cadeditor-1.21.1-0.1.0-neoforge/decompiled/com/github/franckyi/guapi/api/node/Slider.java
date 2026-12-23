package com.github.franckyi.guapi.api.node;

import com.github.franckyi.databindings.api.DoubleProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import net.minecraft.network.chat.Component;

public interface Slider extends Control {
   default double getValue() {
      return this.valueProperty().getValue();
   }

   DoubleProperty valueProperty();

   default void setValue(double value) {
      this.valueProperty().setValue(value);
   }

   default double getMinValue() {
      return this.minValueProperty().getValue();
   }

   DoubleProperty minValueProperty();

   default void setMinValue(double value) {
      this.minValueProperty().setValue(value);
   }

   default double getMaxValue() {
      return this.maxValueProperty().getValue();
   }

   DoubleProperty maxValueProperty();

   default void setMaxValue(double value) {
      this.maxValueProperty().setValue(value);
   }

   default double getStep() {
      return this.stepProperty().getValue();
   }

   DoubleProperty stepProperty();

   default void setStep(double value) {
      this.stepProperty().setValue(value);
   }

   default Slider.LabelFactory getLabelFactory() {
      return this.labelFactoryProperty().getValue();
   }

   ObjectProperty<Slider.LabelFactory> labelFactoryProperty();

   default void setLabelFactory(Slider.LabelFactory value) {
      this.labelFactoryProperty().setValue(value);
   }

   default void increment() {
      if (this.getValue() < this.getMaxValue()) {
         this.valueProperty().incr(this.getStep());
      }
   }

   default void decrement() {
      if (this.getValue() > this.getMinValue()) {
         this.valueProperty().decr(this.getStep());
      }
   }

   @FunctionalInterface
   interface LabelFactory {
      Component apply(double var1);
   }
}
