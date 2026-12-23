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

public class RepeatBlock extends AbstractYuushyaBlockType {
   @Override
   public List<Property<?>> getBlockStateProperty() {
      return List.of(YuushyaBlockStates.X, YuushyaBlockStates.Y, YuushyaBlockStates.Z);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
      LevelAccessor levelAccessor = blockPlaceContext.getLevel();
      BlockPos blockPos = blockPlaceContext.getClickedPos();
      return (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(YuushyaBlockStates.X, blockPos.getX() % 12))
            .setValue(YuushyaBlockStates.Y, blockPos.getY() % 12))
         .setValue(YuushyaBlockStates.Z, blockPos.getZ() % 12);
   }

   @Override
   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      return (BlockState)((BlockState)((BlockState)stateIn.setValue(YuushyaBlockStates.X, currentPos.getX() % 12))
            .setValue(YuushyaBlockStates.Y, currentPos.getY() % 12))
         .setValue(YuushyaBlockStates.Z, currentPos.getZ() % 12);
   }
}
