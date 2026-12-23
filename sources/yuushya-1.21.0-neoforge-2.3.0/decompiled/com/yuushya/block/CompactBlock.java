package com.yuushya.block;

import com.yuushya.block.blockstate.YuushyaBlockStates;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class CompactBlock extends AbstractYuushyaBlockType {
   @Override
   public List<Property<?>> getBlockStateProperty() {
      return List.of(YuushyaBlockStates.XPOS, YuushyaBlockStates.YPOS, YuushyaBlockStates.ZPOS);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
      LevelAccessor levelAccessor = blockPlaceContext.getLevel();
      BlockPos blockPos = blockPlaceContext.getClickedPos();
      return (BlockState)((BlockState)((BlockState)this.defaultBlockState()
               .setValue(YuushyaBlockStates.XPOS, FaceBlock.getPositionOfFaceX(this.defaultBlockState(), levelAccessor, blockPos)))
            .setValue(YuushyaBlockStates.YPOS, ColumnBlock.getPositionOfColumn(this.defaultBlockState(), levelAccessor, blockPos)))
         .setValue(YuushyaBlockStates.ZPOS, FaceBlock.getPositionOfFaceZ(this.defaultBlockState(), levelAccessor, blockPos));
   }

   @Override
   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      return (BlockState)((BlockState)((BlockState)stateIn.setValue(YuushyaBlockStates.XPOS, FaceBlock.getPositionOfFaceX(stateIn, worldIn, currentPos)))
            .setValue(YuushyaBlockStates.YPOS, ColumnBlock.getPositionOfColumn(stateIn, worldIn, currentPos)))
         .setValue(YuushyaBlockStates.ZPOS, FaceBlock.getPositionOfFaceZ(stateIn, worldIn, currentPos));
   }
}
