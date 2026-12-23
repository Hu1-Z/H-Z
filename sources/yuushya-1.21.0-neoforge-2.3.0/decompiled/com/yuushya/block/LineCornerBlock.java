package com.yuushya.block;

import com.yuushya.block.blockstate.PositionHorizonState;
import com.yuushya.block.blockstate.ShapeState;
import com.yuushya.block.blockstate.YuushyaBlockStates;
import com.yuushya.utils.YuushyaUtils;
import java.util.List;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class LineCornerBlock extends AbstractYuushyaBlockType {
   @Override
   public List<Property<?>> getBlockStateProperty() {
      return List.of(BlockStateProperties.HORIZONTAL_FACING, YuushyaBlockStates.POS_HORIZON, YuushyaBlockStates.SHAPE);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
      BlockState res = blockPlaceContext.getClickedFace().getAxis() == Axis.Y
         ? (BlockState)this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getHorizontalDirection())
         : (BlockState)this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getClickedFace().getOpposite());
      return (BlockState)((BlockState)res.setValue(
            YuushyaBlockStates.POS_HORIZON,
            getPositionOfFaceWithCorner(res, blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos(), LineCornerBlock::isConnected)
         ))
         .setValue(YuushyaBlockStates.SHAPE, getLineShape(res, blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos()));
   }

   @Override
   public BlockState updateShape(
      BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2
   ) {
      BlockState res = (BlockState)blockState.setValue(
         YuushyaBlockStates.POS_HORIZON, getPositionOfFaceWithCorner(blockState, levelAccessor, blockPos, LineCornerBlock::isConnected)
      );
      return direction.getAxis().isHorizontal() ? (BlockState)res.setValue(YuushyaBlockStates.SHAPE, getLineShape(res, levelAccessor, blockPos)) : res;
   }

   public static PositionHorizonState getPositionOfFaceWithCorner(
      BlockState state, LevelAccessor worldIn, BlockPos pos, BiPredicate<BlockState, BlockState> connected
   ) {
      Direction facingDirection = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
      PositionHorizonState positionHorizonState = LineBlock.getPositionOfFace(state, worldIn, pos, connected);
      if (positionHorizonState != PositionHorizonState.NONE) {
         return positionHorizonState;
      }

      BlockState facingBlock = YuushyaUtils.getBlockState(worldIn.getBlockState(pos.relative(facingDirection)), worldIn, pos.relative(facingDirection));
      if (YuushyaBlockFactory.isTheSameBlock(state, facingBlock)) {
         Direction direction2 = (Direction)facingBlock.getValue(BlockStateProperties.HORIZONTAL_FACING);
         if (direction2 == facingDirection.getClockWise()) {
            return PositionHorizonState.LEFT;
         }

         if (direction2 == facingDirection.getCounterClockWise()) {
            return PositionHorizonState.RIGHT;
         }
      }

      BlockState backBlock = YuushyaUtils.getBlockState(
         worldIn.getBlockState(pos.relative(facingDirection.getOpposite())), worldIn, pos.relative(facingDirection.getOpposite())
      );
      if (YuushyaBlockFactory.isTheSameBlock(state, backBlock)) {
         Direction direction2 = (Direction)backBlock.getValue(BlockStateProperties.HORIZONTAL_FACING);
         if (direction2 == facingDirection.getClockWise()) {
            return PositionHorizonState.RIGHT;
         }

         if (direction2 == facingDirection.getCounterClockWise()) {
            return PositionHorizonState.LEFT;
         }
      }

      return PositionHorizonState.NONE;
   }

   public static ShapeState getLineShape(BlockState state, LevelAccessor level, BlockPos pos) {
      Direction facingDirection = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
      BlockState facingBlock = YuushyaUtils.getBlockState(level.getBlockState(pos.relative(facingDirection)), level, pos.relative(facingDirection));
      if (YuushyaBlockFactory.isTheSameBlock(state, facingBlock)) {
         Direction direction2 = (Direction)facingBlock.getValue(BlockStateProperties.HORIZONTAL_FACING);
         if (direction2.getAxis() != ((Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING)).getAxis()
            && canTakeShape(state, level, pos, direction2.getOpposite())) {
            return ShapeState.OUTER;
         }
      }

      BlockState backBlock = YuushyaUtils.getBlockState(
         level.getBlockState(pos.relative(facingDirection.getOpposite())), level, pos.relative(facingDirection.getOpposite())
      );
      if (YuushyaBlockFactory.isTheSameBlock(state, backBlock)) {
         Direction direction3 = (Direction)backBlock.getValue(BlockStateProperties.HORIZONTAL_FACING);
         if (direction3.getAxis() != ((Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING)).getAxis()
            && canTakeShape(state, level, pos, direction3)) {
            return ShapeState.INNER;
         }
      }

      return ShapeState.STRAIGHT;
   }

   private static boolean canTakeShape(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
      BlockState blockState = level.getBlockState(pos.relative(face));
      return !YuushyaBlockFactory.isTheSameBlock(blockState, state)
         || blockState.getValue(BlockStateProperties.HORIZONTAL_FACING) != state.getValue(BlockStateProperties.HORIZONTAL_FACING);
   }

   public static boolean isConnected(BlockState state1, BlockState curState) {
      return YuushyaBlockFactory.isTheSameFacing(state1, curState)
         || state1.getValue(YuushyaBlockStates.SHAPE) != ShapeState.STRAIGHT
            && ((Direction)state1.getValue(BlockStateProperties.HORIZONTAL_FACING)).getOpposite() != curState.getValue(BlockStateProperties.HORIZONTAL_FACING);
   }
}
