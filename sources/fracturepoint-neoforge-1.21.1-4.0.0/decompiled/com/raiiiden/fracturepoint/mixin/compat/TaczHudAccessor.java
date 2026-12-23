package com.raiiiden.fracturepoint.mixin.compat;

import com.tacz.guns.client.gui.overlay.GunHudOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = GunHudOverlay.class, remap = false)
public interface TaczHudAccessor {
   @Accessor("cacheInventoryAmmoCount")
   static int getCacheInventoryAmmoCount() {
      throw new AssertionError();
   }

   @Accessor("cacheInventoryAmmoCount")
   static void setCacheInventoryAmmoCount(int value) {
      throw new AssertionError();
   }
}
