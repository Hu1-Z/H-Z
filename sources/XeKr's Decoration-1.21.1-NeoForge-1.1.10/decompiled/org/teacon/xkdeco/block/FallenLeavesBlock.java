package org.teacon.xkdeco.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.jetbrains.annotations.NotNull;
import snownee.kiwi.customization.block.StringProperty;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public final class FallenLeavesBlock extends Block {
   private static final StringProperty HALF = XKDStateProperties.HALF;

   public FallenLeavesBlock(Properties properties) {
      super(properties);
   }

   public BlockState updateShape(BlockState pState, Direction pDirection, BlockState pNeighborState, LevelAccessor pLevel, BlockPos pPos, BlockPos pNeighborPos) {
      if (pDirection == Direction.DOWN) {
         pState = (BlockState)pState.setValue(HALF, isBottomSlab(pNeighborState) ? "lower" : "upper");
      }

      return pState;
   }

   @NotNull
   public BlockState getStateForPlacement(BlockPlaceContext pContext) {
      BlockState blockState = pContext.getLevel().getBlockState(pContext.getClickedPos().below());
      return (BlockState)this.defaultBlockState().setValue(HALF, isBottomSlab(blockState) ? "lower" : "upper");
   }

   private static boolean isBottomSlab(BlockState state) {
      return state.is(BlockTags.SLABS) && state.hasProperty(SlabBlock.TYPE) && state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM;
   }
}
