package com.moulberry.axiom.mixin.world_properties;

import com.moulberry.axiom.world_properties.AxiomGameRules;
import net.minecraft.class_1936;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_5819;
import net.minecraft.class_8170;
import net.minecraft.class_1928.class_4310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_8170.class)
public class MixinBrushableBlock {
   @Inject(method = "method_9615", at = @At("HEAD"), cancellable = true)
   public void onPlace(class_2680 blockState, class_1937 level, class_2338 blockPos, class_2680 blockState2, boolean bl, CallbackInfo ci) {
      if (level instanceof class_3218 serverLevel && !((class_4310)serverLevel.method_8450().method_20746(AxiomGameRules.RULE_DOBLOCKGRAVITY)).method_20753()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_9559", at = @At("HEAD"), cancellable = true)
   public void updateShape(
      class_2680 blockState,
      class_2350 direction,
      class_2680 blockState2,
      class_1936 levelAccessor,
      class_2338 blockPos,
      class_2338 blockPos2,
      CallbackInfoReturnable<class_2680> cir
   ) {
      if (levelAccessor instanceof class_3218 serverLevel
         && !((class_4310)serverLevel.method_8450().method_20746(AxiomGameRules.RULE_DOBLOCKGRAVITY)).method_20753()) {
         cir.setReturnValue(blockState);
      }
   }

   @Inject(
      method = "method_9588",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1540;method_40005(Lnet/minecraft/class_1937;Lnet/minecraft/class_2338;Lnet/minecraft/class_2680;)Lnet/minecraft/class_1540;",
         shift = Shift.BEFORE
      ),
      cancellable = true
   )
   public void tick(class_2680 blockState, class_3218 serverLevel, class_2338 blockPos, class_5819 randomSource, CallbackInfo ci) {
      if (!((class_4310)serverLevel.method_8450().method_20746(AxiomGameRules.RULE_DOBLOCKGRAVITY)).method_20753()) {
         ci.cancel();
      }
   }
}
