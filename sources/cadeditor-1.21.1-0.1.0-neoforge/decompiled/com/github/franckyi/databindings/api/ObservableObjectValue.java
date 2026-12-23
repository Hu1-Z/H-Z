package com.github.franckyi.databindings.api;

import java.util.function.Supplier;

public interface ObservableObjectValue<T> extends ObservableValue<T> {
   static <T> ObservableObjectValue<T> unmodifiable(T value) {
      return new ObservableObjectValue.Unmodifiable<T>() {
         @Override
         public T get() {
            return value;
         }
      };
   }

   static <T> ObservableObjectValue<T> readOnly(ObjectProperty<T> property) {
      return DataBindings.getPropertyFactory().createReadOnlyProperty(property);
   }

   static <T> ObservableObjectValue<T> observe(Supplier<T> valueSupplier, ObservableValue<?>... triggers) {
      return DataBindings.getMappingFactory().createMapping(valueSupplier, triggers);
   }

   default T getValue() {
      return this.get();
   }

   default boolean hasValue() {
      return this.get() != null;
   }

   abstract class Unmodifiable<T> extends ObservableValue.Unmodifiable<T> implements ObservableObjectValue<T> {
   }
}
