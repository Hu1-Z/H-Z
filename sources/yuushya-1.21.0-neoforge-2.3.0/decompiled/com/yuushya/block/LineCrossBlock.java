package com.yuushya.block;

import com.yuushya.block.blockstate.ConnectedHorizonState;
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

public class LineCrossBlock extends AbstractYuushyaBlockType {
   @Override
   public List<Property<?>> getBlockStateProperty() {
      return List.of(BlockStateProperties.HORIZONTAL_FACING, YuushyaBlockStates.POS_HORIZON, YuushyaBlockStates.FRONT, YuushyaBlockStates.BACK);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
      BlockState res = blockPlaceContext.getClickedFace().getAxis() == Axis.Y
         ? (BlockState)this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getHorizontalDirection())
         : (BlockState)this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getClickedFace().getOpposite());
      return (BlockState)((BlockState)((BlockState)res.setValue(
               YuushyaBlockStates.POS_HORIZON,
               LineBlock.getPositionOfFace(res, blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos(), LineCrossBlock::isConnected)
            ))
            .setValue(YuushyaBlockStates.FRONT, getFrontState(res, blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos())))
         .setValue(YuushyaBlockStates.BACK, getBackState(res, blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos()));
   }

   @Override
   public BlockState updateShape(
      BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2
   ) {
      BlockState res = (BlockState)blockState.setValue(
         YuushyaBlockStates.POS_HORIZON, LineBlock.getPositionOfFace(blockState, levelAccessor, blockPos, LineCrossBlock::isConnected)
      );
      return direction.getAxis().isHorizontal()
         ? (BlockState)((BlockState)res.setValue(YuushyaBlockStates.FRONT, getFrontState(res, levelAccessor, blockPos)))
            .setValue(YuushyaBlockStates.BACK, getBackState(res, levelAccessor, blockPos))
         : res;
   }

   public static ConnectedHorizonState getFrontState(BlockState state, LevelAccessor level, BlockPos pos) {
      Direction facingDirection = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
      BlockState facingBlock = level.getBlockState(pos.relative(facingDirection));
      if (YuushyaBlockFactory.isTheSameBlock(state, facingBlock)) {
         Direction direction = (Direction)facingBlock.getValue(BlockStateProperties.HORIZONTAL_FACING);
         if (facingDirection == direction.getClockWise()) {
            return ConnectedHorizonState.LEFT;
         }

         if (facingDirection == direction.getCounterClockWise()) {
            return ConnectedHorizonState.RIGHT;
         }
      }

      return ConnectedHorizonState.NONE;
   }

   public static ConnectedHorizonState getBackState(BlockState state, LevelAccessor level, BlockPos pos) {
      Direction facingDirection = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
      BlockState backBlock = YuushyaUtils.getBlockState(
         level.getBlockState(pos.relative(facingDirection.getOpposite())), level, pos.relative(facingDirection.getOpposite())
      );
      if (YuushyaBlockFactory.isTheSameBlock(state, backBlock)) {
         Direction direction = (Direction)backBlock.getValue(BlockStateProperties.HORIZONTAL_FACING);
         if (facingDirection == direction.getClockWise()) {
            return ConnectedHorizonState.LEFT;
         }

         if (facingDirection == direction.getCounterClockWise()) {
            return ConnectedHorizonState.RIGHT;
         }
      }

      return ConnectedHorizonState.NONE;
   }

   public static boolean isConnected(BlockState state1, BlockState curState) {
      return YuushyaBlockFactory.isTheSameFacing(state1, curState) || YuushyaBlockFactory.isPerpendicular(state1, curState);
   }
}
