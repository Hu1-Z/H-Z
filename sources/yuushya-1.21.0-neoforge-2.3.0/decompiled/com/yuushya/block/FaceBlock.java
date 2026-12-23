package com.yuushya.block;

import com.yuushya.block.blockstate.PositionDirectionXState;
import com.yuushya.block.blockstate.PositionDirectionZState;
import com.yuushya.block.blockstate.YuushyaBlockStates;
import com.yuushya.utils.YuushyaUtils;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class FaceBlock extends AbstractYuushyaBlockType {
   @Override
   public List<Property<?>> getBlockStateProperty() {
      return List.of(YuushyaBlockStates.XPOS, YuushyaBlockStates.ZPOS);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
      LevelAccessor levelAccessor = blockPlaceContext.getLevel();
      BlockPos blockPos = blockPlaceContext.getClickedPos();
      return (BlockState)((BlockState)this.defaultBlockState()
            .setValue(YuushyaBlockStates.XPOS, getPositionOfFaceX(this.defaultBlockState(), levelAccessor, blockPos)))
         .setValue(YuushyaBlockStates.ZPOS, getPositionOfFaceZ(this.defaultBlockState(), levelAccessor, blockPos));
   }

   @Override
   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      return (BlockState)((BlockState)stateIn.setValue(YuushyaBlockStates.XPOS, getPositionOfFaceX(stateIn, worldIn, currentPos)))
         .setValue(YuushyaBlockStates.ZPOS, getPositionOfFaceZ(stateIn, worldIn, currentPos));
   }

   public static PositionDirectionXState getPositionOfFaceX(BlockState state, LevelAccessor worldIn, BlockPos pos) {
      BlockState wblockstate = YuushyaUtils.getBlockState(worldIn.getBlockState(pos.west()), worldIn, pos.west());
      BlockState eblockstate = YuushyaUtils.getBlockState(worldIn.getBlockState(pos.east()), worldIn, pos.east());
      if (YuushyaBlockFactory.isTheSameBlock(wblockstate, state)) {
         return YuushyaBlockFactory.isTheSameBlock(eblockstate, state) ? PositionDirectionXState.MIDDLE : PositionDirectionXState.EAST;
      } else {
         return YuushyaBlockFactory.isTheSameBlock(eblockstate, state) ? PositionDirectionXState.WEST : PositionDirectionXState.NONE;
      }
   }

   public static PositionDirectionZState getPositionOfFaceZ(BlockState state, LevelAccessor worldIn, BlockPos pos) {
      BlockState nblockstate = YuushyaUtils.getBlockState(worldIn.getBlockState(pos.north()), worldIn, pos.north());
      BlockState sblockstate = YuushyaUtils.getBlockState(worldIn.getBlockState(pos.south()), worldIn, pos.south());
      if (YuushyaBlockFactory.isTheSameBlock(nblockstate, state)) {
         return YuushyaBlockFactory.isTheSameBlock(sblockstate, state) ? PositionDirectionZState.MIDDLE : PositionDirectionZState.SOUTH;
      } else {
         return YuushyaBlockFactory.isTheSameBlock(sblockstate, state) ? PositionDirectionZState.NORTH : PositionDirectionZState.NONE;
      }
   }
}
