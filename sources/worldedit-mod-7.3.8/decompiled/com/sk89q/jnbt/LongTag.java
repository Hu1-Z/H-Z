package com.sk89q.jnbt;

import org.enginehub.linbus.tree.LinLongTag;

@Deprecated
public final class LongTag extends Tag<Long, LinLongTag> {
   public LongTag(long value) {
      this(LinLongTag.of(value));
   }

   public LongTag(LinLongTag tag) {
      super(tag);
   }

   public Long getValue() {
      return (Long)super.getValue();
   }
}
