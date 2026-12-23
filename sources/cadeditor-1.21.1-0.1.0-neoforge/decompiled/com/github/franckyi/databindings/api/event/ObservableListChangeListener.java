package com.github.franckyi.databindings.api.event;

@FunctionalInterface
public interface ObservableListChangeListener<E> {
   void onListChange(ObservableListChangeEvent<? extends E> var1);
}
