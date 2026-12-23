package net.geforcemods.securitycraft.inventory;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

public class ExtractOnlyItemStackHandler extends ItemStackHandler {
   public ExtractOnlyItemStackHandler(NonNullList<ItemStack> stacks) {
      super(stacks);
   }

   public void setStackInSlot(int slot, ItemStack stack) {
   }

   public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
      return stack;
   }

   public boolean isItemValid(int slot, ItemStack stack) {
      return false;
   }
}
