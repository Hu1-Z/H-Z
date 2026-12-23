package com.raiiiden.fracturepoint.mixin.compat;

import com.raiiiden.fracturepoint.compat.tacz.TaczAmmo;
import com.tacz.guns.client.gui.overlay.GunHudOverlay;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GunHudOverlay.class, remap = false)
public class TaczHudLegacyMixin {
   @Inject(method = "handleInventoryAmmo", at = @At("RETURN"), remap = false)
   private static void fracturepoint$countPouchAmmo(ItemStack gun, Inventory inventory, CallbackInfo ci) {
      int pouch = TaczAmmo.count(inventory.player, gun);
      if (pouch > 0) {
         TaczHudAccessor.setCacheInventoryAmmoCount(TaczHudAccessor.getCacheInventoryAmmoCount() + pouch);
      }
   }
}
