package com.github.franckyi.databindings.api;

import java.util.function.Supplier;

public interface ObservableStringValue extends ObservableObjectValue<String> {
   static ObservableStringValue unmodifiable(String value) {
      return new ObservableStringValue.Unmodifiable() {
         public String get() {
            return value;
         }
      };
   }

   static ObservableStringValue readOnly(StringProperty property) {
      return DataBindings.getPropertyFactory().createReadOnlyProperty(property);
   }

   static ObservableStringValue observe(Supplier<String> supplier, ObservableValue<?>... triggers) {
      return DataBindings.getMappingFactory().createStringMapping(supplier, triggers);
   }

   default ObservableStringValue append(String other) {
      return this.mapToString(s -> s + other, other);
   }

   default ObservableStringValue prepend(String other) {
      return this.mapToString(s -> other + s, other);
   }

   default ObservableStringValue append(ObservableValue<String> other) {
      return observe(() -> this.get() + other.get(), this, other);
   }

   default ObservableStringValue prepend(ObservableValue<String> other) {
      return observe(() -> other.get() + this.get(), this, other);
   }

   abstract class Unmodifiable extends ObservableValue.Unmodifiable<String> implements ObservableStringValue {
   }
}
