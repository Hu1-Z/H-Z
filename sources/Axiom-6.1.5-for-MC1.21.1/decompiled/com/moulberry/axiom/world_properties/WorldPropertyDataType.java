package com.moulberry.axiom.world_properties;

import com.moulberry.axiom.utils.NetworkHelper;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_2540;
import net.minecraft.class_3902;

public abstract class WorldPropertyDataType<T> {
   public static WorldPropertyDataType<Boolean> BOOLEAN = new WorldPropertyDataType<Boolean>() {
      @Override
      public int getTypeId() {
         return 0;
      }

      public byte[] serialize(Boolean value) {
         return new byte[]{(byte)(value ? 1 : 0)};
      }

      public Boolean deserialize(byte[] bytes) {
         return bytes[0] != 0;
      }
   };
   public static WorldPropertyDataType<Integer> INTEGER = new WorldPropertyDataType<Integer>() {
      @Override
      public int getTypeId() {
         return 1;
      }

      public byte[] serialize(Integer value) {
         class_2540 buf = new class_2540(Unpooled.buffer(8));
         buf.method_10804(value);
         byte[] bytes = new byte[buf.writerIndex()];
         buf.method_52952(0, bytes);
         return bytes;
      }

      public Integer deserialize(byte[] bytes) {
         class_2540 buf = new class_2540(Unpooled.wrappedBuffer(bytes));
         return buf.method_10816();
      }
   };
   public static WorldPropertyDataType<String> STRING = new WorldPropertyDataType<String>() {
      @Override
      public int getTypeId() {
         return 2;
      }

      public byte[] serialize(String value) {
         return value.getBytes(StandardCharsets.UTF_8);
      }

      public String deserialize(byte[] bytes) {
         return new String(bytes, StandardCharsets.UTF_8);
      }
   };
   public static WorldPropertyDataType<class_1792> ITEM = new WorldPropertyDataType<class_1792>() {
      @Override
      public int getTypeId() {
         return 3;
      }

      public byte[] serialize(class_1792 value) {
         class_2540 buf = new class_2540(Unpooled.buffer(8));
         NetworkHelper.writeItem(buf, value);
         byte[] bytes = new byte[buf.writerIndex()];
         buf.method_52952(0, bytes);
         return bytes;
      }

      public class_1792 deserialize(byte[] bytes) {
         class_2540 buf = new class_2540(Unpooled.wrappedBuffer(bytes));
         return NetworkHelper.readItem(buf);
      }
   };
   public static WorldPropertyDataType<class_2248> BLOCK = new WorldPropertyDataType<class_2248>() {
      @Override
      public int getTypeId() {
         return 4;
      }

      public byte[] serialize(class_2248 value) {
         class_2540 buf = new class_2540(Unpooled.buffer(8));
         NetworkHelper.writeBlock(buf, value);
         byte[] bytes = new byte[buf.writerIndex()];
         buf.method_52952(0, bytes);
         return bytes;
      }

      public class_2248 deserialize(byte[] bytes) {
         class_2540 buf = new class_2540(Unpooled.wrappedBuffer(bytes));
         return NetworkHelper.readBlock(buf);
      }
   };
   public static WorldPropertyDataType<class_3902> EMPTY = new WorldPropertyDataType<class_3902>() {
      @Override
      public int getTypeId() {
         return 5;
      }

      public byte[] serialize(class_3902 value) {
         return new byte[0];
      }

      public class_3902 deserialize(byte[] bytes) {
         return class_3902.field_17274;
      }
   };

   public abstract int getTypeId();

   public abstract byte[] serialize(T var1);

   public abstract T deserialize(byte[] var1);
}
