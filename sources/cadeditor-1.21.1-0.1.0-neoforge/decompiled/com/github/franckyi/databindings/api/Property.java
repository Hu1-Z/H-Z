package com.github.franckyi.databindings.api;

public interface Property<T> extends ObservableValue<T> {
   void set(T var1);

   void bind(ObservableValue<? extends T> var1);

   void unbind();

   boolean isBound();

   ObservableValue<? extends T> getBoundValue();

   void bindBidirectional(Property<T> var1);

   void unbindBidirectional();
}
