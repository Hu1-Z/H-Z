package com.moulberry.axiom;

import java.util.Optional;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2514;
import net.minecraft.class_2519;
import net.minecraft.class_2520;

public class VersionUtilsNbt {
   public static String StringTag_value(class_2519 stringTag) {
      return stringTag.method_10714();
   }

   public static Optional<Byte> CompoundTag_getByte(class_2487 compoundTag, String key) {
      return helperCompoundTagGetByte(compoundTag, key);
   }

   public static Optional<Byte> helperCompoundTagGetByte(class_2487 compoundTag, String key) {
      return compoundTag.method_10573(key, 99) ? Optional.of(compoundTag.method_10571(key)) : Optional.empty();
   }

   public static byte CompoundTag_getByteOr(class_2487 compoundTag, String key, byte defaultValue) {
      return helperCompoundTagGetByteOr(compoundTag, key, defaultValue);
   }

   public static byte helperCompoundTagGetByteOr(class_2487 compoundTag, String key, byte defaultValue) {
      return compoundTag.method_10573(key, 99) ? compoundTag.method_10571(key) : defaultValue;
   }

   public static Optional<Short> CompoundTag_getShort(class_2487 compoundTag, String key) {
      return helperCompoundTagGetShort(compoundTag, key);
   }

   public static Optional<Short> helperCompoundTagGetShort(class_2487 compoundTag, String key) {
      return compoundTag.method_10573(key, 99) ? Optional.of(compoundTag.method_10568(key)) : Optional.empty();
   }

   public static short CompoundTag_getShortOr(class_2487 compoundTag, String key, short defaultValue) {
      return helperCompoundTagGetShortOr(compoundTag, key, defaultValue);
   }

   public static short helperCompoundTagGetShortOr(class_2487 compoundTag, String key, short defaultValue) {
      return compoundTag.method_10573(key, 99) ? compoundTag.method_10568(key) : defaultValue;
   }

   public static Optional<Integer> CompoundTag_getInt(class_2487 compoundTag, String key) {
      return helperCompoundTagGetInt(compoundTag, key);
   }

   public static Optional<Integer> helperCompoundTagGetInt(class_2487 compoundTag, String key) {
      return compoundTag.method_10573(key, 99) ? Optional.of(compoundTag.method_10550(key)) : Optional.empty();
   }

   public static int CompoundTag_getIntOr(class_2487 compoundTag, String key, int defaultValue) {
      return helperCompoundTagGetIntOr(compoundTag, key, defaultValue);
   }

   public static int helperCompoundTagGetIntOr(class_2487 compoundTag, String key, int defaultValue) {
      return compoundTag.method_10573(key, 99) ? compoundTag.method_10550(key) : defaultValue;
   }

   public static int ListTag_getIntOr(class_2499 listTag, int index, int defaultValue) {
      return helperListTagGetIntOr(listTag, index, defaultValue);
   }

   public static int helperListTagGetIntOr(class_2499 listTag, int index, int defaultValue) {
      return helperTagAsInt(listTag.method_10534(index)).orElse(defaultValue);
   }

   public static Optional<Integer> Tag_asInt(class_2520 tag) {
      return helperTagAsInt(tag);
   }

   public static Optional<Integer> helperTagAsInt(class_2520 tag) {
      return tag instanceof class_2514 numericTag ? Optional.of(numericTag.method_10701()) : Optional.empty();
   }

   public static Optional<Long> CompoundTag_getLong(class_2487 compoundTag, String key) {
      return helperCompoundTagGetLong(compoundTag, key);
   }

   public static Optional<Long> helperCompoundTagGetLong(class_2487 compoundTag, String key) {
      return compoundTag.method_10573(key, 99) ? Optional.of(compoundTag.method_10537(key)) : Optional.empty();
   }

   public static long CompoundTag_getLongOr(class_2487 compoundTag, String key, long defaultValue) {
      return helperCompoundTagGetLongOr(compoundTag, key, defaultValue);
   }

   public static long helperCompoundTagGetLongOr(class_2487 compoundTag, String key, long defaultValue) {
      return compoundTag.method_10573(key, 99) ? compoundTag.method_10537(key) : defaultValue;
   }

   public static Optional<Float> CompoundTag_getFloat(class_2487 compoundTag, String key) {
      return helperCompoundTagGetFloat(compoundTag, key);
   }

   public static Optional<Float> helperCompoundTagGetFloat(class_2487 compoundTag, String key) {
      return compoundTag.method_10573(key, 99) ? Optional.of(compoundTag.method_10583(key)) : Optional.empty();
   }

   public static float CompoundTag_getFloatOr(class_2487 compoundTag, String key, float defaultValue) {
      return helperCompoundTagGetFloatOr(compoundTag, key, defaultValue);
   }

   public static float helperCompoundTagGetFloatOr(class_2487 compoundTag, String key, float defaultValue) {
      return compoundTag.method_10573(key, 99) ? compoundTag.method_10583(key) : defaultValue;
   }

   public static float ListTag_getFloatOr(class_2499 listTag, int index, float defaultValue) {
      return helperListTagGetFloatOr(listTag, index, defaultValue);
   }

   public static float helperListTagGetFloatOr(class_2499 listTag, int index, float defaultValue) {
      return helperTagAsFloat(listTag.method_10534(index)).orElse(defaultValue);
   }

   public static Optional<Float> Tag_asFloat(class_2520 tag) {
      return helperTagAsFloat(tag);
   }

   public static Optional<Float> helperTagAsFloat(class_2520 tag) {
      return tag instanceof class_2514 numericTag ? Optional.of(numericTag.method_10700()) : Optional.empty();
   }

   public static Optional<Double> CompoundTag_getDouble(class_2487 compoundTag, String key) {
      return helperCompoundTagGetDouble(compoundTag, key);
   }

   public static Optional<Double> helperCompoundTagGetDouble(class_2487 compoundTag, String key) {
      return compoundTag.method_10573(key, 99) ? Optional.of(compoundTag.method_10574(key)) : Optional.empty();
   }

   public static double CompoundTag_getDoubleOr(class_2487 compoundTag, String key, double defaultValue) {
      return helperCompoundTagGetDoubleOr(compoundTag, key, defaultValue);
   }

   public static double helperCompoundTagGetDoubleOr(class_2487 compoundTag, String key, double defaultValue) {
      return compoundTag.method_10573(key, 99) ? compoundTag.method_10574(key) : defaultValue;
   }

   public static double ListTag_getDoubleOr(class_2499 listTag, int index, double defaultValue) {
      return helperListTagGetDoubleOr(listTag, index, defaultValue);
   }

   public static double helperListTagGetDoubleOr(class_2499 listTag, int index, double defaultValue) {
      return helperTagAsDouble(listTag.method_10534(index)).orElse(defaultValue);
   }

   public static Optional<Double> Tag_asDouble(class_2520 tag) {
      return helperTagAsDouble(tag);
   }

   public static Optional<Double> helperTagAsDouble(class_2520 tag) {
      return tag instanceof class_2514 numericTag ? Optional.of(numericTag.method_10697()) : Optional.empty();
   }

   public static Optional<String> CompoundTag_getString(class_2487 compoundTag, String key) {
      return helperCompoundTagGetString(compoundTag, key);
   }

   public static Optional<String> helperCompoundTagGetString(class_2487 compoundTag, String key) {
      return compoundTag.method_10573(key, 8) ? Optional.of(compoundTag.method_10558(key)) : Optional.empty();
   }

   public static String CompoundTag_getStringOr(class_2487 compoundTag, String key, String defaultValue) {
      return helperCompoundTagGetStringOr(compoundTag, key, defaultValue);
   }

   public static String helperCompoundTagGetStringOr(class_2487 compoundTag, String key, String defaultValue) {
      return compoundTag.method_10573(key, 8) ? compoundTag.method_10558(key) : defaultValue;
   }

   public static String ListTag_getStringOr(class_2499 listTag, int index, String defaultValue) {
      return helperListTagGetStringOr(listTag, index, defaultValue);
   }

   public static String helperListTagGetStringOr(class_2499 listTag, int index, String defaultValue) {
      return helperTagAsString(listTag.method_10534(index)).orElse(defaultValue);
   }

   public static Optional<String> Tag_asString(class_2520 tag) {
      return helperTagAsString(tag);
   }

   public static Optional<String> helperTagAsString(class_2520 tag) {
      return tag.method_10711() == 8 ? Optional.of(tag.method_10714()) : Optional.empty();
   }

   public static Optional<byte[]> CompoundTag_getByteArray(class_2487 compoundTag, String key) {
      return helperCompoundTagGetByteArray(compoundTag, key);
   }

   public static Optional<byte[]> helperCompoundTagGetByteArray(class_2487 compoundTag, String key) {
      return compoundTag.method_10573(key, 7) ? Optional.of(compoundTag.method_10547(key)) : Optional.empty();
   }

   public static Optional<int[]> CompoundTag_getIntArray(class_2487 compoundTag, String key) {
      return helperCompoundTagGetIntArray(compoundTag, key);
   }

   public static Optional<int[]> helperCompoundTagGetIntArray(class_2487 compoundTag, String key) {
      return compoundTag.method_10573(key, 11) ? Optional.of(compoundTag.method_10561(key)) : Optional.empty();
   }

   public static Optional<long[]> CompoundTag_getLongArray(class_2487 compoundTag, String key) {
      return helperCompoundTagGetLongArray(compoundTag, key);
   }

   public static Optional<long[]> helperCompoundTagGetLongArray(class_2487 compoundTag, String key) {
      return compoundTag.method_10573(key, 12) ? Optional.of(compoundTag.method_10565(key)) : Optional.empty();
   }

   public static Optional<class_2487> CompoundTag_getCompound(class_2487 compoundTag, String key) {
      return helperCompoundTagGetCompound(compoundTag, key);
   }

   public static Optional<class_2487> helperCompoundTagGetCompound(class_2487 compoundTag, String key) {
      return compoundTag.method_10573(key, 10) ? Optional.of(compoundTag.method_10562(key)) : Optional.empty();
   }

   public static class_2487 CompoundTag_getCompoundOrEmpty(class_2487 compoundTag, String key) {
      return compoundTag.method_10562(key);
   }

   public static class_2487 ListTag_getCompoundOrEmpty(class_2499 listTag, int index) {
      return listTag.method_10602(index);
   }

   public static Optional<Boolean> CompoundTag_getBoolean(class_2487 compoundTag, String key) {
      return helperCompoundTagGetBoolean(compoundTag, key);
   }

   public static Optional<Boolean> helperCompoundTagGetBoolean(class_2487 compoundTag, String key) {
      return compoundTag.method_10573(key, 99) ? Optional.of(compoundTag.method_10577(key)) : Optional.empty();
   }

   public static boolean CompoundTag_getBooleanOr(class_2487 compoundTag, String key, boolean defaultValue) {
      return helperCompoundTagGetBooleanOr(compoundTag, key, defaultValue);
   }

   public static boolean helperCompoundTagGetBooleanOr(class_2487 compoundTag, String key, boolean defaultValue) {
      return compoundTag.method_10573(key, 99) ? compoundTag.method_10577(key) : defaultValue;
   }
}
