package com.atsuishio.superbwarfare.mixins;

import com.mojang.blaze3d.shaders.Uniform;
import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.client.renderer.PostPass;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PostPass.class)
public class PostPassMixin {
   @Shadow
   @Final
   private EffectInstance effect;
   @Unique
   private static long superbwarfare$lastMillis = 0L;
   @Unique
   private static float superbwarfare$rainbowSeconds = 0.0F;

   @Inject(method = "process(F)V", at = @At("HEAD"))
   private void setRainbowTime(float pPartialTicks, CallbackInfo ci) {
      Uniform uniform = this.effect.getUniform("RainbowTime");
      if (uniform != null) {
         long now = System.currentTimeMillis();
         if (superbwarfare$lastMillis == 0L) {
            superbwarfare$lastMillis = now;
         }

         float delta = (float)(now - superbwarfare$lastMillis) / 1000.0F;
         superbwarfare$lastMillis = now;
         superbwarfare$rainbowSeconds += delta;
         if (superbwarfare$rainbowSeconds > 7200.0F) {
            superbwarfare$rainbowSeconds -= 3600.0F;
         }

         uniform.set(superbwarfare$rainbowSeconds);
      }
   }
}
