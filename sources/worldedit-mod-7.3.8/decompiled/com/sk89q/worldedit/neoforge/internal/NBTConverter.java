package com.sk89q.worldedit.neoforge.internal;

import java.util.Arrays;
import java.util.Set;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.enginehub.linbus.common.LinTagId;
import org.enginehub.linbus.tree.LinByteArrayTag;
import org.enginehub.linbus.tree.LinByteTag;
import org.enginehub.linbus.tree.LinCompoundTag;
import org.enginehub.linbus.tree.LinDoubleTag;
import org.enginehub.linbus.tree.LinEndTag;
import org.enginehub.linbus.tree.LinFloatTag;
import org.enginehub.linbus.tree.LinIntArrayTag;
import org.enginehub.linbus.tree.LinIntTag;
import org.enginehub.linbus.tree.LinListTag;
import org.enginehub.linbus.tree.LinLongArrayTag;
import org.enginehub.linbus.tree.LinLongTag;
import org.enginehub.linbus.tree.LinShortTag;
import org.enginehub.linbus.tree.LinStringTag;
import org.enginehub.linbus.tree.LinTag;
import org.enginehub.linbus.tree.LinTagType;

public final class NBTConverter {
   private NBTConverter() {
   }

   public static Tag toNative(LinTag<?> tag) {
      if (tag instanceof LinIntArrayTag t) {
         return toNative(t);
      } else if (tag instanceof LinListTag<?> t) {
         return toNative(t);
      } else if (tag instanceof LinLongTag t) {
         return toNative(t);
      } else if (tag instanceof LinLongArrayTag t) {
         return toNative(t);
      } else if (tag instanceof LinStringTag t) {
         return toNative(t);
      } else if (tag instanceof LinIntTag t) {
         return toNative(t);
      } else if (tag instanceof LinByteTag t) {
         return toNative(t);
      } else if (tag instanceof LinByteArrayTag t) {
         return toNative(t);
      } else if (tag instanceof LinCompoundTag t) {
         return toNative(t);
      } else if (tag instanceof LinFloatTag t) {
         return toNative(t);
      } else if (tag instanceof LinShortTag t) {
         return toNative(t);
      } else if (tag instanceof LinDoubleTag t) {
         return toNative(t);
      } else {
         throw new IllegalArgumentException("Can't convert tag of type " + tag.getClass().getCanonicalName());
      }
   }

   public static IntArrayTag toNative(LinIntArrayTag tag) {
      int[] value = tag.value();
      return new IntArrayTag(Arrays.copyOf(value, value.length));
   }

   public static ListTag toNative(LinListTag<?> tag) {
      ListTag list = new ListTag();

      for (LinTag<?> child : tag.value()) {
         list.add(toNative(child));
      }

      return list;
   }

   public static LongTag toNative(LinLongTag tag) {
      return LongTag.valueOf(tag.value());
   }

   public static LongArrayTag toNative(LinLongArrayTag tag) {
      return new LongArrayTag((long[])tag.value().clone());
   }

   public static StringTag toNative(LinStringTag tag) {
      return StringTag.valueOf(tag.value());
   }

   public static IntTag toNative(LinIntTag tag) {
      return IntTag.valueOf(tag.value());
   }

   public static ByteTag toNative(LinByteTag tag) {
      return ByteTag.valueOf(tag.value());
   }

   public static ByteArrayTag toNative(LinByteArrayTag tag) {
      return new ByteArrayTag((byte[])tag.value().clone());
   }

   public static CompoundTag toNative(LinCompoundTag tag) {
      CompoundTag compound = new CompoundTag();
      tag.value().forEach((key, value) -> compound.put(key, toNative((LinTag<?>)value)));
      return compound;
   }

   public static FloatTag toNative(LinFloatTag tag) {
      return FloatTag.valueOf(tag.value());
   }

   public static ShortTag toNative(LinShortTag tag) {
      return ShortTag.valueOf(tag.value());
   }

   public static DoubleTag toNative(LinDoubleTag tag) {
      return DoubleTag.valueOf(tag.value());
   }

   public static LinTag<?> fromNative(Tag other) {
      if (other instanceof IntArrayTag) {
         return fromNative((IntArrayTag)other);
      } else if (other instanceof ListTag) {
         return fromNative((ListTag)other);
      } else if (other instanceof EndTag) {
         return fromNative((EndTag)other);
      } else if (other instanceof LongTag) {
         return fromNative((LongTag)other);
      } else if (other instanceof LongArrayTag) {
         return fromNative((LongArrayTag)other);
      } else if (other instanceof StringTag) {
         return fromNative((StringTag)other);
      } else if (other instanceof IntTag) {
         return fromNative((IntTag)other);
      } else if (other instanceof ByteTag) {
         return fromNative((ByteTag)other);
      } else if (other instanceof ByteArrayTag) {
         return fromNative((ByteArrayTag)other);
      } else if (other instanceof CompoundTag) {
         return fromNative((CompoundTag)other);
      } else if (other instanceof FloatTag) {
         return fromNative((FloatTag)other);
      } else if (other instanceof ShortTag) {
         return fromNative((ShortTag)other);
      } else if (other instanceof DoubleTag) {
         return fromNative((DoubleTag)other);
      } else {
         throw new IllegalArgumentException("Can't convert other of type " + other.getClass().getCanonicalName());
      }
   }

   public static LinIntArrayTag fromNative(IntArrayTag other) {
      int[] value = other.getAsIntArray();
      return LinIntArrayTag.of(Arrays.copyOf(value, value.length));
   }

   public static LinListTag<?> fromNative(ListTag other) {
      LinListTag.Builder<LinTag<?>> list = LinListTag.builder(LinTagType.fromId(LinTagId.fromId(other.getElementType())));

      for (Tag tag : other) {
         list.add(fromNative(tag));
      }

      return list.build();
   }

   public static LinEndTag fromNative(EndTag other) {
      return LinEndTag.instance();
   }

   public static LinLongTag fromNative(LongTag other) {
      return LinLongTag.of(other.getAsLong());
   }

   public static LinLongArrayTag fromNative(LongArrayTag other) {
      return LinLongArrayTag.of((long[])other.getAsLongArray().clone());
   }

   public static LinStringTag fromNative(StringTag other) {
      return LinStringTag.of(other.getAsString());
   }

   public static LinIntTag fromNative(IntTag other) {
      return LinIntTag.of(other.getAsInt());
   }

   public static LinByteTag fromNative(ByteTag other) {
      return LinByteTag.of(other.getAsByte());
   }

   public static LinByteArrayTag fromNative(ByteArrayTag other) {
      return LinByteArrayTag.of((byte[])other.getAsByteArray().clone());
   }

   public static LinCompoundTag fromNative(CompoundTag other) {
      Set<String> tags = other.getAllKeys();
      LinCompoundTag.Builder builder = LinCompoundTag.builder();

      for (String tagName : tags) {
         builder.put(tagName, fromNative(other.get(tagName)));
      }

      return builder.build();
   }

   public static LinFloatTag fromNative(FloatTag other) {
      return LinFloatTag.of(other.getAsFloat());
   }

   public static LinShortTag fromNative(ShortTag other) {
      return LinShortTag.of(other.getAsShort());
   }

   public static LinDoubleTag fromNative(DoubleTag other) {
      return LinDoubleTag.of(other.getAsDouble());
   }
}
