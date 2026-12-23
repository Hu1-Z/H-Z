package com.yuushya.block;

import com.yuushya.block.blockstate.PositionHorizonState;
import com.yuushya.block.blockstate.YuushyaBlockStates;
import com.yuushya.utils.YuushyaUtils;
import java.util.List;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class LineBlock extends AbstractYuushyaBlockType {
   @Override
   public List<Property<?>> getBlockStateProperty() {
      return List.of(BlockStateProperties.HORIZONTAL_FACING, YuushyaBlockStates.POS_HORIZON);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
      BlockState res = blockPlaceContext.getClickedFace().getAxis() == Axis.Y
         ? (BlockState)this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getHorizontalDirection())
         : (BlockState)this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getClickedFace().getOpposite());
      return (BlockState)res.setValue(
         YuushyaBlockStates.POS_HORIZON,
         getPositionOfFace(res, blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos(), YuushyaBlockFactory::isTheSameFacing)
      );
   }

   @Override
   public BlockState updateShape(
      BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2
   ) {
      return (BlockState)blockState.setValue(
         YuushyaBlockStates.POS_HORIZON, getPositionOfFace(blockState, levelAccessor, blockPos, YuushyaBlockFactory::isTheSameFacing)
      );
   }

   public static PositionHorizonState getPositionOfFace(BlockState state, LevelAccessor worldIn, BlockPos pos, BiPredicate<BlockState, BlockState> connected) {
      Direction facingDirection = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
      switch (facingDirection.getAxis()) {
         case X:
            BlockState nblockstate = YuushyaUtils.getBlockState(worldIn.getBlockState(pos.north()), worldIn, pos.north());
            BlockState sblockstate = YuushyaUtils.getBlockState(worldIn.getBlockState(pos.south()), worldIn, pos.south());
            boolean nConnected = YuushyaBlockFactory.isTheSameBlock(nblockstate, state) && connected.test(nblockstate, state);
            boolean sConnected = YuushyaBlockFactory.isTheSameBlock(sblockstate, state) && connected.test(sblockstate, state);
            if (nConnected && sConnected) {
               return PositionHorizonState.MIDDLE;
            }

            switch (facingDirection) {
               case WEST:
                  if (nConnected) {
                     return PositionHorizonState.LEFT;
                  }

                  if (sConnected) {
                     return PositionHorizonState.RIGHT;
                  }

                  return PositionHorizonState.NONE;
               case EAST:
                  if (nConnected) {
                     return PositionHorizonState.RIGHT;
                  }

                  if (sConnected) {
                     return PositionHorizonState.LEFT;
                  }

                  return PositionHorizonState.NONE;
               default:
                  return PositionHorizonState.NONE;
            }
         case Z:
            BlockState wblockstate = YuushyaUtils.getBlockState(worldIn.getBlockState(pos.west()), worldIn, pos.west());
            BlockState eblockstate = YuushyaUtils.getBlockState(worldIn.getBlockState(pos.east()), worldIn, pos.east());
            boolean wConnected = YuushyaBlockFactory.isTheSameBlock(wblockstate, state) && connected.test(wblockstate, state);
            boolean eConnected = YuushyaBlockFactory.isTheSameBlock(eblockstate, state) && connected.test(eblockstate, state);
            if (wConnected && eConnected) {
               return PositionHorizonState.MIDDLE;
            }

            switch (facingDirection) {
               case NORTH:
                  if (wConnected) {
                     return PositionHorizonState.RIGHT;
                  }

                  if (eConnected) {
                     return PositionHorizonState.LEFT;
                  }
                  break;
               case SOUTH:
                  if (wConnected) {
                     return PositionHorizonState.LEFT;
                  }

                  if (eConnected) {
                     return PositionHorizonState.RIGHT;
                  }
            }
      }

      return PositionHorizonState.NONE;
   }
}
