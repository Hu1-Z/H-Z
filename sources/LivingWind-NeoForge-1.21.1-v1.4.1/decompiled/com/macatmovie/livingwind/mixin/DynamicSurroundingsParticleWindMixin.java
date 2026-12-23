package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.ParticleWindFilter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.orecruncher.dsurround.runtime.weather.SceneWind", remap = false)
public abstract class DynamicSurroundingsParticleWindMixin {
   @Inject(method = "x(DD)F", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private static void livingwind$suppressDSParticleWindX(double x, double z, CallbackInfoReturnable<Float> cir) {
      if (ParticleWindFilter.controlsDynamicSurroundingsParticleWind()) {
         cir.setReturnValue(0.0F);
      }
   }

   @Inject(method = "z(DD)F", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private static void livingwind$suppressDSParticleWindZ(double x, double z, CallbackInfoReturnable<Float> cir) {
      if (ParticleWindFilter.controlsDynamicSurroundingsParticleWind()) {
         cir.setReturnValue(0.0F);
      }
   }
}
