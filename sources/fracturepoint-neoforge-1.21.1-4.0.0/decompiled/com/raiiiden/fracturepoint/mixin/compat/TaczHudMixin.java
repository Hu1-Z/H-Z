package com.raiiiden.fracturepoint.mixin.compat;

import com.raiiiden.fracturepoint.compat.tacz.TaczAmmo;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gameplay.ClientAmmoCount;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ClientAmmoCount.class, remap = false)
public class TaczHudMixin {
   @Inject(method = "get", at = @At("RETURN"), cancellable = true, remap = false)
   private static void fracturepoint$countPouchAmmo(LocalPlayer player, ItemStack gun, IGun iGun, CallbackInfoReturnable<Integer> cir) {
      if (IGunOperator.fromLivingEntity(player).needCheckAmmo() && !iGun.useDummyAmmo(gun)) {
         int pouch = TaczAmmo.count(player, gun);
         if (pouch > 0) {
            cir.setReturnValue(Math.min((Integer)cir.getReturnValue() + pouch, 9999));
         }
      }
   }
}
