package com.sk89q.jnbt;

import org.enginehub.linbus.tree.LinDoubleTag;

@Deprecated
public final class DoubleTag extends Tag<Double, LinDoubleTag> {
   public DoubleTag(double value) {
      this(LinDoubleTag.of(value));
   }

   public DoubleTag(LinDoubleTag tag) {
      super(tag);
   }

   public Double getValue() {
      return (Double)super.getValue();
   }
}
