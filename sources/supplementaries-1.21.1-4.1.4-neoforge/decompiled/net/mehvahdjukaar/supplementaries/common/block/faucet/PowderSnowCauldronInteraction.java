package net.mehvahdjukaar.supplementaries.common.block.faucet;

import net.mehvahdjukaar.moonlight.api.fluids.FluidOffer;
import net.mehvahdjukaar.moonlight.api.fluids.MLBuiltinSoftFluids;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;

class PowderSnowCauldronInteraction implements FaucetTarget.BlState, FaucetSource.BlState {
   public FluidOffer getProvidedFluid(Level level, BlockPos pos, Direction dir, BlockState source) {
      return source.is(Blocks.POWDER_SNOW_CAULDRON)
         ? FluidOffer.of(MLBuiltinSoftFluids.POWDERED_SNOW.getHolder(level), (Integer)source.getValue(LayeredCauldronBlock.LEVEL))
         : null;
   }

   public void drain(Level level, BlockPos pos, Direction dir, BlockState source, int amount) {
      int am = (Integer)source.getValue(LayeredCauldronBlock.LEVEL) - amount;
      if (am <= 0) {
         level.setBlock(pos, Blocks.CAULDRON.defaultBlockState(), 3);
      } else {
         level.setBlockAndUpdate(pos, (BlockState)source.setValue(LayeredCauldronBlock.LEVEL, am));
      }
   }

   public Integer fill(Level level, BlockPos pos, BlockState state, FluidOffer fluidOffer) {
      if (state.is(Blocks.CAULDRON) && fluidOffer.fluid().is(MLBuiltinSoftFluids.POWDERED_SNOW)) {
         int minAmount = fluidOffer.minAmount();
         int am = Math.min(minAmount, 3);
         level.setBlockAndUpdate(pos, (BlockState)Blocks.POWDER_SNOW_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, am));
         return minAmount;
      }

      if (state.is(Blocks.POWDER_SNOW_CAULDRON)) {
         SoftFluidStack fluid = fluidOffer.fluid();
         int minAmount = fluidOffer.minAmount();
         if (fluid.is(MLBuiltinSoftFluids.POWDERED_SNOW) && (Integer)state.getValue(LayeredCauldronBlock.LEVEL) < 3) {
            int space = 3 - (Integer)state.getValue(LayeredCauldronBlock.LEVEL);
            int amount = fluid.getCount();
            int am = Math.min(amount, space);
            level.setBlockAndUpdate(pos, (BlockState)state.setValue(LayeredCauldronBlock.LEVEL, (Integer)state.getValue(LayeredCauldronBlock.LEVEL) + am));
            return Math.max(minAmount, am);
         } else if (fluid.is(MLBuiltinSoftFluids.WATER)) {
            level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.withPropertiesOf(state));
            return minAmount;
         } else {
            return 0;
         }
      } else {
         return null;
      }
   }
}
