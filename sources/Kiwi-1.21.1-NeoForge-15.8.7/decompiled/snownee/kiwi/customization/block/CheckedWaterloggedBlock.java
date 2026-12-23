package snownee.kiwi.customization.block;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public interface CheckedWaterloggedBlock extends SimpleWaterloggedBlock {
   default boolean canPlaceLiquid(@Nullable Player player, BlockGetter pLevel, BlockPos pPos, BlockState pState, Fluid pFluid) {
      return pState.hasProperty(BlockStateProperties.WATERLOGGED) && super.canPlaceLiquid(player, pLevel, pPos, pState, pFluid);
   }

   default boolean placeLiquid(LevelAccessor pLevel, BlockPos pPos, BlockState pState, FluidState pFluidState) {
      return pState.hasProperty(BlockStateProperties.WATERLOGGED) && super.placeLiquid(pLevel, pPos, pState, pFluidState);
   }

   default ItemStack pickupBlock(@Nullable Player player, LevelAccessor pLevel, BlockPos pPos, BlockState pState) {
      return !pState.hasProperty(BlockStateProperties.WATERLOGGED) ? ItemStack.EMPTY : super.pickupBlock(player, pLevel, pPos, pState);
   }
}
