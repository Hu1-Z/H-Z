package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.shader.LivingWindEuphoriaUniforms;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.euphoriapatches.euphoria_patcher.integration.uniforms.EuphoriaUniforms", remap = false)
public abstract class EuphoriaUniformsMixin {
   @Inject(method = "declareAll", at = @At("TAIL"), require = 0, remap = false)
   private static void livingwind$registerUniforms(@Coerce Object declarer, CallbackInfo ci) {
      LivingWindEuphoriaUniforms.register(declarer);
   }
}
