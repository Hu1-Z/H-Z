package com.moulberry.axiom.mixin.world_properties;

import com.moulberry.axiom.world_properties.AxiomGameRules;
import net.minecraft.class_1263;
import net.minecraft.class_1264;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2371;
import net.minecraft.class_3218;
import net.minecraft.class_1928.class_4310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1264.class)
public class MixinContainers {
   @Inject(method = "method_5451(Lnet/minecraft/class_1937;Lnet/minecraft/class_2338;Lnet/minecraft/class_1263;)V", at = @At("HEAD"), cancellable = true)
   private static void dropContents(class_1937 level, class_2338 blockPos, class_1263 container, CallbackInfo ci) {
      if (level instanceof class_3218 serverLevel && !((class_4310)serverLevel.method_8450().method_20746(AxiomGameRules.RULE_DOBLOCKDROPS)).method_20753()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_17349(Lnet/minecraft/class_1937;Lnet/minecraft/class_2338;Lnet/minecraft/class_2371;)V", at = @At("HEAD"), cancellable = true)
   private static void dropContents(class_1937 level, class_2338 blockPos, class_2371<class_1799> nonNullList, CallbackInfo ci) {
      if (level instanceof class_3218 serverLevel && !((class_4310)serverLevel.method_8450().method_20746(AxiomGameRules.RULE_DOBLOCKDROPS)).method_20753()) {
         ci.cancel();
      }
   }
}
