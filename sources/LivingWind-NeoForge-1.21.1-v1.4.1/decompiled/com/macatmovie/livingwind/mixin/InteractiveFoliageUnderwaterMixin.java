package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.compat.InteractiveFoliageWindCompat;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer$SwayAnchor", remap = false)
public abstract class InteractiveFoliageUnderwaterMixin {
   @Shadow(remap = false)
   private BlockState state;

   @Inject(method = "exposureAt(FFF)F", at = @At("RETURN"), cancellable = true, require = 0, remap = false)
   private void livingwind$ignoreWindForSubmergedFoliage(float x, float y, float z, CallbackInfoReturnable<Float> cir) {
      if (InteractiveFoliageWindCompat.excludeSubmergedFoliage(this.state)) {
         cir.setReturnValue(0.0F);
      }
   }
}
