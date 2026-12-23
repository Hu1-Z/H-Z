package net.geforcemods.securitycraft.inventory;

import net.minecraft.world.Clearable;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class BlockEntityInventoryWrapper<T extends BlockEntity & Container> implements Container {
   private final T wrapped;
   private final AbstractContainerMenu menu;

   public BlockEntityInventoryWrapper(T wrapped, AbstractContainerMenu menu) {
      this.wrapped = wrapped;
      this.menu = menu;
   }

   public void clearContent() {
      ((Clearable)this.wrapped).clearContent();
      this.menu.slotsChanged(this.wrapped);
   }

   public int getContainerSize() {
      return this.wrapped.getContainerSize();
   }

   public boolean isEmpty() {
      return this.wrapped.isEmpty();
   }

   public ItemStack getItem(int index) {
      return this.wrapped.getItem(index);
   }

   public ItemStack removeItem(int index, int count) {
      ItemStack toReturn = this.wrapped.removeItem(index, count);
      this.menu.slotsChanged(this.wrapped);
      return toReturn;
   }

   public ItemStack removeItemNoUpdate(int index) {
      ItemStack toReturn = this.wrapped.removeItemNoUpdate(index);
      this.menu.slotsChanged(this.wrapped);
      return toReturn;
   }

   public void setItem(int index, ItemStack stack) {
      this.wrapped.setItem(index, stack);
      this.menu.slotsChanged(this.wrapped);
   }

   public void setChanged() {
      this.wrapped.setChanged();
      this.menu.slotsChanged(this.wrapped);
   }

   public boolean stillValid(Player player) {
      return this.wrapped.stillValid(player);
   }
}
