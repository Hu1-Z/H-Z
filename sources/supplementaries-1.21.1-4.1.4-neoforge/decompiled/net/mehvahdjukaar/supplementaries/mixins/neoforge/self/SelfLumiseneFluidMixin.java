package net.mehvahdjukaar.supplementaries.mixins.neoforge.self;

import java.util.function.Supplier;
import net.mehvahdjukaar.supplementaries.common.fluids.FiniteFluid;
import net.mehvahdjukaar.supplementaries.common.fluids.LumiseneFluid;
import net.mehvahdjukaar.supplementaries.reg.platform.ModFluidsImpl;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LumiseneFluid.class)
public abstract class SelfLumiseneFluidMixin extends FiniteFluid {
   public SelfLumiseneFluidMixin(int maxLayers, Supplier<? extends Block> block, Supplier<? extends BucketItem> bucket) {
      super(maxLayers, block, bucket);
   }

   public FluidType getFluidType() {
      return ModFluidsImpl.LUMISENE_FLUID_TYPE.get();
   }
}
