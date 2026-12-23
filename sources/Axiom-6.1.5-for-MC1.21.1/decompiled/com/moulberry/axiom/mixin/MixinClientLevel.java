package com.moulberry.axiom.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.capabilities.SpecialPlace;
import com.moulberry.axiom.displayentity.DisplayEntityManipulator;
import com.moulberry.axiom.hooks.ClientLevelExt;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1928;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_5539;
import net.minecraft.class_638;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_638.class)
public abstract class MixinClientLevel implements class_5539, ClientLevelExt {
   @Unique
   private boolean playedBlockBreakThisTick = false;

   @Shadow
   public abstract void method_31595(class_2338 var1, class_2680 var2);

   @Override
   public boolean axiom$isTimeFrozen() {
      return !((class_1937)this).method_8450().method_8355(class_1928.field_19396);
   }

   @Inject(method = "method_30092", at = @At("HEAD"))
   public void setBlock(class_2338 blockPos, class_2680 blockState, int i, int j, CallbackInfoReturnable<Boolean> cir) {
      SpecialPlace.tryCollectBlockChange((class_1937)this, blockPos, blockState);
   }

   @WrapOperation(method = "method_2945", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1297;method_36209()V"))
   public void onRemoveEntity(class_1297 instance, Operation<Void> original) {
      original.call(new Object[]{instance});
      DisplayEntityManipulator.onEntityRemoved(instance);
   }

   @ModifyReturnValue(method = "method_35752", at = @At("RETURN"))
   public class_2248 getMarkerParticleTarget(class_2248 block) {
      if (AxiomClient.isAxiomActive()) {
         if (Axiom.configuration.blockAttributes.showLightBlocks && block == class_2246.field_31037) {
            return null;
         }

         if (Axiom.configuration.blockAttributes.showCollisionMesh && block == class_2246.field_10499) {
            return null;
         }
      }

      return block;
   }

   @Inject(method = "method_8441", at = @At("HEAD"))
   public void onTick(CallbackInfo ci) {
      this.playedBlockBreakThisTick = false;
   }

   @Inject(method = "method_8444", at = @At("HEAD"), cancellable = true)
   public void onLevelEvent(@Nullable class_1657 player, int event, class_2338 blockPos, int j, CallbackInfo ci) {
      if (event == 2001 && AxiomClient.isAxiomActive()) {
         if (this.playedBlockBreakThisTick) {
            class_2680 blockState = class_2248.method_9531(j);
            this.method_31595(blockPos, blockState);
            ci.cancel();
         }

         this.playedBlockBreakThisTick = true;
      }
   }
}
