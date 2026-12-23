package net.geforcemods.securitycraft.misc;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.blocks.mines.BaseFullMineBlock;
import net.geforcemods.securitycraft.blocks.mines.FurnaceMineBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.loading.FMLEnvironment;

public class F3Spoofer {
   private F3Spoofer() {
   }

   public static BlockState spoofBlockState(BlockState originalState, BlockPos pos) {
      Block originalBlock = originalState.getBlock();
      if (FMLEnvironment.production) {
         return switch (originalBlock) {
            case IDisguisable disguisable -> (BlockState)IDisguisable.getDisguisedBlockState(Minecraft.getInstance().level.getBlockEntity(pos))
               .orElse(originalState);
            case FurnaceMineBlock mine -> (BlockState)Blocks.FURNACE
               .defaultBlockState()
               .setValue(BlockStateProperties.HORIZONTAL_FACING, (Direction)originalState.getValue(BlockStateProperties.HORIZONTAL_FACING));
            case BaseFullMineBlock mine -> mine.getBlockDisguisedAs().defaultBlockState();
            default -> originalState;
         };
      } else {
         return originalState;
      }
   }

   public static FluidState spoofFluidState(FluidState originalState) {
      Fluid originalFluid = originalState.getType();
      if (FMLEnvironment.production) {
         if (originalFluid == SCContent.FAKE_WATER.get()) {
            return (FluidState)Fluids.WATER.defaultFluidState().setValue(FlowingFluid.FALLING, (Boolean)originalState.getValue(FlowingFluid.FALLING));
         }

         if (originalFluid == SCContent.FLOWING_FAKE_WATER.get()) {
            return (FluidState)((FluidState)Fluids.FLOWING_WATER
                  .defaultFluidState()
                  .setValue(FlowingFluid.FALLING, (Boolean)originalState.getValue(FlowingFluid.FALLING)))
               .setValue(FlowingFluid.LEVEL, (Integer)originalState.getValue(FlowingFluid.LEVEL));
         }

         if (originalFluid == SCContent.FAKE_LAVA.get()) {
            return (FluidState)Fluids.LAVA.defaultFluidState().setValue(FlowingFluid.FALLING, (Boolean)originalState.getValue(FlowingFluid.FALLING));
         }

         if (originalFluid == SCContent.FLOWING_FAKE_LAVA.get()) {
            return (FluidState)((FluidState)Fluids.FLOWING_LAVA
                  .defaultFluidState()
                  .setValue(FlowingFluid.FALLING, (Boolean)originalState.getValue(FlowingFluid.FALLING)))
               .setValue(FlowingFluid.LEVEL, (Integer)originalState.getValue(FlowingFluid.LEVEL));
         }
      }

      return originalState;
   }
}
