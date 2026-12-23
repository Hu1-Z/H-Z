package com.moulberry.axiom.mixin.special_place;

import com.moulberry.axiom.capabilities.SpecialPlace;
import net.minecraft.class_1750;
import net.minecraft.class_2282;
import net.minecraft.class_2350;
import net.minecraft.class_2383;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_2282.class)
public class MixinCocoaBlock {
   @Inject(method = "method_9605", at = @At("RETURN"), cancellable = true)
   public void getStateForPlacementReturn(class_1750 blockPlaceContext, CallbackInfoReturnable<class_2680> cir) {
      if (cir.getReturnValue() == null && SpecialPlace.isForcePlacing(blockPlaceContext.method_8045())) {
         class_2680 blockState = ((class_2282)this).method_9564();

         for (class_2350 direction : blockPlaceContext.method_7718()) {
            if (direction.method_10166().method_10179()) {
               cir.setReturnValue((class_2680)blockState.method_11657(class_2383.field_11177, direction));
               return;
            }
         }
      }
   }
}
