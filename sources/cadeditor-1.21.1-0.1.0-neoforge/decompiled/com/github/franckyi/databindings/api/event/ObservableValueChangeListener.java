package com.github.franckyi.databindings.api.event;

@FunctionalInterface
public interface ObservableValueChangeListener<T> {
   void onValueChange(T var1, T var2);
}
