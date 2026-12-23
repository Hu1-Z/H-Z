package net.mehvahdjukaar.moonlight.api.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public interface IDirectionalStickyBlock {
   boolean canStickTo(BlockState var1, Direction var2, BlockState var3);

   default boolean isEverSticky(BlockState state) {
      return true;
   }
}
