package com.yuushya.block;

import com.yuushya.block.blockstate.YuushyaBlockStates;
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

public class PoleLineBlock extends AbstractYuushyaBlockType {
   @Override
   public List<Property<?>> getBlockStateProperty() {
      return List.of(BlockStateProperties.HORIZONTAL_FACING, YuushyaBlockStates.POS_HORIZON, YuushyaBlockStates.YPOS);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
      BlockState res = blockPlaceContext.getClickedFace().getAxis() == Axis.Y
         ? (BlockState)this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getHorizontalDirection())
         : (BlockState)this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getClickedFace().getOpposite());
      return (BlockState)((BlockState)res.setValue(
            YuushyaBlockStates.POS_HORIZON,
            LineBlock.getPositionOfFace(res, blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos(), YuushyaBlockFactory::isTheSameFacing)
         ))
         .setValue(YuushyaBlockStates.YPOS, PoleBlock.getPositionOfPole(res, blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos()));
   }

   @Override
   public BlockState updateShape(
      BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2
   ) {
      return (BlockState)((BlockState)blockState.setValue(
            YuushyaBlockStates.POS_HORIZON, LineBlock.getPositionOfFace(blockState, levelAccessor, blockPos, YuushyaBlockFactory::isTheSameFacing)
         ))
         .setValue(YuushyaBlockStates.YPOS, PoleBlock.getPositionOfPole(blockState, levelAccessor, blockPos));
   }
}
