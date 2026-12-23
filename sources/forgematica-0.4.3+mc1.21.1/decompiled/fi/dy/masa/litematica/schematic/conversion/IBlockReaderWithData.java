package fi.dy.masa.litematica.schematic.conversion;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.BlockGetter;

public interface IBlockReaderWithData extends BlockGetter {
   @Nullable
   CompoundTag getBlockEntityData(BlockPos var1);

   default int getHeight() {
      return 384;
   }

   default int getMinBuildHeight() {
      return -64;
   }
}
