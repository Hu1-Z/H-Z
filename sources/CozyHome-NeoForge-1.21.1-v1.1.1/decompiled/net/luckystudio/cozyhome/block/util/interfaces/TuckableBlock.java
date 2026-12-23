package net.luckystudio.cozyhome.block.util.interfaces;

import net.luckystudio.cozyhome.block.custom.drawers.DeskBlock;
import net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks.TableBlock;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.HorizontalLinearConnectionBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import org.jetbrains.annotations.Nullable;

public interface TuckableBlock {
   BooleanProperty TUCKED = ModProperties.TUCKED;

   static ItemInteractionResult toggleTuck(BlockState state, Level world, BlockPos pos, Player player) {
      if (isFacingDirection(state)) {
         if ((Boolean)state.getValue(TUCKED)) {
            world.setBlock(pos, (BlockState)state.setValue(TUCKED, false), 3);
            playMoveSound(player, world, pos, state);
            return ItemInteractionResult.SUCCESS;
         }

         boolean isTuckable = !isAnotherTuckedBlockInTheWay(state, world, pos) && canTuckUnderBlockInFront(state, world, pos);
         if (isTuckable) {
            world.setBlockAndUpdate(pos, (BlockState)state.setValue(TUCKED, true));
            playMoveSound(player, world, pos, state);
            return ItemInteractionResult.SUCCESS;
         }
      }

      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   static boolean isFacingDirection(BlockState state) {
      int rotation = (Integer)state.getValue(BlockStateProperties.ROTATION_16);
      return RotationSegment.convertToDirection(rotation).isPresent();
   }

   static boolean canTuckUnderBlockInFront(BlockState state, Level world, BlockPos pos) {
      BlockState targetState = world.getBlockState(pos.relative(direction(state)));
      if (targetState.getBlock() instanceof TrapDoorBlock
         && targetState.getValue(BlockStateProperties.HALF) == Half.TOP
         && !(Boolean)targetState.getValue(BlockStateProperties.OPEN)) {
         return true;
      } else if (targetState.getBlock() instanceof DeskBlock
         && targetState.getValue(BlockStateProperties.HORIZONTAL_FACING) == direction(state)
         && targetState.getValue(ModProperties.HORIZONTAL_CONNECTION) == HorizontalLinearConnectionBlock.MIDDLE) {
         return true;
      } else {
         return targetState.getBlock() instanceof TableBlock ? true : targetState.canBeReplaced() || targetState.is(Blocks.AIR);
      }
   }

   static boolean isAnotherTuckedBlockInTheWay(BlockState state, Level world, BlockPos pos) {
      Direction facing = direction(state);
      BlockPos leftPos = pos.relative(facing).relative(facing.getCounterClockWise(Axis.Y));
      BlockPos rightPos = pos.relative(facing).relative(facing.getClockWise(Axis.Y));
      BlockState left = world.getBlockState(leftPos);
      BlockState right = world.getBlockState(rightPos);
      if (left.hasProperty(TUCKED)) {
         Direction leftDir = direction(left);
         return (Boolean)left.getValue(TUCKED) && leftDir == facing.getClockWise(Axis.Y);
      }

      if (!right.hasProperty(TUCKED)) {
         return false;
      }

      Direction rightDir = direction(right);
      return (Boolean)right.getValue(TUCKED) && rightDir == facing.getCounterClockWise(Axis.Y);
   }

   static void playMoveSound(@Nullable Player player, LevelAccessor world, BlockPos pos, BlockState state) {
      float f = state.getValue(TUCKED) ? 1.4F : 1.2F;
      world.playSound(player, pos, SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 1.0F, f);
   }

   static Direction direction(BlockState state) {
      int rotation = (Integer)state.getValue(BlockStateProperties.ROTATION_16);
      return (Direction)RotationSegment.convertToDirection(rotation).orElse(null);
   }
}
