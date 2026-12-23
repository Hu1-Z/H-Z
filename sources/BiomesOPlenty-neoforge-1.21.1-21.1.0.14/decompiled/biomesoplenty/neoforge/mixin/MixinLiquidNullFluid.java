package biomesoplenty.neoforge.mixin;

import biomesoplenty.block.LiquidNullFluid;
import biomesoplenty.neoforge.init.ModFluidTypes;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LiquidNullFluid.class)
public abstract class MixinLiquidNullFluid extends FlowingFluid {
   public FluidType getFluidType() {
      return (FluidType)ModFluidTypes.LIQUID_NULL_TYPE.value();
   }
}
