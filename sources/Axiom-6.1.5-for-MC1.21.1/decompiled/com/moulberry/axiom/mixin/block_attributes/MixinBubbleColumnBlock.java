package com.moulberry.axiom.mixin.block_attributes;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.StaticValues;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2404;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3726;
import net.minecraft.class_3727;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_2404.class)
public class MixinBubbleColumnBlock {
   @Inject(method = "method_9530", at = @At("HEAD"), cancellable = true)
   public void getShape(class_2680 blockState, class_1922 blockGetter, class_2338 blockPos, class_3726 context, CallbackInfoReturnable<class_265> cir) {
      if (StaticValues.gameHasTicked
         && AxiomClient.isAxiomActive()
         && Axiom.configuration.blockAttributes.makeFluidHitboxesSolid
         && context instanceof class_3727 entityCollisionContext
         && entityCollisionContext.method_32480() instanceof class_746) {
         cir.setReturnValue(class_259.method_1077());
      }
   }
}
