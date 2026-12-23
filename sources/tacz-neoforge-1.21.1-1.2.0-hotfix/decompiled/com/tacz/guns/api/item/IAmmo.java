package com.tacz.guns.api.item;

import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public interface IAmmo {
   @Nullable
   static IAmmo getIAmmoOrNull(@Nullable ItemStack stack) {
      if (stack == null) {
         return null;
      } else {
         return stack.getItem() instanceof IAmmo iAmmo ? iAmmo : null;
      }
   }

   ResourceLocation getAmmoId(ItemStack var1);

   void setAmmoId(ItemStack var1, @Nullable ResourceLocation var2);

   boolean isAmmoOfGun(ItemStack var1, ItemStack var2);
}
