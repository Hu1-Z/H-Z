package net.luckystudio.cozyhome.block.util.interfaces;

import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface ImplementedInventory extends Container {
   NonNullList<ItemStack> getInventoryItems();

   static ImplementedInventory of(NonNullList<ItemStack> items) {
      return () -> items;
   }

   static ImplementedInventory ofSize(int size) {
      return of(NonNullList.withSize(size, ItemStack.EMPTY));
   }

   default int getContainerSize() {
      return this.getInventoryItems().size();
   }

   default boolean isEmpty() {
      for (int i = 0; i < this.getContainerSize(); i++) {
         ItemStack stack = this.getItem(i);
         if (!stack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   default ItemStack getItem(int slot) {
      return (ItemStack)this.getInventoryItems().get(slot);
   }

   default ItemStack removeItem(int slot, int count) {
      ItemStack result = ContainerHelper.removeItem(this.getInventoryItems(), slot, count);
      if (!result.isEmpty()) {
         this.setChanged();
      }

      return result;
   }

   default ItemStack removeItemNoUpdate(int slot) {
      return ContainerHelper.takeItem(this.getInventoryItems(), slot);
   }

   default void setItem(int slot, ItemStack stack) {
      this.getInventoryItems().set(slot, stack);
      if (stack.getCount() > stack.getMaxStackSize()) {
         stack.setCount(stack.getMaxStackSize());
      }
   }

   default void clearContent() {
      this.getInventoryItems().clear();
   }

   default void setChanged() {
   }

   default boolean stillValid(Player player) {
      return true;
   }
}
