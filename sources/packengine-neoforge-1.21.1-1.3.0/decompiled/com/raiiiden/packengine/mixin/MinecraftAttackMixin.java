package com.raiiiden.packengine.mixin;

import com.raiiiden.packengine.client.MeleeFeedback;
import com.raiiiden.packengine.platform.Platform;
import com.raiiiden.packengine.runtime.MeleeAttacks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftAttackMixin {
   @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
   private void packengine$weaponAttack(CallbackInfoReturnable<Boolean> cir) {
      LocalPlayer self = ((Minecraft)this).player;
      if (self != null && !self.isSpectator() && MeleeAttacks.isWeapon(self.getMainHandItem())) {
         if (!self.isUsingItem() && !MeleeFeedback.isCharging()) {
            if (MeleeAttacks.canCharge(self.getMainHandItem())) {
               MeleeFeedback.startCharge();
            } else {
               Platform.get().sendMeleeAttack(0);
            }
         }

         cir.setReturnValue(false);
      }
   }

   @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
   private void packengine$noWeaponMining(boolean leftClick, CallbackInfo ci) {
      LocalPlayer self = ((Minecraft)this).player;
      if (leftClick && self != null && MeleeAttacks.isWeapon(self.getMainHandItem())) {
         ci.cancel();
      }
   }
}
