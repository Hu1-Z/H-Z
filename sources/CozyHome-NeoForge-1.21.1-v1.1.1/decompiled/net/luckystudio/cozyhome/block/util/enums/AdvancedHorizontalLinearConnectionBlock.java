package net.luckystudio.cozyhome.block.util.enums;

import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.interfaces.ConnectingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

public enum AdvancedHorizontalLinearConnectionBlock implements StringRepresentable {
   SINGLE("single"),
   LEFT("left"),
   MIDDLE("middle"),
   RIGHT("right"),
   LEFT_DIFF("left_diff"),
   MIDDLE_DIFF("middle_diff"),
   RIGHT_DIFF("right_diff"),
   LEFT_DIFF_LEFT("left_diff_left"),
   RIGHT_DIFF_RIGHT("right_diff_right");

   private final String name;

   AdvancedHorizontalLinearConnectionBlock(final String name) {
      this.name = name;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public String getSerializedName() {
      return this.name;
   }

   public static AdvancedHorizontalLinearConnectionBlock setAdvancedHorizontalConnections(BlockState state, LevelAccessor world, BlockPos pos) {
      Direction facing = (Direction)state.getValue(HorizontalDirectionalBlock.FACING);
      Direction left = facing.getClockWise();
      Direction right = facing.getCounterClockWise();
      BlockState stateLeft = world.getBlockState(pos.relative(left));
      BlockState stateRight = world.getBlockState(pos.relative(right));
      if (state.getBlock() instanceof ConnectingBlock connectingBlock) {
         if (isLeft(state)) {
            if (connectingBlock.isMatchingBlock(stateLeft) && isMiddle(stateLeft)) {
               return (AdvancedHorizontalLinearConnectionBlock)state.getValue(ModProperties.ADVANCED_HORIZONTAL_CONNECTION);
            }
         } else if (isMiddle(state)) {
            if (connectingBlock.isMatchingBlock(stateLeft) && connectingBlock.isMatchingBlock(stateRight) && isLeft(stateLeft) && isRight(stateRight)) {
               return (AdvancedHorizontalLinearConnectionBlock)state.getValue(ModProperties.ADVANCED_HORIZONTAL_CONNECTION);
            }
         } else if (isRight(state) && connectingBlock.isMatchingBlock(stateRight) && isMiddle(stateRight)) {
            return (AdvancedHorizontalLinearConnectionBlock)state.getValue(ModProperties.ADVANCED_HORIZONTAL_CONNECTION);
         }
      }

      return setConnections(state, world, pos, left, right);
   }

   private static AdvancedHorizontalLinearConnectionBlock setConnections(BlockState state, LevelAccessor world, BlockPos pos, Direction left, Direction right) {
      boolean canConnectLeft = canConnect(state, world, pos, left);
      boolean canConnectRight = canConnect(state, world, pos, right);
      BlockState stateLeft = world.getBlockState(pos.relative(left));
      BlockState stateRight = world.getBlockState(pos.relative(right));
      if (canConnectLeft && canConnectRight) {
         if (isMiddle(stateLeft)) {
            return stateLeft.is(state.getBlock()) ? LEFT : LEFT_DIFF;
         } else if (isMiddle(stateRight)) {
            return stateRight.is(state.getBlock()) ? RIGHT : RIGHT_DIFF;
         } else if (stateLeft.is(state.getBlock()) && stateRight.is(state.getBlock())) {
            return MIDDLE;
         } else if (stateLeft.is(state.getBlock())) {
            return LEFT_DIFF_LEFT;
         } else {
            return stateRight.is(state.getBlock()) ? RIGHT_DIFF_RIGHT : MIDDLE_DIFF;
         }
      } else if (canConnectLeft) {
         return stateLeft.is(state.getBlock()) ? LEFT : LEFT_DIFF;
      } else if (canConnectRight) {
         return stateRight.is(state.getBlock()) ? RIGHT : RIGHT_DIFF;
      } else {
         return SINGLE;
      }
   }

   private static boolean canConnect(BlockState state, LevelAccessor world, BlockPos pos, Direction direction) {
      BlockState neighborState = world.getBlockState(pos.relative(direction));
      BlockState neighborState2 = world.getBlockState(pos.relative(direction, 2));
      if (state.getBlock() instanceof ConnectingBlock connectingBlock) {
         return connectingBlock.isMatchingBlock(neighborState2)
               && neighborState2.getValue(HorizontalDirectionalBlock.FACING) == state.getValue(HorizontalDirectionalBlock.FACING)
               && isMiddle(neighborState2)
            ? false
            : connectingBlock.isMatchingBlock(neighborState)
               && neighborState.getValue(HorizontalDirectionalBlock.FACING) == state.getValue(HorizontalDirectionalBlock.FACING);
      } else {
         return false;
      }
   }

   private static boolean isLeft(BlockState targetState) {
      if (!targetState.hasProperty(ModProperties.ADVANCED_HORIZONTAL_CONNECTION)) {
         HorizontalLinearConnectionBlock connectionBlock = (HorizontalLinearConnectionBlock)targetState.getValue(ModProperties.HORIZONTAL_CONNECTION);
         return connectionBlock == HorizontalLinearConnectionBlock.LEFT;
      } else {
         AdvancedHorizontalLinearConnectionBlock connectionBlock = (AdvancedHorizontalLinearConnectionBlock)targetState.getValue(
            ModProperties.ADVANCED_HORIZONTAL_CONNECTION
         );
         return connectionBlock == LEFT || connectionBlock == LEFT_DIFF;
      }
   }

   private static boolean isRight(BlockState targetState) {
      if (!targetState.hasProperty(ModProperties.ADVANCED_HORIZONTAL_CONNECTION)) {
         HorizontalLinearConnectionBlock connectionBlock = (HorizontalLinearConnectionBlock)targetState.getValue(ModProperties.HORIZONTAL_CONNECTION);
         return connectionBlock == HorizontalLinearConnectionBlock.RIGHT;
      } else {
         AdvancedHorizontalLinearConnectionBlock connectionBlock = (AdvancedHorizontalLinearConnectionBlock)targetState.getValue(
            ModProperties.ADVANCED_HORIZONTAL_CONNECTION
         );
         return connectionBlock == RIGHT || connectionBlock == RIGHT_DIFF;
      }
   }

   private static boolean isMiddle(BlockState targetState) {
      if (!targetState.hasProperty(ModProperties.ADVANCED_HORIZONTAL_CONNECTION)) {
         HorizontalLinearConnectionBlock connectionBlock = (HorizontalLinearConnectionBlock)targetState.getValue(ModProperties.HORIZONTAL_CONNECTION);
         return connectionBlock == HorizontalLinearConnectionBlock.MIDDLE;
      } else {
         AdvancedHorizontalLinearConnectionBlock connectionBlock = (AdvancedHorizontalLinearConnectionBlock)targetState.getValue(
            ModProperties.ADVANCED_HORIZONTAL_CONNECTION
         );
         return connectionBlock == MIDDLE || connectionBlock == MIDDLE_DIFF || connectionBlock == LEFT_DIFF_LEFT || connectionBlock == RIGHT_DIFF_RIGHT;
      }
   }
}
