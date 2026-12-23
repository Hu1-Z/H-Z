package dev.acoustics.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.vinlanx.explosionoverhaul.client.ConcussionAudioEffect", remap = false)
abstract class ConcussionMixin {
   @ModifyReturnValue(
      method = {"computeBaseIntensityPercent", "computeBaseBlurIntensityPercent", "computeBaseSwayIntensityPercent", "computeBaseLowpassIntensityPercent"},
      at = @At("RETURN")
   )
   private static double acoustics$intensity(double var0) {
      return Math.min(100.0, var0 * 2.0);
   }
}
