package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.ClientWindState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "com.maxenonyme.highseas.client.WindVaneAngle", remap = false)
public abstract class HighSeasWindVaneSmoothingMixin {
   @ModifyArg(
      method = "update(Lcom/maxenonyme/highseas/block/entity/WindVaneBlockEntity;)F",
      at = @At(value = "INVOKE", target = "Ljava/lang/Math;exp(D)D", remap = false),
      index = 0,
      require = 0,
      remap = false
   )
   private static double livingwind$softenHighSeasVane(double exponent) {
      return ClientWindState.highSeasWindEnabled() ? exponent * 0.3 : exponent;
   }
}
