package fi.dy.masa.malilib.util;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.Vec3;

@Deprecated
public class NBTUtils {
   public static CompoundTag createBlockPosTag(Vec3i pos) {
      return writeBlockPosToTag(pos, new CompoundTag());
   }

   public static CompoundTag writeBlockPosToTag(Vec3i pos, @Nonnull CompoundTag tag) {
      tag.putInt("x", pos.getX());
      tag.putInt("y", pos.getY());
      tag.putInt("z", pos.getZ());
      return tag;
   }

   @Nullable
   public static BlockPos readBlockPos(@Nullable CompoundTag tag) {
      return tag != null && tag.contains("x", 3) && tag.contains("y", 3) && tag.contains("z", 3)
         ? new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"))
         : null;
   }

   @Nullable
   public static BlockPos readBlockPosFromIntArray(@Nonnull CompoundTag nbt, String key) {
      if (nbt.contains(key, 11)) {
         int[] array = nbt.getIntArray(key);
         return new BlockPos(array[0], array[1], array[2]);
      } else {
         return null;
      }
   }

   public static CompoundTag writeBlockPosToNbtIntArray(BlockPos pos, String key) {
      CompoundTag nbt = new CompoundTag();
      int[] array = new int[]{pos.getX(), pos.getY(), pos.getZ()};
      nbt.putIntArray(key, array);
      return nbt;
   }

   public static CompoundTag writeVec3dToTag(Vec3 vec, @Nonnull CompoundTag tag) {
      tag.putDouble("dx", vec.x);
      tag.putDouble("dy", vec.y);
      tag.putDouble("dz", vec.z);
      return tag;
   }

   public static CompoundTag writeEntityPositionToTag(Vec3 pos, @Nonnull CompoundTag tag) {
      ListTag posList = new ListTag();
      posList.add(DoubleTag.valueOf(pos.x));
      posList.add(DoubleTag.valueOf(pos.y));
      posList.add(DoubleTag.valueOf(pos.z));
      tag.put("Pos", posList);
      return tag;
   }

   @Nullable
   public static Vec3 readVec3d(@Nullable CompoundTag tag) {
      return tag != null && tag.contains("dx", 6) && tag.contains("dy", 6) && tag.contains("dz", 6)
         ? new Vec3(tag.getDouble("dx"), tag.getDouble("dy"), tag.getDouble("dz"))
         : null;
   }

   @Nullable
   public static Vec3 readEntityPositionFromTag(@Nullable CompoundTag tag) {
      if (tag != null && tag.contains("Pos", 9)) {
         ListTag tagList = tag.getList("Pos", 6);
         if (tagList.getElementType() == 6 && tagList.size() == 3) {
            return new Vec3(tagList.getDouble(0), tagList.getDouble(1), tagList.getDouble(2));
         }
      }

      return null;
   }

   @Nullable
   public static BlockPos readAttachedPosFromTag(@Nonnull CompoundTag tag) {
      return tag.contains("TileX", 3) && tag.contains("TileY", 3) && tag.contains("TileZ", 3)
         ? new BlockPos(tag.getInt("TileX"), tag.getInt("TileY"), tag.getInt("TileZ"))
         : null;
   }

   public static CompoundTag writeAttachedPosToTag(BlockPos pos, @Nonnull CompoundTag tag) {
      tag.putInt("TileX", pos.getX());
      tag.putInt("TileY", pos.getY());
      tag.putInt("TileZ", pos.getZ());
      return tag;
   }
}
