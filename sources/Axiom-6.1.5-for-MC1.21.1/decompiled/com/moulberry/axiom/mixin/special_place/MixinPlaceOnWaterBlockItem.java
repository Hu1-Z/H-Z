package com.moulberry.axiom.mixin.special_place;

import com.moulberry.axiom.capabilities.SpecialPlace;
import net.minecraft.class_1269;
import net.minecraft.class_1747;
import net.minecraft.class_1838;
import net.minecraft.class_1841;
import net.minecraft.class_2248;
import net.minecraft.class_3965;
import net.minecraft.class_1792.class_1793;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1841.class)
public class MixinPlaceOnWaterBlockItem extends class_1747 {
   public MixinPlaceOnWaterBlockItem(class_2248 block, class_1793 properties) {
      super(block, properties);
   }

   @Inject(method = "method_7884", at = @At("HEAD"), cancellable = true)
   public void useOn(class_1838 useOnContext, CallbackInfoReturnable<class_1269> cir) {
      if (SpecialPlace.isForcePlacing(useOnContext.method_8045())) {
         class_3965 blockHitResult = class_1841.method_7872(useOnContext.method_8045(), useOnContext.method_8036(), class_242.field_1345);
         if (blockHitResult.method_17783() == class_240.field_1333 || blockHitResult.method_17777().equals(useOnContext.method_8037())) {
            cir.setReturnValue(super.method_7884(useOnContext));
         }
      }
   }
}
