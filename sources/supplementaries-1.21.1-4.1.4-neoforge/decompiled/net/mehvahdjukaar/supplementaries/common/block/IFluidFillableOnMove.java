package net.mehvahdjukaar.supplementaries.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public interface IFluidFillableOnMove {
   BlockState getStateWhenMovedIntoFluid(BlockState var1, FluidState var2, Level var3, BlockPos var4);

   default void onMovedIntoFluid(Level level, BlockPos destPos, BlockState placedState, FluidState fluid) {
   }
}
