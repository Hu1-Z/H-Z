package com.moulberry.axiom.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.capabilities.ArcballCamera;
import com.moulberry.axiom.capabilities.EnhancedFlight;
import com.moulberry.axiom.capabilities.NoClip;
import com.moulberry.axiom.configuration.AxiomConfig;
import com.moulberry.axiom.configuration.FlightDirection;
import com.moulberry.axiom.editor.EditorUI;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_4050;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1657.class)
public abstract class MixinPlayerEntity extends class_1309 {
   protected MixinPlayerEntity() {
      super(null, null);
   }

   @Shadow
   public abstract void method_6091(class_243 var1);

   @Shadow
   protected abstract float method_49484();

   @WrapOperation(method = "method_5773", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1657;method_7325()Z", ordinal = 0))
   public boolean tick_isSpectator(class_1657 instance, Operation<Boolean> original) {
      return this instanceof class_746 player && NoClip.canNoClip(player) ? true : (Boolean)original.call(new Object[]{instance});
   }

   @Inject(method = "method_7318", at = @At("HEAD"), cancellable = true)
   public void updatePlayerPose(CallbackInfo ci) {
      if (this instanceof class_746 player && NoClip.canNoClip(player)) {
         this.method_18380(class_4050.field_18076);
         ci.cancel();
      }
   }

   @Inject(method = "method_49484", at = @At("HEAD"), cancellable = true)
   public void getFlyingSpeed(CallbackInfoReturnable<Float> cir) {
      if (this instanceof class_746 player) {
         if (!AxiomClient.isAxiomActive()) {
            return;
         }

         AxiomConfig.SubcategoryMovement config = Axiom.configuration.movement;
         boolean doAirplaneFlight = EditorUI.isActive() && !config.syncIngameMovementWithEditorUI
            || config.flightDirection != FlightDirection.HORIZONTAL
            || config.flightMomentum < 98;
         if (doAirplaneFlight && player.method_31549().field_7479 && !player.method_5765() && !player.method_6128()) {
            cir.setReturnValue(EnhancedFlight.getFlightSpeed(player));
         }
      }
   }

   @Inject(method = "method_6091", at = @At("HEAD"), cancellable = true)
   public void travel(class_243 movementInput, CallbackInfo ci) {
      if (this instanceof class_746 player) {
         if (!AxiomClient.isAxiomActive()) {
            return;
         }

         if (ArcballCamera.isLocked()) {
            ci.cancel();
            return;
         }

         AxiomConfig.SubcategoryMovement config = Axiom.configuration.movement;
         boolean doAirplaneFlight = EditorUI.isActive() && !config.syncIngameMovementWithEditorUI
            || config.flightDirection != FlightDirection.HORIZONTAL
            || config.flightMomentum < 98;
         if (doAirplaneFlight && player.method_31549().field_7479 && !player.method_5765() && !player.method_6128()) {
            EnhancedFlight.doFlight(player, movementInput, this.method_49484(), x$0 -> super.method_6091(x$0));
            ci.cancel();
         }
      }
   }
}
