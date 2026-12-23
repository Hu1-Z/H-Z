package net.mehvahdjukaar.supplementaries.common.block.faucet;

import net.mehvahdjukaar.moonlight.api.fluids.FluidOffer;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public interface FaucetTarget<T> {
   @Deprecated(forRemoval = true)
   default Integer fill(Level level, BlockPos pos, T target, SoftFluidStack fluid, int minAmount) {
      return null;
   }

   default Integer fill(Level level, BlockPos pos, T target, FluidOffer offer) {
      return this.fill(level, pos, target, offer.fluid(), offer.minAmount());
   }

   interface BlState extends FaucetTarget<BlockState> {
   }

   interface Fluid extends FaucetTarget<FluidState> {
   }

   interface Tile extends FaucetTarget<BlockEntity> {
   }
}
