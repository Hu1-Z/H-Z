package net.mehvahdjukaar.supplementaries.common.block.cauldron;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.mehvahdjukaar.supplementaries.common.block.IFluidFillableOnMove;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.ICarryingMovingPiston;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.AmendmentsCompat;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class MovedFluidFiller {
   public static FluidState getFluidLeftBehind(BlockState state, Level level, BlockPos pos) {
      return state.is(ModTags.WATER_HOLDER) ? Fluids.EMPTY.defaultFluidState() : level.getFluidState(pos);
   }

   public static Map<BlockPos, FluidState> snapshotFluidsLeftBehind(Level level, List<BlockPos> toPush, List<BlockPos> toDestroy) {
      Map<BlockPos, FluidState> fluids = new HashMap<>();
      if (!CommonConfigs.Tweaks.MOVED_CAULDRON_FILLING.get()) {
         return fluids;
      }

      for (BlockPos pos : toPush) {
         FluidState fluid = getFluidLeftBehind(level.getBlockState(pos), level, pos);
         if (!fluid.isEmpty()) {
            fluids.put(pos.immutable(), fluid);
         }
      }

      for (BlockPos pos : toDestroy) {
         FluidState fluid = level.getFluidState(pos);
         if (!fluid.isEmpty()) {
            fluids.put(pos.immutable(), fluid);
         }
      }

      return fluids;
   }

   public static FluidState getSnapshotFluid(Map<BlockPos, FluidState> fluids, BlockPos pos) {
      return fluids.getOrDefault(pos, Fluids.EMPTY.defaultFluidState());
   }

   public static BlockState getStateMovedInto(BlockState movedState, Level level, BlockPos destPos, FluidState destFluid) {
      if (movedState.hasProperty(BlockStateProperties.WATERLOGGED)) {
         boolean waterlogged = destFluid.is(Fluids.WATER)
            || movedState.is(ModTags.WATER_HOLDER) && (Boolean)movedState.getValue(BlockStateProperties.WATERLOGGED);
         return (BlockState)movedState.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
      }

      if (!destFluid.isEmpty() && CommonConfigs.Tweaks.MOVED_CAULDRON_FILLING.get()) {
         Block b = movedState.getBlock();
         if (b instanceof IFluidFillableOnMove fillable) {
            return fillable.getStateWhenMovedIntoFluid(movedState, destFluid, level, destPos);
         } else {
            if (b instanceof AbstractCauldronBlock) {
               if (destFluid.is(Fluids.WATER) && (movedState.is(Blocks.CAULDRON) || movedState.is(Blocks.WATER_CAULDRON))) {
                  return (BlockState)Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);
               }

               if (destFluid.is(Fluids.LAVA) && (movedState.is(Blocks.CAULDRON) || movedState.is(Blocks.LAVA_CAULDRON))) {
                  return Blocks.LAVA_CAULDRON.defaultBlockState();
               }

               if (CompatHandler.AMENDMENTS) {
                  return AmendmentsCompat.fillCauldronWithFluid(level, destPos, movedState, destFluid);
               }
            }

            return movedState;
         }
      } else {
         return movedState;
      }
   }

   private static boolean isWaterlogged(BlockState state) {
      return state.hasProperty(BlockStateProperties.WATERLOGGED) && (Boolean)state.getValue(BlockStateProperties.WATERLOGGED);
   }

   private static boolean needsPostPlacement(BlockState movedState) {
      if (movedState.getBlock() instanceof IFluidFillableOnMove) {
         return true;
      } else {
         return isWaterlogged(movedState) ? true : CompatHandler.AMENDMENTS && AmendmentsCompat.isModCauldron(movedState);
      }
   }

   public static void markForPostPlacement(BlockEntity movingBe, BlockState movedState, FluidState destFluid) {
      if (movingBe instanceof ICarryingMovingPiston carrying && needsPostPlacement(movedState)) {
         carrying.supp$setMovedFluid(destFluid);
      }
   }

   public static void applyPostPlacement(Level level, BlockPos destPos, BlockState movedState, FluidState destFluid) {
      if (!level.isClientSide) {
         BlockState placed = level.getBlockState(destPos);
         boolean lostWater = isWaterlogged(movedState) && placed.is(movedState.getBlock()) && !(Boolean)placed.getValue(BlockStateProperties.WATERLOGGED);
         if (lostWater) {
            level.setBlock(destPos, (BlockState)placed.setValue(BlockStateProperties.WATERLOGGED, true), 3);
            level.scheduleTick(destPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
         } else if (!destFluid.isEmpty() && CommonConfigs.Tweaks.MOVED_CAULDRON_FILLING.get()) {
            if (placed.getBlock() instanceof IFluidFillableOnMove fillable) {
               fillable.onMovedIntoFluid(level, destPos, placed, destFluid);
            } else if (CompatHandler.AMENDMENTS && AmendmentsCompat.isModCauldron(placed)) {
               AmendmentsCompat.fillMovedCauldronTile(level, destPos, destFluid);
            }
         }
      }
   }
}
