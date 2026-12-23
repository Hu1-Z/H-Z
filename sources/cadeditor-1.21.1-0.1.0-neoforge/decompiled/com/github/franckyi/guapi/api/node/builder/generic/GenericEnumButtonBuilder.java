package com.github.franckyi.guapi.api.node.builder.generic;

import com.github.franckyi.guapi.api.node.EnumButton;
import java.util.function.Function;
import net.minecraft.network.chat.Component;

public interface GenericEnumButtonBuilder<E, N extends EnumButton<E>> extends EnumButton<E>, GenericButtonBuilder<N> {
   default N value(E value) {
      return this.with(n -> n.setValue(value));
   }

   default N valueIndex(int value) {
      return this.with(n -> n.setValueIndex(value));
   }

   default N textFactory(Function<E, Component> value) {
      return this.with(n -> n.setTextFactory(value));
   }
}
