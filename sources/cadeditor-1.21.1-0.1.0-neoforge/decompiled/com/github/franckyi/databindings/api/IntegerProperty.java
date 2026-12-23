package com.github.franckyi.databindings.api;

public interface IntegerProperty extends Property<Integer>, ObservableIntegerValue {
   static IntegerProperty create() {
      return DataBindings.getPropertyFactory().createIntegerProperty();
   }

   static IntegerProperty create(int value) {
      return DataBindings.getPropertyFactory().createIntegerProperty(value);
   }

   default void setValue(int value) {
      this.set(value);
   }

   default void incr() {
      this.incr(1);
   }

   default void incr(int value) {
      this.setValue(this.getValue() + value);
   }

   default void decr() {
      this.decr(1);
   }

   default void decr(int value) {
      this.setValue(this.getValue() - value);
   }
}
