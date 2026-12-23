package com.tacz.guns.inventory;

import net.minecraft.world.item.ItemStack;

public record AmmoStorageEntry(int id, ItemStack sample, long count, long remainingCapacity) {
   public AmmoStorageEntry {
      sample = sample.copyWithCount(1);
   }
}
