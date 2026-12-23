package com.moulberry.axiom.mixin.special_place;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.axiom.capabilities.SpecialPlace;
import net.minecraft.class_1750;
import net.minecraft.class_2248;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_3610;
import net.minecraft.class_3612;
import net.minecraft.class_3749;
import net.minecraft.class_2350.class_2351;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_3749.class)
public class MixinLanternBlock {
   @ModifyReturnValue(method = "method_9605", at = @At("RETURN"))
   public class_2680 getStateForPlacementReturn(class_2680 blockState, @Local(argsOnly = true) class_1750 blockPlaceContext) {
      if (blockState == null && SpecialPlace.isForcePlacing(blockPlaceContext.method_8045())) {
         blockState = ((class_2248)this).method_9564();
         if (blockPlaceContext.method_8038().method_10166() == class_2351.field_11052) {
            blockState = (class_2680)blockState.method_11657(class_2741.field_16561, true);
         }

         class_3610 fluidState = blockPlaceContext.method_8045().method_8316(blockPlaceContext.method_8037());
         return (class_2680)blockState.method_11657(class_2741.field_12508, fluidState.method_15772() == class_3612.field_15910);
      } else {
         return blockState;
      }
   }
}
