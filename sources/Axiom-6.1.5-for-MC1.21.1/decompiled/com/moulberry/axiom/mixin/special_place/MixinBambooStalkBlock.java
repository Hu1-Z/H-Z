package com.moulberry.axiom.mixin.special_place;

import com.moulberry.axiom.capabilities.SpecialPlace;
import net.minecraft.class_1750;
import net.minecraft.class_2211;
import net.minecraft.class_2246;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_2211.class)
public class MixinBambooStalkBlock {
   @Inject(method = "method_9605", at = @At("RETURN"), cancellable = true)
   public void getStateForPlacementReturn(class_1750 blockPlaceContext, CallbackInfoReturnable<class_2680> cir) {
      if (cir.getReturnValue() == null && SpecialPlace.isForcePlacing(blockPlaceContext.method_8045())) {
         cir.setReturnValue(class_2246.field_10108.method_9564());
      }
   }
}
