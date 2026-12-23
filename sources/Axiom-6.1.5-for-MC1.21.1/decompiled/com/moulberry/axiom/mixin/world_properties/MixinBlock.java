package com.moulberry.axiom.mixin.world_properties;

import com.moulberry.axiom.world_properties.AxiomGameRules;
import net.minecraft.class_1297;
import net.minecraft.class_1799;
import net.minecraft.class_1936;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_1928.class_4310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_2248.class)
public class MixinBlock {
   @Inject(method = "method_9497(Lnet/minecraft/class_2680;Lnet/minecraft/class_1937;Lnet/minecraft/class_2338;)V", at = @At("HEAD"), cancellable = true)
   private static void dropResources(class_2680 blockState, class_1937 level, class_2338 blockPos, CallbackInfo ci) {
      if (level instanceof class_3218 serverLevel && !((class_4310)serverLevel.method_8450().method_20746(AxiomGameRules.RULE_DOBLOCKDROPS)).method_20753()) {
         ci.cancel();
      }
   }

   @Inject(
      method = "method_9610(Lnet/minecraft/class_2680;Lnet/minecraft/class_1936;Lnet/minecraft/class_2338;Lnet/minecraft/class_2586;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private static void dropResources(class_2680 blockState, class_1936 levelAccessor, class_2338 blockPos, class_2586 blockEntity, CallbackInfo ci) {
      if (levelAccessor instanceof class_3218 serverLevel
         && !((class_4310)serverLevel.method_8450().method_20746(AxiomGameRules.RULE_DOBLOCKDROPS)).method_20753()) {
         ci.cancel();
      }
   }

   @Inject(
      method = "method_9511(Lnet/minecraft/class_2680;Lnet/minecraft/class_1937;Lnet/minecraft/class_2338;Lnet/minecraft/class_2586;Lnet/minecraft/class_1297;Lnet/minecraft/class_1799;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private static void dropResources(
      class_2680 blockState, class_1937 level, class_2338 blockPos, class_2586 blockEntity, class_1297 entity, class_1799 itemStack, CallbackInfo ci
   ) {
      if (level instanceof class_3218 serverLevel && !((class_4310)serverLevel.method_8450().method_20746(AxiomGameRules.RULE_DOBLOCKDROPS)).method_20753()) {
         ci.cancel();
      }
   }
}
