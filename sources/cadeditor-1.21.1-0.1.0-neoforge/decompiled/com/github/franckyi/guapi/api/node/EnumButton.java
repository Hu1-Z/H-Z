package com.github.franckyi.guapi.api.node;

import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.ObservableList;
import java.util.function.Function;
import net.minecraft.network.chat.Component;

public interface EnumButton<E> extends Button {
   default E getValue() {
      return this.valueProperty().getValue();
   }

   ObjectProperty<E> valueProperty();

   default void setValue(E value) {
      this.valueProperty().setValue(value);
   }

   default int getValueIndex() {
      return this.valueIndexProperty().getValue();
   }

   IntegerProperty valueIndexProperty();

   default void setValueIndex(int value) {
      this.valueIndexProperty().setValue(value);
   }

   default Function<E, Component> getTextFactory() {
      return this.textFactoryProperty().getValue();
   }

   ObjectProperty<Function<E, Component>> textFactoryProperty();

   default void setTextFactory(Function<E, Component> value) {
      this.textFactoryProperty().setValue(value);
   }

   ObservableList<E> getValues();
}
