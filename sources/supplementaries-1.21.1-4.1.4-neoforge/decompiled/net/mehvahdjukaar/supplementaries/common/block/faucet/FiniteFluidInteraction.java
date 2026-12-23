package net.mehvahdjukaar.supplementaries.common.block.faucet;

import net.mehvahdjukaar.moonlight.api.fluids.FluidOffer;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidStack;
import net.mehvahdjukaar.supplementaries.common.fluids.FiniteFluid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

public class FiniteFluidInteraction implements FaucetTarget.Fluid, FaucetSource.Fluid {
   public Integer fill(Level level, BlockPos pos, FluidState existing, FluidOffer offer) {
      Holder<net.minecraft.world.level.material.Fluid> vanillaF = offer.fluid().getVanillaFluid();
      if (!(vanillaF instanceof FiniteFluid ff)) {
         return null;
      } else {
         int oldLayers = 0;
         if (existing.getType().isSame((net.minecraft.world.level.material.Fluid)vanillaF.value())) {
            oldLayers = existing.getAmount();
         } else if (!existing.isEmpty() || !level.getBlockState(pos).isAir()) {
            return null;
         }

         int maxLayers = ff.getLayersPerBlock();
         int missingLayers = maxLayers - oldLayers;
         if (missingLayers <= 0) {
            return 0;
         }

         float offerLayers = this.bottlesToLayers(ff, 1);
         float extraLayers = Math.min(missingLayers, offerLayers);
         float consumed = this.layersToBottles(ff, extraLayers);
         level.setBlockAndUpdate(pos, ff.makeState((int)(oldLayers + extraLayers)).createLegacyBlock());
         return Math.min(Mth.floor(consumed), offer.fluid().getCount());
      }
   }

   @Nullable
   public FluidOffer getProvidedFluid(Level level, BlockPos pos, Direction dir, FluidState source) {
      if (source.getType() instanceof FiniteFluid ff) {
         int amount = this.layersToBottles(ff, source.getAmount());
         if (amount > 0) {
            return FluidOffer.of(SoftFluidStack.fromFluid(ff, amount, level.registryAccess()));
         }
      }

      return null;
   }

   public void drain(Level level, BlockPos pos, Direction dir, FluidState source, int amount) {
      FiniteFluid ff = (FiniteFluid)source.getType();
      int drainedLayers = this.bottlesToLayers(ff, amount);
      int newLayers = Math.max(0, source.getAmount() - drainedLayers);
      if (newLayers == 0) {
         level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
      } else {
         level.setBlockAndUpdate(pos, ff.makeState(newLayers).createLegacyBlock());
      }
   }

   private int layersToBottles(FiniteFluid ff, float layers) {
      int maxLayers = ff.getLayersPerBlock();
      float bottleToLayers = maxLayers / 4.0F;
      return (int)(layers / bottleToLayers);
   }

   private int bottlesToLayers(FiniteFluid ff, int bottles) {
      int maxLayers = ff.getLayersPerBlock();
      float bottleToLayers = maxLayers / 4.0F;
      return (int)(bottles * bottleToLayers);
   }
}
