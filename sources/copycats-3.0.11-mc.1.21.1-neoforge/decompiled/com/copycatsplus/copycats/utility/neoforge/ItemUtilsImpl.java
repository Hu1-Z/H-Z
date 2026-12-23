package com.copycatsplus.copycats.utility.neoforge;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

public class ItemUtilsImpl {
   public static ItemStack copyStackWithSize(ItemStack itemStack, int size) {
      return itemStack.copyWithCount(size);
   }

   public static Tag serializeNBT(ItemStack stack, Provider registries) {
      return stack.saveOptional(registries);
   }
}
