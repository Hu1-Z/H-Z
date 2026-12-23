package fi.dy.masa.litematica.util;

import fi.dy.masa.litematica.Litematica;
import java.io.File;
import java.io.FileInputStream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.phys.Vec3;

@Deprecated(forRemoval = true)
public class NbtUtils {
   @Nullable
   public static BlockPos readBlockPosFromArrayTag(CompoundTag tag, String tagName) {
      if (tag.contains(tagName, 11)) {
         int[] pos = tag.getIntArray("Pos");
         if (pos.length == 3) {
            return new BlockPos(pos[0], pos[1], pos[2]);
         }
      }

      return null;
   }

   @Nullable
   public static Vec3 readVec3dFromListTag(@Nullable CompoundTag tag) {
      return readVec3dFromListTag(tag, "Pos");
   }

   @Nullable
   public static Vec3 readVec3dFromListTag(@Nullable CompoundTag tag, String tagName) {
      if (tag != null && tag.contains(tagName, 9)) {
         ListTag tagList = tag.getList(tagName, 6);
         if (tagList.getElementType() == 6 && tagList.size() == 3) {
            return new Vec3(tagList.getDouble(0), tagList.getDouble(1), tagList.getDouble(2));
         }
      }

      return null;
   }

   @Nullable
   public static Vec3i readVec3iFromIntArray(@Nullable CompoundTag tag, String tagName) {
      if (tag != null && tag.contains(tagName, 11)) {
         int[] arr = tag.getIntArray(tagName);
         if (arr != null && arr.length == 3) {
            return new Vec3i(arr[0], arr[1], arr[2]);
         }
      }

      return null;
   }

   @Nullable
   public static CompoundTag readNbtFromFile(File file) {
      if (file.exists() && file.canRead()) {
         FileInputStream is;
         try {
            is = new FileInputStream(file);
         } catch (Exception e) {
            Litematica.LOGGER.warn("Failed to read NBT data from file '{}' (failed to create the input stream)", file.getAbsolutePath());
            return null;
         }

         CompoundTag nbt = null;
         if (is != null) {
            try {
               nbt = NbtIo.readCompressed(is, NbtAccounter.unlimitedHeap());
            } catch (Exception e) {
               try {
                  is.close();
                  is = new FileInputStream(file);
                  nbt = NbtIo.read(file.toPath());
               } catch (Exception var6) {
               }
            }

            try {
               is.close();
            } catch (Exception var5) {
            }
         }

         if (nbt == null) {
            Litematica.LOGGER.warn("Failed to read NBT data from file '{}'", file.getAbsolutePath());
         }

         return nbt;
      } else {
         return null;
      }
   }
}
