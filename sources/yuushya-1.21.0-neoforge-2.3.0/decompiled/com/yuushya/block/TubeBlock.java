package com.yuushya.block;

import com.yuushya.block.blockstate.YuushyaBlockStates;
import com.yuushya.utils.YuushyaUtils;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class TubeBlock extends AbstractYuushyaBlockType {
   @Override
   public List<Property<?>> getBlockStateProperty() {
      return List.of(
         BlockStateProperties.WEST,
         BlockStateProperties.EAST,
         BlockStateProperties.UP,
         BlockStateProperties.DOWN,
         BlockStateProperties.NORTH,
         BlockStateProperties.SOUTH,
         BlockStateProperties.AXIS,
         YuushyaBlockStates.ISHUB
      );
   }

   public static BlockState transPlacement(BlockState stateIn, BlockPos currentPos, BlockGetter worldIn) {
      BlockState nblockstate = YuushyaUtils.getBlockState(worldIn.getBlockState(currentPos.north()), (LevelAccessor)worldIn, currentPos.north());
      BlockState sblockstate = YuushyaUtils.getBlockState(worldIn.getBlockState(currentPos.south()), (LevelAccessor)worldIn, currentPos.south());
      BlockState wblockstate = YuushyaUtils.getBlockState(worldIn.getBlockState(currentPos.west()), (LevelAccessor)worldIn, currentPos.west());
      BlockState eblockstate = YuushyaUtils.getBlockState(worldIn.getBlockState(currentPos.east()), (LevelAccessor)worldIn, currentPos.east());
      BlockState ublockstate = YuushyaUtils.getBlockState(worldIn.getBlockState(currentPos.above()), (LevelAccessor)worldIn, currentPos.above());
      BlockState dblockstate = YuushyaUtils.getBlockState(worldIn.getBlockState(currentPos.below()), (LevelAccessor)worldIn, currentPos.below());
      if ((Boolean)stateIn.getValue(YuushyaBlockStates.ISHUB)) {
         return (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)stateIn.setValue(
                           BlockStateProperties.NORTH, YuushyaBlockFactory.isTheSameBlock(stateIn, nblockstate)
                        ))
                        .setValue(BlockStateProperties.SOUTH, YuushyaBlockFactory.isTheSameBlock(stateIn, sblockstate)))
                     .setValue(BlockStateProperties.WEST, YuushyaBlockFactory.isTheSameBlock(stateIn, wblockstate)))
                  .setValue(BlockStateProperties.EAST, YuushyaBlockFactory.isTheSameBlock(stateIn, eblockstate)))
               .setValue(BlockStateProperties.UP, YuushyaBlockFactory.isTheSameBlock(stateIn, ublockstate)))
            .setValue(BlockStateProperties.DOWN, YuushyaBlockFactory.isTheSameBlock(stateIn, dblockstate));
      }

      return switch ((Axis)stateIn.getValue(BlockStateProperties.AXIS)) {
         case X -> (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)stateIn.setValue(
                           BlockStateProperties.NORTH, isDifferentTubeBlock(nblockstate, stateIn)
                        ))
                        .setValue(BlockStateProperties.SOUTH, isDifferentTubeBlock(sblockstate, stateIn)))
                     .setValue(BlockStateProperties.WEST, false))
                  .setValue(BlockStateProperties.EAST, false))
               .setValue(BlockStateProperties.UP, isDifferentTubeBlock(ublockstate, stateIn)))
            .setValue(BlockStateProperties.DOWN, isDifferentTubeBlock(dblockstate, stateIn));
         case Y -> (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)stateIn.setValue(
                           BlockStateProperties.NORTH, isDifferentTubeBlock(nblockstate, stateIn)
                        ))
                        .setValue(BlockStateProperties.SOUTH, isDifferentTubeBlock(sblockstate, stateIn)))
                     .setValue(BlockStateProperties.WEST, isDifferentTubeBlock(wblockstate, stateIn)))
                  .setValue(BlockStateProperties.EAST, isDifferentTubeBlock(eblockstate, stateIn)))
               .setValue(BlockStateProperties.UP, false))
            .setValue(BlockStateProperties.DOWN, false);
         case Z -> (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)stateIn.setValue(BlockStateProperties.NORTH, false))
                        .setValue(BlockStateProperties.SOUTH, false))
                     .setValue(BlockStateProperties.WEST, isDifferentTubeBlock(wblockstate, stateIn)))
                  .setValue(BlockStateProperties.EAST, isDifferentTubeBlock(eblockstate, stateIn)))
               .setValue(BlockStateProperties.UP, isDifferentTubeBlock(ublockstate, stateIn)))
            .setValue(BlockStateProperties.DOWN, isDifferentTubeBlock(dblockstate, stateIn));
         default -> throw new MatchException(null, null);
      };
   }

   public static boolean isDifferentTubeBlock(BlockState state1, BlockState state2) {
      return YuushyaBlockFactory.isTheSameBlock(state1, state2) && state2.getValue(BlockStateProperties.AXIS) != state1.getValue(BlockStateProperties.AXIS)
         || YuushyaBlockFactory.isTheSameBlock(state1, state2) && (Boolean)state1.getValue(YuushyaBlockStates.ISHUB);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
      return transPlacement(
         (BlockState)((BlockState)this.defaultBlockState().setValue(BlockStateProperties.AXIS, blockPlaceContext.getClickedFace().getAxis()))
            .setValue(YuushyaBlockStates.ISHUB, false),
         blockPlaceContext.getClickedPos(),
         blockPlaceContext.getLevel()
      );
   }

   @Override
   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      return transPlacement(stateIn, currentPos, worldIn);
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return switch (rot) {
         case COUNTERCLOCKWISE_90, CLOCKWISE_90 -> {
            switch ((Axis)state.getValue(BlockStateProperties.AXIS)) {
               case X:
                  yield (BlockState)state.setValue(BlockStateProperties.AXIS, Axis.Z);
               case Z:
                  yield (BlockState)state.setValue(BlockStateProperties.AXIS, Axis.X);
               default:
                  yield state;
            }
         }
         default -> state;
      };
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
   }
}
