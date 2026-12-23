package com.moulberry.axiom.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2248;
import net.minecraft.class_2540;
import net.minecraft.class_2680;
import net.minecraft.class_3965;
import net.minecraft.class_7923;
import net.minecraft.class_9129;

public class NetworkHelper {
   public static class_3965 readBlockHitResult(class_2540 input) {
      return input.method_17814();
   }

   public static void writeBlockHitResult(class_2540 output, class_3965 blockHit) {
      output.method_17813(blockHit);
   }

   public static <T> void writeCollection(class_2540 friendlyByteBuf, Collection<T> collection, BiConsumer<class_2540, T> biConsumer) {
      friendlyByteBuf.method_10804(collection.size());

      for (T item : collection) {
         biConsumer.accept(friendlyByteBuf, item);
      }
   }

   public static <K, V> void writeMap(class_2540 friendlyByteBuf, Map<K, V> map, BiConsumer<class_2540, K> keyWriter, BiConsumer<class_2540, V> valueWriter) {
      friendlyByteBuf.method_10804(map.size());

      for (Entry<K, V> entry : map.entrySet()) {
         keyWriter.accept(friendlyByteBuf, entry.getKey());
         valueWriter.accept(friendlyByteBuf, entry.getValue());
      }
   }

   public static <T> ArrayList<T> readList(class_2540 friendlyByteBuf, Function<class_2540, T> function) {
      int count = friendlyByteBuf.method_10816();
      ArrayList<T> list = new ArrayList<>(Math.min(1024, count));

      for (int i = 0; i < count; i++) {
         T item = function.apply(friendlyByteBuf);
         list.add(item);
      }

      return list;
   }

   public static <K, V> LinkedHashMap<K, V> readLinkedHashMap(class_2540 friendlyByteBuf, Function<class_2540, K> keys, Function<class_2540, V> values) {
      int count = friendlyByteBuf.method_10816();
      LinkedHashMap<K, V> map = new LinkedHashMap<>(Math.min(1024, count));

      for (int i = 0; i < count; i++) {
         K key = keys.apply(friendlyByteBuf);
         V value = values.apply(friendlyByteBuf);
         map.put(key, value);
      }

      return map;
   }

   public static <T> LinkedHashSet<T> readLinkedHashSet(class_2540 friendlyByteBuf, Function<class_2540, T> function) {
      int count = friendlyByteBuf.method_10816();
      LinkedHashSet<T> list = new LinkedHashSet<>(Math.min(1024, count));

      for (int i = 0; i < count; i++) {
         T item = function.apply(friendlyByteBuf);
         list.add(item);
      }

      return list;
   }

   public static class_1799 readItemStack(class_2540 friendlyByteBuf) {
      return (class_1799)class_1799.field_49268.decode((class_9129)friendlyByteBuf);
   }

   public static void writeItemStack(class_2540 friendlyByteBuf, class_1799 itemStack) {
      class_1799.field_49268.encode((class_9129)friendlyByteBuf, itemStack);
   }

   public static class_2680 readBlockStateByIdOrString(class_2540 friendlyByteBuf) {
      int id = friendlyByteBuf.method_10816();
      if (id != -1) {
         return class_2248.method_9531(id);
      }

      String asString = friendlyByteBuf.method_19772();
      return BlockHelper.readVanillaStateByString(asString);
   }

   public static class_2680 readBlockState(class_2540 friendlyByteBuf) {
      return (class_2680)friendlyByteBuf.method_52962(class_2248.field_10651::method_10200);
   }

   public static void writeBlockState(class_2540 friendlyByteBuf, class_2680 blockState) {
      friendlyByteBuf.method_52963(class_2248.field_10651::method_56158, blockState);
   }

   public static class_2248 readBlock(class_2540 friendlyByteBuf) {
      return (class_2248)friendlyByteBuf.method_52962(class_7923.field_41175::method_10200);
   }

   public static void writeBlock(class_2540 friendlyByteBuf, class_2248 block) {
      friendlyByteBuf.method_52963(class_7923.field_41175::method_56158, block);
   }

   public static class_1792 readItem(class_2540 friendlyByteBuf) {
      return (class_1792)friendlyByteBuf.method_52962(class_7923.field_41178::method_10200);
   }

   public static void writeItem(class_2540 friendlyByteBuf, class_1792 item) {
      friendlyByteBuf.method_52963(class_7923.field_41178::method_56158, item);
   }
}
