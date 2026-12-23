package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.supplementaries.common.block.tiles.KeyLockableTile;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.QuarkCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;

public class GoldDoorBlock extends DoorBlock {
   public GoldDoorBlock(Properties builder) {
      super(BlockSetType.GOLD, builder);
   }

   public static void tryOpenDoubleDoor(Level world, BlockState state, BlockPos pos) {
      if (CompatHandler.QUARK && QuarkCompat.isDoubleDoorEnabled() || CompatHandler.DOUBLEDOORS) {
         Direction direction = (Direction)state.getValue(DoorBlock.FACING);
         boolean isOpen = (Boolean)state.getValue(DoorBlock.OPEN);
         DoorHingeSide isMirrored = (DoorHingeSide)state.getValue(DoorBlock.HINGE);
         BlockPos mirrorPos = pos.relative(isMirrored == DoorHingeSide.RIGHT ? direction.getCounterClockWise() : direction.getClockWise());
         BlockPos doorPos = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? mirrorPos : mirrorPos.below();
         BlockState other = world.getBlockState(doorPos);
         if (other.getBlock() == state.getBlock()
            && other.getValue(DoorBlock.FACING) == direction
            && !(Boolean)other.getValue(DoorBlock.POWERED)
            && (Boolean)other.getValue(DoorBlock.OPEN) == isOpen
            && other.getValue(DoorBlock.HINGE) != isMirrored) {
            BlockState newState = (BlockState)other.cycle(DoorBlock.OPEN);
            world.setBlock(doorPos, newState, 10);
         }
      }
   }

   public static void tryOpenDoubleDoorKey(Level world, BlockState state, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
      if (CompatHandler.QUARK && QuarkCompat.isDoubleDoorEnabled() || CompatHandler.DOUBLEDOORS) {
         Direction direction = (Direction)state.getValue(DoorBlock.FACING);
         boolean isOpen = (Boolean)state.getValue(DoorBlock.OPEN);
         DoorHingeSide isMirrored = (DoorHingeSide)state.getValue(DoorBlock.HINGE);
         BlockPos mirrorPos = pos.relative(isMirrored == DoorHingeSide.RIGHT ? direction.getCounterClockWise() : direction.getClockWise());
         BlockPos doorPos = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? mirrorPos : mirrorPos.below();
         BlockState other = world.getBlockState(doorPos);
         if (other.getBlock() == state.getBlock()
            && other.getValue(DoorBlock.FACING) == direction
            && (Boolean)other.getValue(DoorBlock.OPEN) == isOpen
            && other.getValue(DoorBlock.HINGE) != isMirrored
            && world.getBlockEntity(doorPos) instanceof KeyLockableTile keyLockableTile
            && keyLockableTile.handleAction(player, hand, stack, "door")) {
            BlockState newState = (BlockState)other.cycle(DoorBlock.OPEN);
            world.setBlock(doorPos, newState, 10);
         }
      }
   }

   public boolean canBeOpened(BlockState state) {
      return !(Boolean)state.getValue(POWERED);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (this.canBeOpened(state)) {
         tryOpenDoubleDoor(level, state, pos);
         state = (BlockState)state.cycle(OPEN);
         level.setBlock(pos, state, 10);
         this.playSound(player, level, pos, (Boolean)state.getValue(OPEN));
         return InteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return InteractionResult.PASS;
      }
   }

   public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {
      boolean hasPower = worldIn.hasNeighborSignal(pos)
         || worldIn.hasNeighborSignal(pos.relative(state.getValue(HALF) == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN));
      if (blockIn != this && hasPower != (Boolean)state.getValue(POWERED)) {
         worldIn.setBlock(pos, (BlockState)state.setValue(POWERED, hasPower), 2);
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      if (state != null) {
         state.setValue(OPEN, false);
      }

      return state;
   }
}
