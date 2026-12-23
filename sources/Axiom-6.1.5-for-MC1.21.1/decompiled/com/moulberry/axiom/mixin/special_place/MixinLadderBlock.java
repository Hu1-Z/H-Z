package com.moulberry.axiom.mixin.special_place;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.axiom.capabilities.SpecialPlace;
import net.minecraft.class_1750;
import net.minecraft.class_2350;
import net.minecraft.class_2383;
import net.minecraft.class_2399;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_3610;
import net.minecraft.class_3612;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_2399.class)
public class MixinLadderBlock {
   @ModifyReturnValue(method = "method_9605", at = @At("RETURN"))
   public class_2680 getStateForPlacementReturn(class_2680 blockState, @Local(argsOnly = true) class_1750 blockPlaceContext) {
      if (blockState == null && SpecialPlace.isForcePlacing(blockPlaceContext.method_8045())) {
         class_3610 fluidState = blockPlaceContext.method_8045().method_8316(blockPlaceContext.method_8037());
         blockState = (class_2680)((class_2399)this).method_9564().method_11657(class_2741.field_12508, fluidState.method_15772() == class_3612.field_15910);

         for (class_2350 direction : blockPlaceContext.method_7718()) {
            if (direction.method_10166().method_10179()) {
               return (class_2680)blockState.method_11657(class_2383.field_11177, direction.method_10153());
            }
         }
      }

      return blockState;
   }
}
