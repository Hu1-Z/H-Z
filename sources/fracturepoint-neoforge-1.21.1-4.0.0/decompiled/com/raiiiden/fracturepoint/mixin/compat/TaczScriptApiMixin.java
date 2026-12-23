package com.raiiiden.fracturepoint.mixin.compat;

import com.raiiiden.fracturepoint.compat.tacz.TaczAmmo;
import com.raiiiden.fracturepoint.item.FsbShieldItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.tacz.guns.item.ModernKineticGunScriptAPI", remap = false)
public abstract class TaczScriptApiMixin {
   @Shadow
   protected abstract LivingEntity getShooter();

   @Shadow
   protected abstract ItemStack getItemStack();

   @Inject(method = "hasAmmoToConsume", at = @At("HEAD"), cancellable = true, remap = false)
   private void fracturepoint$hasPouchAmmo(CallbackInfoReturnable<Boolean> cir) {
      ItemStack gun = this.getItemStack();
      if (this.getShooter() instanceof Player player && gun != null && TaczAmmo.has(player, gun)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "consumeAmmoFromPlayer", at = @At("RETURN"), cancellable = true, remap = false)
   private void fracturepoint$consumeFromPouches(int needed, CallbackInfoReturnable<Integer> cir) {
      int consumed = (Integer)cir.getReturnValue();
      ItemStack gun = this.getItemStack();
      if (consumed < needed && needed > 0 && gun != null && this.getShooter() instanceof Player player) {
         int extra = TaczAmmo.extract(player, gun, needed - consumed);
         if (extra > 0) {
            cir.setReturnValue(consumed + extra);
         }
      }
   }

   @ModifyArg(method = "shootOnce", remap = false, at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F", remap = false), index = 1)
   private float fracturepoint$shieldSpread(float inaccuracy) {
      LivingEntity shooter = this.getShooter();
      return shooter != null && !FsbShieldItem.carried(shooter).isEmpty() ? inaccuracy * 1.6F + 0.35F : inaccuracy;
   }
}
