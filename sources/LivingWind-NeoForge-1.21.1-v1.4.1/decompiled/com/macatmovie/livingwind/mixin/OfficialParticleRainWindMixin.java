package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.ParticleWindFilter;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "pigcart.particlerain.ParticleRain", remap = false)
public abstract class OfficialParticleRainWindMixin {
   @Inject(method = "getWind(DDD)Lorg/joml/Vector3f;", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private static void livingwind$syncOfficialWeatherWind(double x, double y, double z, CallbackInfoReturnable<Vector3f> cir) {
      if (ParticleWindFilter.drivesOfficialParticleRain()) {
         cir.setReturnValue(ParticleWindFilter.officialParticleRainWind(x, y, z));
      }
   }
}
