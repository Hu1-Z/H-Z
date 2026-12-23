package com.raiiiden.fracturepoint.compat.tacz;

import com.raiiiden.fracturepoint.gear.GearStorage;
import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAmmoBox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class TaczAmmo {
   private TaczAmmo() {
   }

   public static int count(Player player, ItemStack gun) {
      int total = 0;

      for (GearStorage storage : GearStorage.ammoSources(player)) {
         for (int i = 0; i < storage.getSlots(); i++) {
            ItemStack stack = storage.getStackInSlot(i);
            if (stack.getItem() instanceof IAmmo ammo && ammo.isAmmoOfGun(gun, stack)) {
               total += stack.getCount();
            } else if (stack.getItem() instanceof IAmmoBox box && box.isAmmoBoxOfGun(gun, stack)) {
               total += box.getAmmoCount(stack);
            }
         }
      }

      return total;
   }

   public static boolean has(Player player, ItemStack gun) {
      return count(player, gun) > 0;
   }

   public static int extract(Player player, ItemStack gun, int needed) {
      int taken = 0;

      for (GearStorage storage : GearStorage.ammoSources(player)) {
         for (int i = 0; i < storage.getSlots() && taken < needed; i++) {
            ItemStack stack = storage.getStackInSlot(i);
            if (stack.getItem() instanceof IAmmo ammo && ammo.isAmmoOfGun(gun, stack)) {
               taken += storage.extractItem(i, needed - taken, false).getCount();
            } else if (stack.getItem() instanceof IAmmoBox box && box.isAmmoBoxOfGun(gun, stack)) {
               int inBox = box.getAmmoCount(stack);
               int take = Math.min(inBox, needed - taken);
               if (take > 0) {
                  ItemStack updated = stack.copy();
                  box.setAmmoCount(updated, inBox - take);
                  if (inBox - take <= 0) {
                     box.setAmmoId(updated, DefaultAssets.EMPTY_AMMO_ID);
                  }

                  storage.setStackInSlot(i, updated);
                  taken += take;
               }
            }
         }
      }

      return taken;
   }
}
