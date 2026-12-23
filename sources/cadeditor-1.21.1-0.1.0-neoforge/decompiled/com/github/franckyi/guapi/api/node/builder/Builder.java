package com.github.franckyi.guapi.api.node.builder;

import java.util.function.Consumer;

public interface Builder<T> {
   default T getThis() {
      return (T)this;
   }

   default T with(Consumer<T> with) {
      with.accept(this.getThis());
      return this.getThis();
   }
}
