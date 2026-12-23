package com.raiiiden.fracturepoint.mixin.compat;

import com.raiiiden.fracturepoint.compat.tacz.TaczAmmo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.tacz.guns.client.animation.statemachine.GunAnimationStateContext", remap = false)
public abstract class TaczStateMachineMixin {
   @Shadow
   private ItemStack currentGunItem;

   @Inject(method = "hasAmmoToConsume", at = @At("HEAD"), cancellable = true, remap = false)
   private void fracturepoint$hasPouchAmmo(CallbackInfoReturnable<Boolean> cir) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null && this.currentGunItem != null && TaczAmmo.has(player, this.currentGunItem)) {
         cir.setReturnValue(true);
      }
   }
}
