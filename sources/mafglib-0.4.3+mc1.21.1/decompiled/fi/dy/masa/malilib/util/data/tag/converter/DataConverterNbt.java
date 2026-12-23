package fi.dy.masa.malilib.util.data.tag.converter;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.util.data.tag.BaseData;
import fi.dy.masa.malilib.util.data.tag.ByteArrayData;
import fi.dy.masa.malilib.util.data.tag.ByteData;
import fi.dy.masa.malilib.util.data.tag.CompoundData;
import fi.dy.masa.malilib.util.data.tag.DoubleData;
import fi.dy.masa.malilib.util.data.tag.EmptyData;
import fi.dy.masa.malilib.util.data.tag.FloatData;
import fi.dy.masa.malilib.util.data.tag.IntArrayData;
import fi.dy.masa.malilib.util.data.tag.IntData;
import fi.dy.masa.malilib.util.data.tag.ListData;
import fi.dy.masa.malilib.util.data.tag.LongArrayData;
import fi.dy.masa.malilib.util.data.tag.LongData;
import fi.dy.masa.malilib.util.data.tag.ShortData;
import fi.dy.masa.malilib.util.data.tag.StringData;
import javax.annotation.Nullable;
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
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class DataConverterNbt {
   @Nullable
   public static BaseData fromVanillaNbt(Tag vanillaTag) {
      switch (vanillaTag.getId()) {
         case 1:
            return new ByteData(((ByteTag)vanillaTag).getAsByte());
         case 2:
            return new ShortData(((ShortTag)vanillaTag).getAsShort());
         case 3:
            return new IntData(((IntTag)vanillaTag).getAsInt());
         case 4:
            return new LongData(((LongTag)vanillaTag).getAsLong());
         case 5:
            return new FloatData(((FloatTag)vanillaTag).getAsFloat());
         case 6:
            return new DoubleData(((DoubleTag)vanillaTag).getAsDouble());
         case 7:
            return new ByteArrayData(((ByteArrayTag)vanillaTag).getAsByteArray());
         case 8:
            return new StringData(((StringTag)vanillaTag).getAsString());
         case 9:
            return fromVanillaList((ListTag)vanillaTag);
         case 10:
            return fromVanillaCompound((CompoundTag)vanillaTag);
         case 11:
            return new IntArrayData(((IntArrayTag)vanillaTag).getAsIntArray());
         case 12:
            return new LongArrayData(((LongArrayTag)vanillaTag).getAsLongArray());
         default:
            return EmptyData.INSTANCE;
      }
   }

   public static ListData fromVanillaList(ListTag vanillaList) {
      ListData list = new ListData();
      if (vanillaList != null && !vanillaList.isEmpty()) {
         for (int index = 0; index < vanillaList.size(); index++) {
            Tag entry = vanillaList.get(index);
            if (entry != null) {
               if (entry.getId() == 0) {
                  MaLiLib.LOGGER.warn("DataConverterNbt.fromVanillaList: Got TAG_End in a list at index {}", index);
                  return list;
               }

               BaseData convertedTag = fromVanillaNbt(entry);
               if (convertedTag != null) {
                  list.add(convertedTag);
               }
            }
         }

         return list;
      } else {
         return list;
      }
   }

   public static CompoundData fromVanillaCompound(CompoundTag vanillaCompound) {
      CompoundData data = new CompoundData();
      if (vanillaCompound != null && !vanillaCompound.isEmpty()) {
         for (String key : vanillaCompound.getAllKeys()) {
            Tag ele = vanillaCompound.get(key);
            if (ele != null) {
               BaseData convertedTag = fromVanillaNbt(ele);
               if (convertedTag != null) {
                  data = data.put(key, convertedTag);
               }
            }
         }

         return data;
      } else {
         return data;
      }
   }

   @Nullable
   public static Tag toVanillaNbt(BaseData data) {
      switch (data.getType()) {
         case 1:
            return ByteTag.valueOf(((ByteData)data).value);
         case 2:
            return ShortTag.valueOf(((ShortData)data).value);
         case 3:
            return IntTag.valueOf(((IntData)data).value);
         case 4:
            return LongTag.valueOf(((LongData)data).value);
         case 5:
            return FloatTag.valueOf(((FloatData)data).value);
         case 6:
            return DoubleTag.valueOf(((DoubleData)data).value);
         case 7:
            return new ByteArrayTag(((ByteArrayData)data).value);
         case 8:
            return StringTag.valueOf(((StringData)data).value);
         case 9:
            return toVanillaList((ListData)data);
         case 10:
            return toVanillaCompound((CompoundData)data);
         case 11:
            return new IntArrayTag(((IntArrayData)data).value);
         case 12:
            return new LongArrayTag(((LongArrayData)data).value);
         default:
            return EndTag.INSTANCE;
      }
   }

   public static ListTag toVanillaList(ListData listData) {
      ListTag list = new ListTag();
      if (listData != null && !listData.isEmpty()) {
         for (int index = 0; index < listData.size(); index++) {
            BaseData entry = listData.get(index);
            if (entry != null) {
               if (entry.getType() == 0) {
                  MaLiLib.LOGGER.warn("DataConverterNbt.toVanillaList: Got TAG_End in a list at index {}", index);
                  return list;
               }

               Tag convertedTag = toVanillaNbt(entry);
               if (convertedTag != null) {
                  list.add(convertedTag);
               }
            }
         }

         return list;
      } else {
         return list;
      }
   }

   public static CompoundTag toVanillaCompound(CompoundData compoundData) {
      CompoundTag tag = new CompoundTag();

      for (String key : compoundData.getKeys()) {
         BaseData data = compoundData.getData(key).orElse(null);
         if (data != null) {
            Tag convertedTag = toVanillaNbt(data);
            if (convertedTag == null) {
               MaLiLib.LOGGER.warn("DataConverterNbt.toVanillaCompound:B: Got a null tag in a compound with key {}", key);
            } else {
               tag.put(key, convertedTag);
            }
         }
      }

      return tag;
   }
}
