package com.sk89q.jnbt;

import org.enginehub.linbus.tree.LinIntTag;

@Deprecated
public final class IntTag extends Tag<Integer, LinIntTag> {
   public IntTag(int value) {
      this(LinIntTag.of(value));
   }

   public IntTag(LinIntTag tag) {
      super(tag);
   }

   public Integer getValue() {
      return (Integer)super.getValue();
   }
}
