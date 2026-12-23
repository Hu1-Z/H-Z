package com.github.franckyi.databindings.api;

import java.util.function.IntSupplier;

public interface ObservableIntegerValue extends ObservableValue<Integer> {
   static ObservableIntegerValue unmodifiable(int value) {
      return new ObservableIntegerValue.Unmodifiable() {
         public Integer get() {
            return value;
         }
      };
   }

   static ObservableIntegerValue readOnly(IntegerProperty property) {
      return DataBindings.getPropertyFactory().createReadOnlyProperty(property);
   }

   static ObservableIntegerValue observe(IntSupplier supplier, ObservableValue<?>... triggers) {
      return DataBindings.getMappingFactory().createIntegerMapping(supplier, triggers);
   }

   default int getValue() {
      return this.get() == null ? 0 : this.get();
   }

   default ObservableIntegerValue add(int other) {
      return this.mapToInt(i -> i + other);
   }

   default ObservableIntegerValue substract(int other) {
      return this.mapToInt(i -> i - other);
   }

   default ObservableIntegerValue multiply(int other) {
      return this.mapToInt(i -> i * other);
   }

   default ObservableIntegerValue divide(int other) {
      return this.mapToInt(i -> i / other);
   }

   default ObservableIntegerValue add(ObservableValue<Integer> other) {
      return observe(() -> this.get() + other.get(), this, other);
   }

   default ObservableIntegerValue substract(ObservableValue<Integer> other) {
      return observe(() -> this.get() - other.get(), this, other);
   }

   default ObservableIntegerValue multiply(ObservableValue<Integer> other) {
      return observe(() -> this.get() * other.get(), this, other);
   }

   default ObservableIntegerValue divide(ObservableValue<Integer> other) {
      return observe(() -> this.get() / other.get(), this, other);
   }

   default ObservableBooleanValue eq(int value) {
      return this.mapToBoolean(i -> i == value);
   }

   default ObservableBooleanValue neq(int value) {
      return this.mapToBoolean(i -> i != value);
   }

   default ObservableBooleanValue gt(int value) {
      return this.mapToBoolean(i -> i > value);
   }

   default ObservableBooleanValue lt(int value) {
      return this.mapToBoolean(i -> i < value);
   }

   default ObservableBooleanValue gte(int value) {
      return this.mapToBoolean(i -> i >= value);
   }

   default ObservableBooleanValue lte(int value) {
      return this.mapToBoolean(i -> i <= value);
   }

   default ObservableBooleanValue eq(ObservableValue<Integer> value) {
      return ObservableBooleanValue.observe(() -> this.getValue() == value.get(), this, value);
   }

   default ObservableBooleanValue neq(ObservableValue<Integer> value) {
      return ObservableBooleanValue.observe(() -> this.getValue() != value.get(), this, value);
   }

   default ObservableBooleanValue gt(ObservableValue<Integer> value) {
      return ObservableBooleanValue.observe(() -> this.getValue() > value.get(), this, value);
   }

   default ObservableBooleanValue lt(ObservableValue<Integer> value) {
      return ObservableBooleanValue.observe(() -> this.getValue() < value.get(), this, value);
   }

   default ObservableBooleanValue gte(ObservableValue<Integer> value) {
      return ObservableBooleanValue.observe(() -> this.getValue() >= value.get(), this, value);
   }

   default ObservableBooleanValue lte(ObservableValue<Integer> value) {
      return ObservableBooleanValue.observe(() -> this.getValue() <= value.get(), this, value);
   }

   abstract class Unmodifiable extends ObservableValue.Unmodifiable<Integer> implements ObservableIntegerValue {
   }
}
