package com.yuushya.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class AttachmentBlock extends AbstractYuushyaBlockType {
   @Override
   public List<Property<?>> getBlockStateProperty() {
      return List.of(BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.ATTACH_FACE);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
      for (Direction direction : blockPlaceContext.getNearestLookingDirections()) {
         BlockState blockState = direction.getAxis() == Axis.Y
            ? (BlockState)((BlockState)this.defaultBlockState()
                  .setValue(BlockStateProperties.ATTACH_FACE, direction == Direction.UP ? AttachFace.CEILING : AttachFace.FLOOR))
               .setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getHorizontalDirection())
            : (BlockState)((BlockState)this.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE, AttachFace.WALL))
               .setValue(BlockStateProperties.HORIZONTAL_FACING, direction.getOpposite());
         if (blockState.canSurvive(blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos())) {
            return blockState;
         }
      }

      return null;
   }

   @Override
   public boolean canSurvive(BlockState blockState, LevelReader levelReader, BlockPos blockPos) {
      return true;
   }

   public static Direction getConnectedDirection(BlockState blockState) {
      return switch ((AttachFace)blockState.getValue(BlockStateProperties.ATTACH_FACE)) {
         case CEILING -> Direction.DOWN;
         case FLOOR -> Direction.UP;
         default -> (Direction)blockState.getValue(BlockStateProperties.HORIZONTAL_FACING);
      };
   }
}
