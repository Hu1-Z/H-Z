package com.yuushya.block;

import com.yuushya.block.blockstate.YuushyaBlockStates;
import com.yuushya.utils.YuushyaUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class CableBlock extends YuushyaBlockFactory.BlockWithClassType {
   public CableBlock(Properties properties, Integer tipLines, String classType) {
      super(properties, tipLines, classType);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, false));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> stateBuilder) {
      stateBuilder.add(
         new Property[]{BlockStateProperties.HORIZONTAL_FACING, YuushyaBlockStates.ISEND, YuushyaBlockStates.DISTANCE, BlockStateProperties.WATERLOGGED}
      );
   }

   public static BlockState updateDistanceFromPost(BlockState state, LevelAccessor world, BlockPos pos) {
      Direction direction = Direction.NORTH;
      int fromNW = 0;
      int fromSE = 0;
      Direction facingDirection = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
      switch (facingDirection.getAxis()) {
         case Z:
            BlockState nblockstate = YuushyaUtils.getBlockState(world.getBlockState(pos.north()), world, pos.north());
            BlockState sblockstate = YuushyaUtils.getBlockState(world.getBlockState(pos.south()), world, pos.south());
            Direction ndirection = nblockstate.getBlock() instanceof CableBlock
               ? (Direction)nblockstate.getValue(BlockStateProperties.HORIZONTAL_FACING)
               : (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            Direction sdirection = sblockstate.getBlock() instanceof CableBlock
               ? (Direction)sblockstate.getValue(BlockStateProperties.HORIZONTAL_FACING)
               : (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            fromNW = getDistanceFromPost(nblockstate, state);
            fromSE = getDistanceFromPost(sblockstate, state);
            if (isCablePostBlock(nblockstate)) {
               direction = Direction.NORTH;
            } else if (isCablePostBlock(sblockstate)) {
               direction = Direction.SOUTH;
            } else {
               direction = fromNW < fromSE ? ndirection : sdirection;
            }
            break;
         case X:
            BlockState wblockstate = YuushyaUtils.getBlockState(world.getBlockState(pos.west()), world, pos.west());
            BlockState eblockstate = YuushyaUtils.getBlockState(world.getBlockState(pos.east()), world, pos.east());
            Direction wdirection = wblockstate.getBlock() instanceof CableBlock
               ? (Direction)wblockstate.getValue(BlockStateProperties.HORIZONTAL_FACING)
               : (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            Direction edirection = eblockstate.getBlock() instanceof CableBlock
               ? (Direction)eblockstate.getValue(BlockStateProperties.HORIZONTAL_FACING)
               : (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            fromNW = getDistanceFromPost(wblockstate, state);
            fromSE = getDistanceFromPost(eblockstate, state);
            if (isCablePostBlock(wblockstate)) {
               direction = Direction.WEST;
            } else if (isCablePostBlock(eblockstate)) {
               direction = Direction.EAST;
            } else {
               direction = fromNW < fromSE ? wdirection : edirection;
            }
      }

      int distance = Math.min(fromNW, fromSE);
      boolean isend = fromNW == fromSE || Math.abs(fromNW - fromSE) == 1;
      return (BlockState)((BlockState)((BlockState)state.setValue(YuushyaBlockStates.DISTANCE, distance)).setValue(YuushyaBlockStates.ISEND, isend))
         .setValue(BlockStateProperties.HORIZONTAL_FACING, direction);
   }

   public static boolean isCablePostBlock(BlockState blockState) {
      return blockState.getBlock() instanceof YuushyaBlockFactory.BlockWithClassType block && block.classType.equals("CablePostBlock");
   }

   public static int getDistanceFromPost(BlockState blockState, BlockState thisState) {
      if (isCablePostBlock(blockState)) {
         return 0;
      } else {
         return blockState.getBlock() instanceof CableBlock && YuushyaBlockFactory.isTheSameLine(blockState, thisState)
            ? Math.min((Integer)blockState.getValue(YuushyaBlockStates.DISTANCE) + 1, 15)
            : 15;
      }
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
      BlockState res = blockPlaceContext.getClickedFace().getAxis() == Axis.Y
         ? (BlockState)this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getHorizontalDirection())
         : (BlockState)this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getClickedFace().getOpposite());
      return updateDistanceFromPost(res, blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos());
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      return updateDistanceFromPost(stateIn, worldIn, currentPos);
   }
}
