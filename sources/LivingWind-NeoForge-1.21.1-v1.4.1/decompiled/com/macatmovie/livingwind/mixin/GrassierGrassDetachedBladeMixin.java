package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.compat.GrassierGrassWindCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "com.leonardoinc22.shortgrass.client.render.GrassWindParticles", remap = false)
public abstract class GrassierGrassDetachedBladeMixin {
   @ModifyVariable(method = "tick", at = @At(value = "STORE", ordinal = 0), ordinal = 0, require = 0, remap = false)
   private static float livingwind$detachedBladeWind(float nativeSpeed) {
      return GrassierGrassWindCompat.detachedBladeWindSpeed(nativeSpeed);
   }
}
