package com.sk89q.jnbt;

import org.enginehub.linbus.tree.LinByteTag;

@Deprecated
public final class ByteTag extends Tag<Byte, LinByteTag> {
   public ByteTag(byte value) {
      this(LinByteTag.of(value));
   }

   public ByteTag(LinByteTag tag) {
      super(tag);
   }

   public Byte getValue() {
      return (Byte)super.getValue();
   }
}
