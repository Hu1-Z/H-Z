package com.moulberry.axiom.mixin.world_properties;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.axiom.world_properties.AxiomGameRules;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2344;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_1928.class_4310;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_2344.class)
public class MixinFarmBlock {
   @WrapOperation(
      method = "method_9554",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_2344;method_10125(Lnet/minecraft/class_1297;Lnet/minecraft/class_2680;Lnet/minecraft/class_1937;Lnet/minecraft/class_2338;)V"
      )
   )
   public void fallOnTurnToDirt(@Nullable class_1297 entity, class_2680 blockState, class_1937 level, class_2338 blockPos, Operation<Void> original) {
      if (!(
         level instanceof class_3218 serverLevel && !((class_4310)serverLevel.method_8450().method_20746(AxiomGameRules.RULE_DOTRAMPLEFARMLAND)).method_20753()
      )) {
         original.call(new Object[]{entity, blockState, level, blockPos});
      }
   }
}
