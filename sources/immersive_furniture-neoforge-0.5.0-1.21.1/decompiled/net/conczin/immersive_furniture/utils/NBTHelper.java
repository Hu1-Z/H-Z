package net.conczin.immersive_furniture.utils;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

public class NBTHelper {
   public static String getString(CompoundTag tag, String key, String defaultValue) {
      return tag.contains(key) ? tag.getString(key) : defaultValue;
   }

   public static int getInt(CompoundTag tag, String key, int defaultValue) {
      return tag.contains(key) ? tag.getInt(key) : defaultValue;
   }

   public static float getFloat(CompoundTag tag, String key, float defaultValue) {
      return tag.contains(key) ? tag.getFloat(key) : defaultValue;
   }

   public static double getDouble(CompoundTag tag, String key, double defaultValue) {
      return tag.contains(key) ? tag.getDouble(key) : defaultValue;
   }

   public static boolean getBoolean(CompoundTag tag, String key, boolean defaultValue) {
      return tag.contains(key) ? tag.getBoolean(key) : defaultValue;
   }

   public static byte getByte(CompoundTag tag, String key, byte defaultValue) {
      return tag.contains(key) ? tag.getByte(key) : defaultValue;
   }

   public static short getShort(CompoundTag tag, String key, short defaultValue) {
      return tag.contains(key) ? tag.getShort(key) : defaultValue;
   }

   public static long getLong(CompoundTag tag, String key, long defaultValue) {
      return tag.contains(key) ? tag.getLong(key) : defaultValue;
   }

   public static ResourceLocation getResourceLocation(CompoundTag tag, String key, ResourceLocation defaultValue) {
      if (!tag.contains(key)) {
         return defaultValue;
      }

      ResourceLocation location = ResourceLocation.tryParse(tag.getString(key));
      return location == null ? defaultValue : location;
   }

   public static <E extends Enum<E>> E getEnum(CompoundTag tag, Class<E> enumClass, String key, E defaultValue) {
      try {
         return Enum.valueOf(enumClass, tag.getString(key).toUpperCase());
      } catch (IllegalArgumentException | NullPointerException e) {
         return defaultValue;
      }
   }

   public static ListTag getFloatList(Vector3f vec) {
      ListTag listTag = new ListTag();
      listTag.add(FloatTag.valueOf(vec.x));
      listTag.add(FloatTag.valueOf(vec.y));
      listTag.add(FloatTag.valueOf(vec.z));
      return listTag;
   }

   public static Vector3f getVector3f(ListTag listTag) {
      return new Vector3f(listTag.getFloat(0), listTag.getFloat(1), listTag.getFloat(2));
   }

   public static ListTag getStringList(Set<String> stringSet) {
      ListTag listTag = new ListTag();

      for (String str : stringSet) {
         listTag.add(StringTag.valueOf(str));
      }

      return listTag;
   }

   public static Set<String> getStringSet(ListTag listTag) {
      Set<String> stringSet = new LinkedHashSet<>();

      for (Tag tag : listTag) {
         if (tag instanceof StringTag stringTag) {
            stringSet.add(stringTag.getAsString());
         }
      }

      return stringSet;
   }
}
