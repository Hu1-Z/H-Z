package net.mehvahdjukaar.supplementaries.common.block.faucet;

import net.mehvahdjukaar.moonlight.api.fluids.FluidOffer;
import net.mehvahdjukaar.moonlight.api.fluids.MLBuiltinSoftFluids;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

class BeehiveInteraction implements FaucetTarget.BlState, FaucetSource.BlState {
   public FluidOffer getProvidedFluid(Level level, BlockPos pos, Direction dir, BlockState state) {
      return state.hasProperty(BlockStateProperties.LEVEL_HONEY) && state.getValue(BlockStateProperties.LEVEL_HONEY) == 5
         ? FluidOffer.of(MLBuiltinSoftFluids.HONEY.getHolder(level))
         : null;
   }

   public void drain(Level level, BlockPos pos, Direction dir, BlockState source, int amount) {
      level.setBlock(pos, (BlockState)source.setValue(BlockStateProperties.LEVEL_HONEY, 0), 3);
   }

   public Integer fill(Level level, BlockPos pos, BlockState state, FluidOffer offer) {
      if (state.hasProperty(BlockStateProperties.LEVEL_HONEY)) {
         SoftFluidStack fluid = offer.fluid();
         if (fluid.is(MLBuiltinSoftFluids.HONEY) && fluid.getCount() == 1 && (Integer)state.getValue(BlockStateProperties.LEVEL_HONEY) == 0) {
            level.setBlock(pos, (BlockState)state.setValue(BlockStateProperties.LEVEL_HONEY, 5), 3);
            return offer.minAmount();
         } else {
            return 0;
         }
      } else {
         return null;
      }
   }
}
