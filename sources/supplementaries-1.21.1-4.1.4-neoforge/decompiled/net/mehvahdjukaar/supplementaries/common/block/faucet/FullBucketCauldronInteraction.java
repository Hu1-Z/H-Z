package net.mehvahdjukaar.supplementaries.common.block.faucet;

import com.mojang.datafixers.util.Pair;
import net.mehvahdjukaar.moonlight.api.fluids.FluidOffer;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidStack;
import net.mehvahdjukaar.moonlight.api.fluids.FluidContainerList.Category;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;

record FullBucketCauldronInteraction(BlockState fullCauldron, ItemStack filleBucket) implements FaucetTarget.BlState, FaucetSource.BlState {
   public FluidOffer getProvidedFluid(Level level, BlockPos pos, Direction dir, BlockState source) {
      if (source.is(this.fullCauldron.getBlock())) {
         Pair<SoftFluidStack, Category> pair = SoftFluidStack.fromItem(this.filleBucket.copy(), level.registryAccess());
         if (pair != null) {
            SoftFluidStack stack = (SoftFluidStack)pair.getFirst();
            int amount;
            if (source.hasProperty(LayeredCauldronBlock.LEVEL)) {
               amount = (Integer)source.getValue(LayeredCauldronBlock.LEVEL);
            } else {
               amount = stack.getCount();
            }

            return FluidOffer.of(stack.getHolder(), amount, amount);
         }
      }

      return null;
   }

   public void drain(Level level, BlockPos pos, Direction dir, BlockState source, int amount) {
      level.setBlock(pos, Blocks.CAULDRON.defaultBlockState(), 3);
   }

   public Integer fill(Level level, BlockPos pos, BlockState state, FluidOffer offer) {
      if (state.is(Blocks.CAULDRON) || state.is(this.fullCauldron.getBlock()) && state.hasProperty(LayeredCauldronBlock.LEVEL)) {
         Pair<SoftFluidStack, Category> pair = SoftFluidStack.fromItem(this.filleBucket.copy(), level.registryAccess());
         if (pair != null) {
            SoftFluidStack fluidStack = (SoftFluidStack)pair.getFirst();
            int minAmount = offer.minAmount();
            SoftFluidStack wantToInsert = offer.fluid();
            if (wantToInsert.is(fluidStack.getHolder())) {
               BlockState toPlace = this.fullCauldron;
               int added;
               if (state.hasProperty(LayeredCauldronBlock.LEVEL)) {
                  int current = (Integer)state.getValue(LayeredCauldronBlock.LEVEL);
                  if (current == 3) {
                     return null;
                  }

                  int newAmount = current + minAmount;
                  if (newAmount > 3) {
                     return null;
                  }

                  added = minAmount;
                  toPlace = (BlockState)toPlace.setValue(LayeredCauldronBlock.LEVEL, newAmount);
               } else {
                  if (wantToInsert.getCount() < fluidStack.getCount() && minAmount < fluidStack.getCount()) {
                     return null;
                  }

                  added = fluidStack.getCount();
               }

               level.setBlock(pos, toPlace, 3);
               return added;
            }
         }
      }

      return null;
   }
}
