package com.github.franckyi.databindings.api;

public interface DoubleProperty extends Property<Double>, ObservableDoubleValue {
   static DoubleProperty create() {
      return DataBindings.getPropertyFactory().createDoubleProperty();
   }

   static DoubleProperty create(double value) {
      return DataBindings.getPropertyFactory().createDoubleProperty(value);
   }

   default void setValue(double value) {
      this.set(value);
   }

   default void incr() {
      this.incr(1.0);
   }

   default void incr(double value) {
      this.setValue(this.getValue() + value);
   }

   default void decr() {
      this.decr(1.0);
   }

   default void decr(double value) {
      this.setValue(this.getValue() - value);
   }
}
