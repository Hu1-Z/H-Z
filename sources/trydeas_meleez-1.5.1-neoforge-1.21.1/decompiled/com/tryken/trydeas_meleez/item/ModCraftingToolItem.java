package com.tryken.trydeas_meleez.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;

public class ModCraftingToolItem extends Item {
   public ModCraftingToolItem(Properties properties) {
      super(properties);
   }

   public boolean hasCraftingRemainingItem(ItemStack stack) {
      return true;
   }

   public ItemStack getCraftingRemainingItem(ItemStack stack) {
      ItemStack damagedStack = stack.copy();
      if (damagedStack.isDamageableItem()) {
         int newDamage = damagedStack.getDamageValue() + 1;
         if (newDamage < damagedStack.getMaxDamage()) {
            damagedStack.setDamageValue(newDamage);
            return damagedStack;
         }
      }

      return ItemStack.EMPTY;
   }
}
