package com.moulberry.axiom.mixin.special_place;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.StaticValues;
import com.moulberry.axiom.capabilities.SpecialPlace;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1936;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3726;
import net.minecraft.class_3727;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import net.minecraft.class_4970.class_4971;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_4971.class)
public abstract class MixinBlockStateBase {
   @Shadow
   protected abstract class_2680 method_26233();

   @Inject(method = "method_26191", at = @At("HEAD"), cancellable = true)
   public void updateShapeHead(
      class_2350 direction, class_2680 blockState, class_1936 levelAccessor, class_2338 blockPos, class_2338 blockPos2, CallbackInfoReturnable<class_2680> cir
   ) {
      if (SpecialPlace.isCancellingUpdates(levelAccessor)) {
         cir.setReturnValue(this.method_26233());
      }
   }

   @Inject(method = "method_26191", at = @At("RETURN"), cancellable = true)
   public void updateShapeRet(
      class_2350 direction, class_2680 blockState, class_1936 levelAccessor, class_2338 blockPos, class_2338 blockPos2, CallbackInfoReturnable<class_2680> cir
   ) {
      if (SpecialPlace.isSpecialPlacing(levelAccessor)) {
         class_2680 currentState = this.method_26233();
         class_2680 vanillaUpdatedShape = (class_2680)cir.getReturnValue();
         if (vanillaUpdatedShape != currentState) {
            if (SpecialPlace.isCancellingUpdates(levelAccessor)) {
               cir.setReturnValue(currentState);
            } else {
               CustomBlockState customBlockState = ServerCustomBlocks.getCustomStateFor(currentState);
               if (customBlockState != null && customBlockState.getCustomBlock().axiom$preventShapeUpdates()) {
                  SpecialPlace.markCustomShapeUpdated(levelAccessor, blockPos);
                  cir.setReturnValue(currentState);
               }
            }
         }
      }
   }

   @Inject(method = "method_55781", at = @At("HEAD"))
   public void useWithoutItemHead(class_1937 level, class_1657 player, class_3965 res, CallbackInfoReturnable<class_1269> cir) {
      if (SpecialPlace.isUseWithoutItemCancellable(level)) {
         SpecialPlace.startDoingUseWithoutItem();
      }
   }

   @Inject(method = "method_55781", at = @At("RETURN"), cancellable = true)
   public void useWithoutItemReturn(class_1937 level, class_1657 player, class_3965 res, CallbackInfoReturnable<class_1269> cir) {
      if (SpecialPlace.isDoingUseWithoutItemChanges(level)) {
         class_1269 previousResult = (class_1269)cir.getReturnValue();
         if (previousResult != null && previousResult.method_23665()) {
            if (Axiom.configuration.blockAttributes.preventInteractions && player.method_5998(class_1268.field_5808).method_7909() instanceof class_1747) {
               SpecialPlace.markPreventedDefaultInteraction(level);
               SpecialPlace.finishDoingUseWithoutItem(level);
               cir.setReturnValue(class_1269.field_5811);
               return;
            }

            CustomBlockState customBlockState = ServerCustomBlocks.getCustomStateFor(this.method_26233());
            if (customBlockState != null && customBlockState.getCustomBlock().axiom$preventRightClickInteraction()) {
               SpecialPlace.markPreventedDefaultInteraction(level);
               SpecialPlace.finishDoingUseWithoutItem(level);
               cir.setReturnValue(class_1269.field_5811);
               return;
            }
         }

         SpecialPlace.finishDoingUseWithoutItem(level);
      }
   }

   @ModifyReturnValue(
      method = "method_26172(Lnet/minecraft/class_1922;Lnet/minecraft/class_2338;Lnet/minecraft/class_3726;)Lnet/minecraft/class_265;",
      at = @At("RETURN")
   )
   public class_265 getShape(class_265 shape, @Local(argsOnly = true) class_3726 context) {
      return StaticValues.gameHasTicked
            && AxiomClient.isAxiomActive()
            && Axiom.configuration.blockAttributes.expandHitboxesToFullCube
            && context instanceof class_3727 entityCollisionContext
            && entityCollisionContext.method_32480() instanceof class_746
            && !shape.method_1110()
         ? class_259.method_1077()
         : shape;
   }
}
