package com.moulberry.axiom.mixin;

import com.moulberry.axiom.capabilities.NoClip;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_4184.class)
public class MixinCamera {
   @Inject(method = "method_19318", at = @At("HEAD"), cancellable = true)
   public void getMaxZoom(float d, CallbackInfoReturnable<Float> cir) {
      if (NoClip.canNoClip(class_310.method_1551().field_1724)) {
         cir.setReturnValue(d);
      }
   }
}
