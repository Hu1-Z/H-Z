package fi.dy.masa.malilib.util.data.tag.util;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.DataResult.Error;
import com.mojang.serialization.DataResult.Success;
import fi.dy.masa.malilib.util.data.tag.BaseData;
import fi.dy.masa.malilib.util.data.tag.CompoundData;
import fi.dy.masa.malilib.util.data.tag.DataView;
import fi.dy.masa.malilib.util.data.tag.DoubleData;
import fi.dy.masa.malilib.util.data.tag.IntData;
import fi.dy.masa.malilib.util.data.tag.ListData;
import fi.dy.masa.malilib.util.data.tag.converter.DataConverterNbt;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.phys.Vec3;

public class DataTypeUtils {
   @Nullable
   public static UUID readUuidFromLongs(DataView tag) {
      return readUuidFromLongs(tag, "UUIDM", "UUIDL");
   }

   @Nullable
   public static UUID readUuidFromLongs(DataView tag, String keyM, String keyL) {
      return tag.contains(keyM, 4) && tag.contains(keyL, 4) ? new UUID(tag.getLong(keyM), tag.getLong(keyL)) : null;
   }

   public static void writeUuidToLongs(CompoundData tag, UUID uuid) {
      writeUuidToLongs(tag, uuid, "UUIDM", "UUIDL");
   }

   public static void writeUuidToLongs(CompoundData tag, UUID uuid, String keyM, String keyL) {
      tag.putLong(keyM, uuid.getMostSignificantBits());
      tag.putLong(keyL, uuid.getLeastSignificantBits());
   }

   @Nullable
   public static UUID getUUIDCodec(@Nonnull CompoundData data) {
      return getUUIDCodec(data, "UUID");
   }

   @Nullable
   public static UUID getUUIDCodec(@Nonnull CompoundData data, String key) {
      return data.contains(key, 11) ? data.<UUID>getCodec(key, UUIDUtil.CODEC).orElse(null) : null;
   }

   public static CompoundData putUUIDCodec(@Nonnull CompoundData dataIn, @Nonnull UUID uuid, String key) {
      return dataIn.putCodec(key, UUIDUtil.CODEC, uuid);
   }

   public static CompoundData getOrCreateCompound(CompoundData tagIn, String tagName) {
      CompoundData tag;
      if (tagIn.contains(tagName, 10)) {
         tag = tagIn.getCompound(tagName);
      } else {
         tag = new CompoundData();
         tagIn.put(tagName, tag);
      }

      return tag;
   }

   public static <T> ListData asListTag(Collection<T> values, Function<T, BaseData> tagFactory) {
      ListData list = null;

      for (T val : values) {
         BaseData entry = tagFactory.apply(val);
         if (list == null) {
            list = new ListData();
         }

         list.add(entry);
      }

      return list;
   }

   @Nonnull
   public static CompoundData createBlockPos(@Nonnull BlockPos pos) {
      return writeBlockPos(pos, new CompoundData());
   }

   @Nonnull
   public static CompoundData createBlockPosTag(@Nonnull Vec3i pos) {
      return putVec3i(new CompoundData(), pos);
   }

   public static CompoundData createVec3iTag(Vec3i pos) {
      return putVec3i(new CompoundData(), pos);
   }

   @Nonnull
   public static CompoundData createVec3iToArrayTag(@Nonnull Vec3i pos, String tagName) {
      return writeVec3iToArrayTag(new CompoundData(), tagName, pos);
   }

   @Nonnull
   public static CompoundData createEntityPosition(@Nonnull Vec3 pos) {
      return createEntityPositionToTag(pos);
   }

   @Nonnull
   public static CompoundData createEntityPositionToTag(@Nonnull Vec3 pos) {
      return writeVec3dToListTag(new CompoundData(), "Pos", pos);
   }

   public static CompoundData putVec3i(CompoundData tag, Vec3i pos) {
      tag.putInt("x", pos.getX());
      tag.putInt("y", pos.getY());
      tag.putInt("z", pos.getZ());
      return tag;
   }

   @Nonnull
   public static CompoundData putVec3iCodec(@Nonnull CompoundData tag, @Nonnull Vec3i pos, String key) {
      tag.putCodec(key, Vec3i.CODEC, pos);
      return tag;
   }

   @Nonnull
   public static CompoundData putVec3dCodec(@Nonnull CompoundData tag, @Nonnull Vec3 pos, String key) {
      tag.putCodec(key, Vec3.CODEC, pos);
      return tag;
   }

   @Nonnull
   public static CompoundData putPosCodec(@Nonnull CompoundData tag, @Nonnull BlockPos pos, String key) {
      tag.putCodec(key, BlockPos.CODEC, pos);
      return tag;
   }

   public static Vec3i getVec3iCodec(@Nonnull CompoundData tag, String key) {
      return tag.<Vec3i>getCodec(key, Vec3i.CODEC).orElse(Vec3i.ZERO);
   }

   public static Vec3 getVec3dCodec(@Nonnull CompoundData tag, String key) {
      return tag.<Vec3>getCodec(key, Vec3.CODEC).orElse(Vec3.ZERO);
   }

   public static BlockPos getPosCodec(@Nonnull CompoundData tag, String key) {
      return tag.<BlockPos>getCodec(key, BlockPos.CODEC).orElse(BlockPos.ZERO);
   }

   @Nonnull
   public static CompoundData writeBlockPosToTag(@Nonnull BlockPos pos, @Nonnull CompoundData tag) {
      return writeBlockPos(pos, tag);
   }

   @Nonnull
   public static CompoundData writeBlockPos(@Nonnull BlockPos pos, @Nonnull CompoundData tag) {
      tag.putInt("x", pos.getX());
      tag.putInt("y", pos.getY());
      tag.putInt("z", pos.getZ());
      return tag;
   }

   public static CompoundData writeVec3iToListTag(CompoundData tag, String tagName, Vec3i vec) {
      ListData list = new ListData();
      list.add(new IntData(vec.getX()));
      list.add(new IntData(vec.getY()));
      list.add(new IntData(vec.getZ()));
      tag.put(tagName, list);
      return tag;
   }

   public static CompoundData writeVec3iToArrayTag(CompoundData tag, String tagName, Vec3i vec) {
      int[] arr = new int[]{vec.getX(), vec.getY(), vec.getZ()};
      tag.putIntArray(tagName, arr);
      return tag;
   }

   public static Vec3i readVec3iOrDefault(DataView tag, String vecTagName, Vec3i defaultValue) {
      if (!tag.contains(vecTagName, 10)) {
         return defaultValue;
      }

      DataView vecTag = tag.getCompound(vecTagName);
      return vecTag.contains("x", 3) && vecTag.contains("y", 3) && vecTag.contains("z", 3)
         ? new Vec3i(vecTag.getInt("x"), vecTag.getInt("y"), vecTag.getInt("z"))
         : defaultValue;
   }

   @Nullable
   public static BlockPos readBlockPos(DataView tag) {
      return tag.contains("x", 3) && tag.contains("y", 3) && tag.contains("z", 3) ? new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z")) : null;
   }

   @Nullable
   public static BlockPos readBlockPosFromListTag(DataView tag, String tagName) {
      if (tag.containsList(tagName, 3)) {
         ListData list = tag.getList(tagName);
         if (list.size() == 3) {
            return new BlockPos(list.getIntAt(0), list.getIntAt(1), list.getIntAt(2));
         }
      }

      return null;
   }

   public static BlockPos readBlockPosFromListTagOrDefault(DataView tag, String tagName, BlockPos defaultValue) {
      BlockPos pos = readBlockPosFromListTag(tag, tagName);
      return pos != null ? pos : defaultValue;
   }

   @Nullable
   public static BlockPos readBlockPosFromArrayTag(DataView tag, String tagName) {
      if (tag.contains(tagName, 11)) {
         int[] pos = tag.getIntArray(tagName);
         if (pos.length == 3) {
            return new BlockPos(pos[0], pos[1], pos[2]);
         }
      }

      return null;
   }

   @Nullable
   public static Vec3i readVec3iFromIntArray(@Nonnull DataView nbt, String key) {
      return readVec3iFromIntArrayTag(nbt, key);
   }

   @Nullable
   public static Vec3i readVec3iFromIntArrayTag(@Nonnull DataView tag, String tagName) {
      if (tag.contains(tagName, 11)) {
         int[] pos = tag.getIntArray(tagName);
         if (pos.length == 3) {
            return new Vec3i(pos[0], pos[1], pos[2]);
         }
      }

      return null;
   }

   public static BlockPos readBlockPosFromArrayTagOrDefault(DataView tag, String tagName, BlockPos defaultValue) {
      BlockPos pos = readBlockPosFromArrayTag(tag, tagName);
      return pos != null ? pos : defaultValue;
   }

   public static CompoundData removeBlockPosFromTag(CompoundData tag) {
      tag.remove("x");
      tag.remove("y");
      tag.remove("z");
      return tag;
   }

   public static CompoundData writeVec3dToListTag(CompoundData tag, Vec3 pos) {
      return writeVec3dToListTag(tag, "Pos", pos);
   }

   public static CompoundData writeVec3dToListTag(CompoundData tag, String tagName, Vec3 pos) {
      return writeVec3dToListTag(tag, tagName, pos.x, pos.y, pos.z);
   }

   public static CompoundData writeVec3dToListTag(CompoundData tag, double x, double y, double z) {
      return writeVec3dToListTag(tag, "Pos", x, y, z);
   }

   public static CompoundData writeVec3dToListTag(CompoundData tag, String tagName, double x, double y, double z) {
      ListData list = new ListData();
      list.add(new DoubleData(x));
      list.add(new DoubleData(y));
      list.add(new DoubleData(z));
      tag.put(tagName, list);
      return tag;
   }

   @Nullable
   public static Vec3 readVec3d(DataView data) {
      return data.contains("dx", 6) && data.contains("dy", 6) && data.contains("dz", 6)
         ? new Vec3(data.getDouble("dx"), data.getDouble("dy"), data.getDouble("dz"))
         : null;
   }

   @Nullable
   public static Vec3 readVec3dFromListTag(DataView data) {
      return readVec3dFromListTag(data, "Pos");
   }

   @Nullable
   public static Vec3 readVec3dFromListTag(DataView data, String tagName) {
      if (data.containsList(tagName, 6)) {
         ListData list = data.getList(tagName);
         if (list.size() == 3) {
            return new Vec3(list.getDoubleAt(0), list.getDoubleAt(1), list.getDoubleAt(2));
         }
      }

      return null;
   }

   @Nullable
   public static BlockPos readAttachedPosFromTag(@Nonnull DataView tag) {
      return readPrefixedPosFromTag(tag, "Tile");
   }

   @Nonnull
   public static CompoundData writeAttachedPosToTag(@Nonnull BlockPos pos, @Nonnull CompoundData tag) {
      return writePrefixedPosToTag(pos, tag, "Tile");
   }

   @Nullable
   public static BlockPos readPrefixedPosFromTag(@Nonnull DataView tag, String pre) {
      return tag.contains(pre + "X", 3) && tag.contains(pre + "Y", 3) && tag.contains(pre + "Z", 3)
         ? new BlockPos(tag.getInt(pre + "X"), tag.getInt(pre + "Y"), tag.getInt(pre + "Z"))
         : null;
   }

   @Nonnull
   public static CompoundData writePrefixedPosToTag(@Nonnull BlockPos pos, @Nonnull CompoundData tag, String pre) {
      tag.putInt(pre + "X", pos.getX());
      tag.putInt(pre + "Y", pos.getY());
      tag.putInt(pre + "Z", pos.getZ());
      return tag;
   }

   public static Direction readDirectionFromTag(@Nonnull CompoundData tag, String key) {
      if (tag.contains(key, 3)) {
         return Direction.from3DDataValue(tag.getInt(key));
      } else {
         return tag.contains(key, 8) ? tag.<Direction>getCodec(key, Direction.CODEC).orElse(Direction.SOUTH) : Direction.SOUTH;
      }
   }

   public static CompoundData writeDirectionToTagAsInt(@Nonnull CompoundData tagIn, String key, Direction direction) {
      return tagIn.putInt(key, direction.get3DDataValue());
   }

   public static CompoundData writeDirectionToTagAsString(@Nonnull CompoundData tagIn, String key, Direction direction) {
      return tagIn.putCodec(key, Direction.CODEC, direction);
   }

   public static <T> Optional<T> readFlatMap(@Nonnull CompoundData data, MapCodec<T> mapCodec) {
      DynamicOps<Tag> ops = NbtOps.INSTANCE;
      CompoundTag nbt = DataConverterNbt.toVanillaCompound(data);

      return switch (ops.getMap(nbt).flatMap(map -> mapCodec.decode(ops, map))) {
         case Success<T> result -> Optional.of(result.value());
         case Error<T> error -> error.partialValue();
         default -> Optional.empty();
      };
   }

   public static <T> CompoundData writeFlatMap(MapCodec<T> mapCodec, T value) {
      DynamicOps<Tag> ops = NbtOps.INSTANCE;
      CompoundTag nbt = new CompoundTag();
      switch (mapCodec.encoder().encodeStart(ops, value)) {
         case Success<Tag> result:
            nbt.merge((CompoundTag)result.value());
            break;
         case Error<Tag> error:
            error.partialValue().ifPresent(partial -> nbt.merge((CompoundTag)partial));
            break;
         default:
            throw new MatchException(null, null);
      }

      return DataConverterNbt.fromVanillaCompound(nbt);
   }
}
