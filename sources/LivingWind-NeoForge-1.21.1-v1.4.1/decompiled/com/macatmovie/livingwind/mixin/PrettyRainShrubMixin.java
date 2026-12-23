package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.ParticleWindFilter;
import com.macatmovie.livingwind.client.access.WindParticleAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.leclowndu93150.particlerain.particle.ShrubParticle", remap = false)
public abstract class PrettyRainShrubMixin {
   @Inject(method = "tick", at = @At("TAIL"), require = 0)
   private void livingwind$orientRollingShrub(CallbackInfo ci) {
      WindParticleAccess access = (WindParticleAccess)this;
      if (ParticleWindFilter.usesPrettyRainDirectionOnlyCompat(access.livingwind$getParticleType())) {
         ParticleWindFilter.orientPrettyRainDirectionOnly(access);
      }
   }
}
