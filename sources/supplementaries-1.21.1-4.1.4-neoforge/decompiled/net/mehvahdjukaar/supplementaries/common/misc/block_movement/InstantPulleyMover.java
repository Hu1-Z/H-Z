package net.mehvahdjukaar.supplementaries.common.misc.block_movement;

import net.mehvahdjukaar.supplementaries.common.block.blocks.AbstractRopeBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PulleyBlock;
import net.mehvahdjukaar.supplementaries.common.block.cauldron.MovedFluidFiller;
import net.mehvahdjukaar.supplementaries.common.block.tiles.PulleyBlockTile;
import net.mehvahdjukaar.supplementaries.common.entities.PignataEntity;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class InstantPulleyMover {
   public static boolean addRopeDown(BlockPos pos, Level level, @Nullable Player player, InteractionHand hand, Block ropeBlock) {
      return addRope(pos, level, player, hand, ropeBlock, Direction.DOWN, Integer.MAX_VALUE);
   }

   public static boolean addRope(BlockPos pos, Level level, @Nullable Player player, InteractionHand hand, Block ropeBlock, Direction moveDir, int maxDist) {
      BlockState state = level.getBlockState(pos);
      if (maxDist <= 0) {
         return false;
      } else {
         maxDist--;
         if (isCorrectRope(ropeBlock, state, moveDir)) {
            return addRope(pos.relative(moveDir), level, player, hand, ropeBlock, moveDir, maxDist);
         } else {
            return state.getBlock() instanceof PulleyBlock && level.getBlockEntity(pos) instanceof PulleyBlockTile te
               ? te.passRopeThroughInstantly(ropeBlock, moveDir, true)
               : placeAndMove(player, hand, level, pos, moveDir, ropeBlock);
         }
      }
   }

   public static boolean isCorrectRope(Block ropeBlock, BlockState state, Direction direction) {
      if (state.getBlock() instanceof ChainBlock && state.getValue(ChainBlock.AXIS) != direction.getAxis()) {
         return false;
      } else {
         return ropeBlock == state.getBlock() ? true : ropeBlock instanceof AbstractRopeBlock && state.getBlock() instanceof AbstractRopeBlock;
      }
   }

   private static boolean placeAndMove(
      @Nullable Player player, InteractionHand hand, Level level, BlockPos originPos, Direction moveDir, @Nullable Block placeWhereItWas
   ) {
      BlockState originalState = level.getBlockState(originPos);
      BlockPos targetPos = originPos.relative(moveDir);
      BlockState targetState = level.getBlockState(targetPos);
      CompoundTag tileTag = null;
      boolean needsToPush = !originalState.canBeReplaced();
      if (needsToPush) {
         if (!targetState.canBeReplaced() && placeWhereItWas != null) {
            return false;
         }

         if (!isPushableByRopes(originalState, level, originPos, moveDir)) {
            return false;
         }

         tileTag = BlockMovementHelper.captureAndDetachBlockEntity(level, originPos);
      }

      FluidState originalFluid = MovedFluidFiller.getFluidLeftBehind(originalState, level, originPos);
      if (placeWhereItWas != null) {
         level.setBlock(originPos, originalFluid.createLegacyBlock(), 18);
         ItemStack stack = new ItemStack(placeWhereItWas);
         BlockPlaceContext context = new BlockPlaceContext(
            level, player, hand, stack, new BlockHitResult(Vec3.atCenterOf(originPos), moveDir.getOpposite(), originPos, false)
         );
         if (stack.getItem() instanceof BlockItem bi) {
            InteractionResult placeResult = bi.place(context);
            if (placeResult == InteractionResult.PASS || placeResult == InteractionResult.FAIL) {
               level.setBlock(originPos, originalState, 4);
               if (tileTag != null) {
                  BlockMovementHelper.restoreBlockEntity(level, originPos, originalState, tileTag);
               }

               return false;
            }

            if (!needsToPush) {
               return true;
            }
         }
      } else {
         level.setBlockAndUpdate(originPos, originalFluid.createLegacyBlock());
         boolean nothingHangsFromRope = !needsToPush;
         if (nothingHangsFromRope) {
            level.setBlockAndUpdate(targetPos, level.getFluidState(targetPos).createLegacyBlock());
            return true;
         }
      }

      FluidState targetFluid = level.getFluidState(targetPos);
      originalState = MovedFluidFiller.getStateMovedInto(originalState, level, targetPos, targetFluid);
      originalState = Block.updateFromNeighbourShapes(originalState, level, targetPos);
      level.setBlockAndUpdate(targetPos, originalState);
      if (tileTag != null) {
         BlockMovementHelper.restoreBlockEntity(level, targetPos, originalState, tileTag);
      }

      MovedFluidFiller.applyPostPlacement(level, targetPos, originalState, targetFluid);
      if (originalState.is(ModRegistry.PIGNATA_ANCHOR.get())) {
         PignataEntity.onAnchorMoved(level, originPos, targetPos);
      }

      return true;
   }

   public static boolean removeRopeDown(BlockPos pos, Level level, Block ropeBlock) {
      return removeRope(pos, level, ropeBlock, Direction.DOWN, Integer.MAX_VALUE);
   }

   public static boolean removeRope(BlockPos pos, Level level, Block ropeBlock, Direction ropeDir, int maxDist) {
      if (maxDist <= 0) {
         return false;
      }

      maxDist--;
      BlockState state = level.getBlockState(pos);
      if (isCorrectRope(ropeBlock, state, ropeDir)) {
         return removeRope(pos.relative(ropeDir), level, ropeBlock, ropeDir, maxDist);
      }

      if (state.getBlock() instanceof PulleyBlock && level.getBlockEntity(pos) instanceof PulleyBlockTile te && !te.isEmpty()) {
         return te.passRopeThroughInstantly(ropeBlock, ropeDir, false);
      }

      BlockPos ropeEndPos = pos.relative(ropeDir.getOpposite());
      if (!isCorrectRope(ropeBlock, level.getBlockState(ropeEndPos), ropeDir)) {
         return false;
      }

      if (!placeAndMove(null, InteractionHand.MAIN_HAND, level, pos, ropeDir.getOpposite(), null)) {
         level.setBlockAndUpdate(ropeEndPos, level.getFluidState(ropeEndPos).createLegacyBlock());
      }

      return true;
   }

   private static boolean isPushableByRopes(BlockState state, Level level, BlockPos pos, Direction moveDir) {
      if (state.getBlock() instanceof PulleyBlock) {
         return false;
      } else if (state.is(ModTags.ROPE_PUSH_BLACKLIST)) {
         return false;
      } else if (!state.isSolid()) {
         return false;
      } else {
         return moveDir.getAxis().isVertical() && state.is(ModTags.ROPE_HANG_TAG)
            ? true
            : BlockMovementHelper.isPushableByOurMovers(state, level, pos, moveDir, false, moveDir);
      }
   }
}
