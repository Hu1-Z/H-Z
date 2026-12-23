package snownee.snow.convert;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public interface BlockConverter {
   boolean takeIn(BlockState var1);

   default boolean accept(BlockState blockState) {
      return true;
   }

   BlockState convert(LevelAccessor var1, BlockPos var2, BlockState var3, int var4);

   default boolean acceptAir() {
      return false;
   }
}
