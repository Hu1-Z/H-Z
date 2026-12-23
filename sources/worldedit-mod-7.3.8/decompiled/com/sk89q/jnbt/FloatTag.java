package com.sk89q.jnbt;

import org.enginehub.linbus.tree.LinFloatTag;

@Deprecated
public final class FloatTag extends Tag<Float, LinFloatTag> {
   public FloatTag(float value) {
      this(LinFloatTag.of(value));
   }

   public FloatTag(LinFloatTag tag) {
      super(tag);
   }

   public Float getValue() {
      return (Float)super.getValue();
   }
}
