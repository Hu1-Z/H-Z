package com.moulberry.axiom.mixin;

import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_638;
import net.minecraft.class_702;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_702.class)
public class MixinParticleEngine {
   @Shadow
   protected class_638 field_3834;

   @Inject(method = "method_3054", at = @At("HEAD"), cancellable = true)
   public void crack(class_2338 blockPos, class_2350 direction, CallbackInfo ci) {
      class_2680 blockState = this.field_3834.method_8320(blockPos);
      class_265 shape = blockState.method_26218(this.field_3834, blockPos);
      if (shape == class_259.method_1073()) {
         ci.cancel();
      }
   }
}
