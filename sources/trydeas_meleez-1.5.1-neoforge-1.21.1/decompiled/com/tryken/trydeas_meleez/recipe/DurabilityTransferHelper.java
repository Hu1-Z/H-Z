package com.tryken.trydeas_meleez.recipe;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;

public class DurabilityTransferHelper {
   public static void transferDamageFromCraftingGrid(CraftingInput input, ItemStack result) {
      if (!result.isEmpty() && result.isDamageableItem()) {
         double maxDamageRatio = 0.0;
         ItemStack primarySource = ItemStack.EMPTY;

         for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty() && stack.isDamageableItem() && !stack.hasCraftingRemainingItem()) {
               if (primarySource.isEmpty()) {
                  primarySource = stack;
               }

               int maxDamage = stack.getMaxDamage();
               if (maxDamage > 0 && stack.getDamageValue() > 0) {
                  double ratio = (double)stack.getDamageValue() / maxDamage;
                  if (ratio > maxDamageRatio) {
                     maxDamageRatio = ratio;
                     primarySource = stack;
                  }
               }
            }
         }

         if (maxDamageRatio > 0.0) {
            int newDamage = (int)Math.round(maxDamageRatio * result.getMaxDamage());
            newDamage = Math.min(result.getMaxDamage() - 1, Math.max(1, newDamage));
            result.setDamageValue(newDamage);
         }

         if (!primarySource.isEmpty() && primarySource.has(DataComponents.CUSTOM_NAME)) {
            result.set(DataComponents.CUSTOM_NAME, (Component)primarySource.get(DataComponents.CUSTOM_NAME));
         }
      }
   }

   public static void applyDurabilityTransfer(ItemStack result, CraftingInput input) {
      transferDamageFromCraftingGrid(input, result);
   }
}
