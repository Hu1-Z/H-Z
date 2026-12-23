package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.compat.GrassierGrassWindCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.leonardoinc22.shortgrass.client.render.GrassShaderUniforms", remap = false)
public abstract class GrassierGrassShaderWindMixin {
   @Shadow(remap = false)
   private static float currentWindX;
   @Shadow(remap = false)
   private static float currentWindZ;
   @Shadow(remap = false)
   private static float currentWindSpeed;

   @ModifyArg(
      method = "updateFrameState",
      at = @At(value = "INVOKE", target = "Lcom/leonardoinc22/shortgrass/client/render/GrassShaderUniforms;updateWindAnimation(FFFF)V", remap = false),
      index = 1,
      require = 0,
      remap = false
   )
   private static float livingwind$feedGrassWindX(float nativeDirectionX) {
      return GrassierGrassWindCompat.active() ? GrassierGrassWindCompat.directionX() : nativeDirectionX;
   }

   @ModifyArg(
      method = "updateFrameState",
      at = @At(value = "INVOKE", target = "Lcom/leonardoinc22/shortgrass/client/render/GrassShaderUniforms;updateWindAnimation(FFFF)V", remap = false),
      index = 2,
      require = 0,
      remap = false
   )
   private static float livingwind$feedGrassWindZ(float nativeDirectionZ) {
      return GrassierGrassWindCompat.active() ? GrassierGrassWindCompat.directionZ() : nativeDirectionZ;
   }

   @ModifyArg(
      method = "updateFrameState",
      at = @At(value = "INVOKE", target = "Lcom/leonardoinc22/shortgrass/client/render/GrassShaderUniforms;updateWindAnimation(FFFF)V", remap = false),
      index = 3,
      require = 0,
      remap = false
   )
   private static float livingwind$feedGrassStrength(float nativeStrength) {
      return GrassierGrassWindCompat.active() ? GrassierGrassWindCompat.bladeWindStrength() : nativeStrength;
   }

   @Inject(method = "updateFrameState", at = @At("RETURN"), require = 0, remap = false)
   private static void livingwind$shareGrassWind(CallbackInfo ci) {
      if (GrassierGrassWindCompat.active()) {
         currentWindX = GrassierGrassWindCompat.directionX();
         currentWindZ = GrassierGrassWindCompat.directionZ();
         currentWindSpeed = GrassierGrassWindCompat.bladeWindStrength();
      }
   }

   @ModifyConstant(method = "updateWindAnimation", constant = @Constant(floatValue = 0.005F), require = 0, remap = false)
   private static float livingwind$waveScrollSpeed(float original) {
      return GrassierGrassWindCompat.noiseScrollCoefficient(original);
   }
}
