package com.yuushya.block;

import com.yuushya.block.blockstate.PositionVerticalState;
import com.yuushya.block.blockstate.YuushyaBlockStates;
import com.yuushya.utils.YuushyaUtils;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class PoleBlock extends AbstractYuushyaBlockType {
   @Override
   public List<Property<?>> getBlockStateProperty() {
      return List.of(BlockStateProperties.HORIZONTAL_FACING, YuushyaBlockStates.POS_VERTICAL);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
      return blockPlaceContext.getClickedFace().getAxis() == Axis.Y
         ? (BlockState)this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getHorizontalDirection())
         : (BlockState)this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getClickedFace().getOpposite());
   }

   @Override
   public BlockState updateShape(
      BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2
   ) {
      return (BlockState)blockState.setValue(YuushyaBlockStates.POS_VERTICAL, getPositionOfPole(blockState, levelAccessor, blockPos));
   }

   public static PositionVerticalState getPositionOfPole(BlockState stateIn, LevelAccessor worldIn, BlockPos currentPos) {
      BlockState posUp = YuushyaUtils.getBlockState(worldIn.getBlockState(currentPos.above()), worldIn, currentPos.above());
      BlockState posDown = YuushyaUtils.getBlockState(worldIn.getBlockState(currentPos.below()), worldIn, currentPos.below());
      if (YuushyaBlockFactory.isTheSameBlock(posUp, stateIn) && YuushyaBlockFactory.isTheSameFacing(posUp, stateIn)) {
         return YuushyaBlockFactory.isTheSameBlock(posDown, stateIn) && YuushyaBlockFactory.isTheSameFacing(posDown, stateIn)
            ? PositionVerticalState.MIDDLE
            : PositionVerticalState.BOTTOM;
      } else {
         return YuushyaBlockFactory.isTheSameBlock(posDown, stateIn) && YuushyaBlockFactory.isTheSameFacing(posDown, stateIn)
            ? PositionVerticalState.TOP
            : PositionVerticalState.NONE;
      }
   }
}
