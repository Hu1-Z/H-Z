package com.github.franckyi.databindings.api;

import java.util.function.DoubleSupplier;

public interface ObservableDoubleValue extends ObservableValue<Double> {
   static ObservableDoubleValue unmodifiable(double value) {
      return new ObservableDoubleValue.Unmodifiable() {
         public Double get() {
            return value;
         }
      };
   }

   static ObservableDoubleValue readOnly(DoubleProperty property) {
      return DataBindings.getPropertyFactory().createReadOnlyProperty(property);
   }

   static ObservableDoubleValue observe(DoubleSupplier supplier, ObservableValue<?>... triggers) {
      return DataBindings.getMappingFactory().createDoubleMapping(supplier, triggers);
   }

   default double getValue() {
      return this.get() == null ? 0.0 : this.get();
   }

   default ObservableDoubleValue add(double other) {
      return this.mapToDouble(i -> i + other);
   }

   default ObservableDoubleValue substract(double other) {
      return this.mapToDouble(i -> i - other);
   }

   default ObservableDoubleValue multiply(double other) {
      return this.mapToDouble(i -> i * other);
   }

   default ObservableDoubleValue divide(double other) {
      return this.mapToDouble(i -> i / other);
   }

   default ObservableDoubleValue add(ObservableValue<Double> other) {
      return observe(() -> this.get() + other.get(), this, other);
   }

   default ObservableDoubleValue substract(ObservableValue<Double> other) {
      return observe(() -> this.get() - other.get(), this, other);
   }

   default ObservableDoubleValue multiply(ObservableValue<Double> other) {
      return observe(() -> this.get() * other.get(), this, other);
   }

   default ObservableDoubleValue divide(ObservableValue<Double> other) {
      return observe(() -> this.get() / other.get(), this, other);
   }

   abstract class Unmodifiable extends ObservableValue.Unmodifiable<Double> implements ObservableDoubleValue {
   }
}
