package com.moulberry.axiom.mixin;

import com.moulberry.axiom.GeneralGameFeatures;
import com.moulberry.axiom.capabilities.ArcballCamera;
import com.moulberry.axiom.capabilities.FastPlace;
import com.moulberry.axiom.capabilities.ReplaceMode;
import com.moulberry.axiom.capabilities.SpecialPlace;
import com.moulberry.axiom.capabilities.Tinker;
import com.moulberry.axiom.editor.EditorUI;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1934;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_5552;
import net.minecraft.class_636;
import net.minecraft.class_638;
import net.minecraft.class_7204;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_636.class)
public abstract class MixinMultiPlayerGameMode {
   @Shadow
   private int field_3716;
   @Shadow
   @Final
   private class_310 field_3712;
   @Shadow
   private class_1934 field_3719;

   @Shadow
   protected abstract void method_41931(class_638 var1, class_7204 var2);

   @Shadow
   protected abstract class_1269 method_41934(class_746 var1, class_1268 var2, class_3965 var3);

   @Shadow
   public abstract boolean method_2899(class_2338 var1);

   @Inject(method = "method_2928", at = @At("HEAD"), cancellable = true)
   public void isAlwaysFlying(CallbackInfoReturnable<Boolean> cir) {
      if (ArcballCamera.isLocked() || EditorUI.isActive()) {
         cir.setReturnValue(true);
      }
   }

   @Inject(
      method = "method_2896",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_636;method_41931(Lnet/minecraft/class_638;Lnet/minecraft/class_7204;)V", shift = Shift.BEFORE),
      cancellable = true
   )
   public void performUseItemOn(class_746 localPlayer, class_1268 interactionHand, class_3965 blockHitResult, CallbackInfoReturnable<class_1269> cir) {
      class_1269 result = GeneralGameFeatures.handleUseCustomItemOn(localPlayer, interactionHand, blockHitResult);
      if (result != class_1269.field_5811) {
         cir.setReturnValue(result);
      } else {
         result = ReplaceMode.performUseItemOn(localPlayer, interactionHand, blockHitResult);
         if (result != class_1269.field_5811) {
            cir.setReturnValue(result);
         } else {
            result = Tinker.performUseItemOn(localPlayer, interactionHand, blockHitResult);
            if (result != class_1269.field_5811) {
               cir.setReturnValue(result);
               FastPlace.disableTemporarily();
            } else {
               result = SpecialPlace.performUseItemOn(localPlayer, interactionHand, blockHitResult, this::method_41934);
               if (result != class_1269.field_5811) {
                  cir.setReturnValue(result);
               }
            }
         }
      }
   }

   @Inject(
      method = {"method_2910", "method_2902"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_636;method_41931(Lnet/minecraft/class_638;Lnet/minecraft/class_7204;)V",
         shift = Shift.BEFORE,
         ordinal = 0
      ),
      cancellable = true
   )
   public void startDestroyBlock(class_2338 blockPos, class_2350 direction, CallbackInfoReturnable<Boolean> cir) {
      if (!this.field_3712.field_1724.method_21701(this.field_3712.field_1687, blockPos, this.field_3719)) {
         class_638 level = this.field_3712.field_1687;
         class_2680 blockState = level.method_8320(blockPos);
         if (this.field_3712.field_1724.method_6047().method_7909().method_7885(blockState, level, blockPos, this.field_3712.field_1724)) {
            class_2248 block = blockState.method_26204();
            if (!(block instanceof class_5552) || this.field_3712.field_1724.method_7338()) {
               if (!blockState.method_26215()) {
                  class_3965 blockHitResult = (class_3965)class_310.method_1551().field_1765;
                  if (Tinker.startDestroyBlockCreative(blockHitResult)) {
                     this.field_3716 = 5;
                     cir.setReturnValue(true);
                  } else {
                     if (SpecialPlace.destroyBlock(this.field_3712.field_1687, blockPos, direction, this::method_2899)) {
                        this.field_3716 = 5;
                        cir.setReturnValue(true);
                     }
                  }
               }
            }
         }
      }
   }
}
