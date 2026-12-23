package com.sk89q.jnbt;

import java.io.DataOutputStream;
import org.enginehub.linbus.stream.LinBinaryIO;
import org.enginehub.linbus.stream.LinStream;
import org.enginehub.linbus.tree.LinByteArrayTag;
import org.enginehub.linbus.tree.LinByteTag;
import org.enginehub.linbus.tree.LinCompoundTag;
import org.enginehub.linbus.tree.LinDoubleTag;
import org.enginehub.linbus.tree.LinFloatTag;
import org.enginehub.linbus.tree.LinIntArrayTag;
import org.enginehub.linbus.tree.LinIntTag;
import org.enginehub.linbus.tree.LinListTag;
import org.enginehub.linbus.tree.LinLongArrayTag;
import org.enginehub.linbus.tree.LinLongTag;
import org.enginehub.linbus.tree.LinShortTag;
import org.enginehub.linbus.tree.LinStringTag;
import org.enginehub.linbus.tree.LinTag;

@Deprecated
public class LinBusConverter {
   public static <V, LT extends LinTag<? extends V>> Tag<V, LT> toJnbtTag(LT tag) {
      return switch (tag.type().id()) {
         case BYTE_ARRAY -> new ByteArrayTag((LinByteArrayTag)tag);
         case BYTE -> new ByteTag((LinByteTag)tag);
         case COMPOUND -> new CompoundTag((LinCompoundTag)tag);
         case DOUBLE -> new DoubleTag((LinDoubleTag)tag);
         case END -> new EndTag();
         case FLOAT -> new FloatTag((LinFloatTag)tag);
         case INT_ARRAY -> new IntArrayTag((LinIntArrayTag)tag);
         case INT -> new IntTag((LinIntTag)tag);
         case LIST -> new ListTag((LinListTag)tag);
         case LONG_ARRAY -> new LongArrayTag((LinLongArrayTag)tag);
         case LONG -> new LongTag((LinLongTag)tag);
         case SHORT -> new ShortTag((LinShortTag)tag);
         case STRING -> new StringTag((LinStringTag)tag);
      };
   }

   public static LinStream convertStream(NBTInputStream inputStream) {
      return LinBinaryIO.read(inputStream.is);
   }

   public static DataOutputStream convertStream(NBTOutputStream outputStream) {
      return outputStream.os;
   }

   private LinBusConverter() {
   }
}
