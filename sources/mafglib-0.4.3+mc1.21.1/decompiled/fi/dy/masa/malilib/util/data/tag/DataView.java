package fi.dy.masa.malilib.util.data.tag;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import fi.dy.masa.malilib.util.data.tag.util.DataOps;
import java.util.Optional;
import java.util.Set;
import net.minecraft.nbt.Tag;

public interface DataView {
   boolean contains(String var1, int var2);

   boolean containsList(String var1, int var2);

   boolean containsLenient(String var1);

   int size();

   boolean isEmpty();

   Set<String> getKeys();

   Optional<BaseData> getData(String var1);

   Optional<Integer> getDataType(String var1);

   boolean getBoolean(String var1);

   byte getByte(String var1);

   short getShort(String var1);

   int getInt(String var1);

   long getLong(String var1);

   float getFloat(String var1);

   double getDouble(String var1);

   String getString(String var1);

   byte[] getByteArray(String var1);

   int[] getIntArray(String var1);

   long[] getLongArray(String var1);

   CompoundData getCompound(String var1);

   ListData getList(String var1);

   default <T> Optional<T> getCodec(String key, Codec<T> codec) {
      return this.getCodec(key, codec, DataOps.INSTANCE);
   }

   default <T> Optional<T> getCodec(String key, Codec<T> codec, DynamicOps<BaseData> ops) {
      return Optional.empty();
   }

   default <T> Optional<T> getNbtCodec(String key, Codec<T> codec, DynamicOps<Tag> ops) {
      return Optional.empty();
   }

   default boolean getBooleanOrDefault(String key, boolean defaultValue) {
      return !this.contains(key, 1) ? defaultValue : this.getBoolean(key);
   }

   default byte getByteOrDefault(String key, byte defaultValue) {
      return !this.contains(key, 99) ? defaultValue : this.getByte(key);
   }

   default short getShortOrDefault(String key, short defaultValue) {
      return !this.contains(key, 99) ? defaultValue : this.getShort(key);
   }

   default int getIntOrDefault(String key, int defaultValue) {
      return !this.contains(key, 99) ? defaultValue : this.getInt(key);
   }

   default long getLongOrDefault(String key, long defaultValue) {
      return !this.contains(key, 99) ? defaultValue : this.getLong(key);
   }

   default float getFloatOrDefault(String key, float defaultValue) {
      return !this.contains(key, 5) ? defaultValue : this.getFloat(key);
   }

   default double getDoubleOrDefault(String key, double defaultValue) {
      return !this.contains(key, 6) ? defaultValue : this.getDouble(key);
   }

   default String getStringOrDefault(String key, String defaultValue) {
      return !this.contains(key, 8) ? defaultValue : this.getString(key);
   }

   default byte[] getByteArrayOrDefault(String key, byte[] defaultValue) {
      return !this.contains(key, 7) ? defaultValue : this.getByteArray(key);
   }

   default int[] getIntArrayOrDefault(String key, int[] defaultValue) {
      return !this.contains(key, 11) ? defaultValue : this.getIntArray(key);
   }

   default long[] getLongArrayOrDefault(String key, long[] defaultValue) {
      return !this.contains(key, 12) ? defaultValue : this.getLongArray(key);
   }

   default CompoundData getCompoundOrDefault(String key, CompoundData defaultValue) {
      return !this.contains(key, 10) ? defaultValue : this.getCompound(key);
   }

   default ListData getListOrDefault(String key, int containedType, ListData defaultValue) {
      Optional<BaseData> dataOpt = this.getData(key);
      if (!dataOpt.isPresent()) {
         return defaultValue;
      }

      BaseData data = dataOpt.get();
      if (data.getType() != 9) {
         return defaultValue;
      }

      ListData list = (ListData)data;
      return list.getContainedType() != containedType ? defaultValue : list;
   }
}
