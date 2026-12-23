package com.raiiiden.fracturepoint.mixin.compat;

import com.raiiiden.fracturepoint.client.render.ShieldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "com.tacz.guns.client.event.CameraSetupEvent", remap = false)
public abstract class TaczShieldRecoilMixin {
   @ModifyArg(
      method = "initialCameraRecoil",
      remap = false,
      at = @At(
         value = "INVOKE",
         remap = false,
         target = "Lcom/tacz/guns/resource/pojo/data/gun/GunRecoil;genPitchSplineFunction(F)Lorg/apache/commons/math3/analysis/polynomials/PolynomialSplineFunction;"
      )
   )
   private static float fracturepoint$shieldPitch(float modifier) {
      return modifier * ShieldView.recoil(1.6F, 0.75F);
   }

   @ModifyArg(
      method = "initialCameraRecoil",
      remap = false,
      at = @At(
         value = "INVOKE",
         remap = false,
         target = "Lcom/tacz/guns/resource/pojo/data/gun/GunRecoil;genYawSplineFunction(F)Lorg/apache/commons/math3/analysis/polynomials/PolynomialSplineFunction;"
      )
   )
   private static float fracturepoint$shieldYaw(float modifier) {
      return modifier * ShieldView.recoil(2.0F, 1.5F);
   }
}
