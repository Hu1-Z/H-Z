package fi.dy.masa.litematica.schematic.container;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.state.BlockState;

public interface ILitematicaBlockStatePalette {
   int idFor(BlockState var1);

   @Nullable
   BlockState getBlockState(int var1);

   int getPaletteSize();

   void readFromNBT(ListTag var1);

   ListTag writeToNBT();

   boolean setMapping(List<BlockState> var1);
}
