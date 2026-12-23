package com.raiiiden.fracturepoint.gear;

import com.raiiiden.fracturepoint.init.FPMenus;
import java.util.function.IntSupplier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class GearMenu extends AbstractContainerMenu {
   public static final int COLUMNS = 9;
   public static final int MAX_VISIBLE_ROWS = 3;
   private final ItemStack gear;
   private final GearStorage storage;
   private final int visibleRows;
   private final int totalRows;
   private int scrollRow;

   public GearMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buffer) {
      this(id, inventory, (ItemStack)ItemStack.STREAM_CODEC.decode(buffer));
   }

   public GearMenu(int id, Inventory inventory, ItemStack gear) {
      super((MenuType)FPMenus.GEAR.get(), id);
      this.gear = gear;
      this.storage = GearStorage.of(gear).orElseThrow(() -> new IllegalStateException("Gear has no storage"));
      this.totalRows = Math.max(1, (this.storage.unlockedSlots() + 9 - 1) / 9);
      this.visibleRows = Math.min(3, this.totalRows);
      Container display = new SimpleContainer(this.visibleRows * 9);

      for (int row = 0; row < this.visibleRows; row++) {
         for (int column = 0; column < 9; column++) {
            int visibleRow = row;
            int visibleColumn = column;
            this.addSlot(
               new GearMenu.StorageSlot(display, row * 9 + column, 8 + column * 18, 18 + row * 18, () -> (this.scrollRow + visibleRow) * 9 + visibleColumn)
            );
         }
      }

      int inventoryY = this.visibleRows * 18 + 31;

      for (int row = 0; row < 3; row++) {
         for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, inventoryY + row * 18));
         }
      }

      for (int column = 0; column < 9; column++) {
         this.addSlot(new Slot(inventory, column, 8 + column * 18, inventoryY + 58));
      }
   }

   public int visibleRows() {
      return this.visibleRows;
   }

   public int scrollRow() {
      return this.scrollRow;
   }

   public int maxScrollRow() {
      return Math.max(0, this.totalRows - this.visibleRows);
   }

   public void setScrollRow(int row) {
      this.scrollRow = Math.max(0, Math.min(row, this.maxScrollRow()));
   }

   public boolean isUnlocked(int storageSlot) {
      return storageSlot < this.storage.unlockedSlots();
   }

   public boolean stillValid(Player player) {
      return GearMenus.worn(player).stream().anyMatch(stack -> stack == this.gear)
         || player.getInventory().items.stream().anyMatch(stack -> stack == this.gear);
   }

   public ItemStack quickMoveStack(Player player, int index) {
      Slot slot = (Slot)this.slots.get(index);
      if (!slot.hasItem()) {
         return ItemStack.EMPTY;
      }

      ItemStack stack = slot.getItem();
      ItemStack original = stack.copy();
      int storageSlots = this.visibleRows * 9;
      if (index < storageSlots) {
         if (!this.moveItemStackTo(stack, storageSlots, this.slots.size(), true)) {
            return ItemStack.EMPTY;
         }
      } else {
         ItemStack leftover = this.storage.insert(stack);
         if (leftover.getCount() == stack.getCount()) {
            return ItemStack.EMPTY;
         }

         stack.setCount(leftover.getCount());
      }

      if (stack.isEmpty()) {
         slot.set(ItemStack.EMPTY);
      } else {
         slot.setChanged();
      }

      return original;
   }

   private class StorageSlot extends Slot {
      private final IntSupplier index;

      StorageSlot(Container display, int slot, int x, int y, IntSupplier index) {
         super(display, slot, x, y);
         this.index = index;
      }

      private boolean valid() {
         int i = this.index.getAsInt();
         return i >= 0 && i < GearMenu.this.storage.getSlots() && GearMenu.this.isUnlocked(i);
      }

      public ItemStack getItem() {
         return this.valid() ? GearMenu.this.storage.getStackInSlot(this.index.getAsInt()) : ItemStack.EMPTY;
      }

      public boolean hasItem() {
         return !this.getItem().isEmpty();
      }

      public void set(ItemStack stack) {
         if (this.valid()) {
            GearMenu.this.storage.setStackInSlot(this.index.getAsInt(), stack);
         }
      }

      public void setChanged() {
      }

      public ItemStack remove(int amount) {
         return this.valid() ? GearMenu.this.storage.extractItem(this.index.getAsInt(), amount, false) : ItemStack.EMPTY;
      }

      public boolean mayPlace(ItemStack stack) {
         return this.valid() && GearMenu.this.storage.isItemValid(this.index.getAsInt(), stack);
      }

      public int getMaxStackSize() {
         return this.valid() ? GearMenu.this.storage.getSlotLimit(this.index.getAsInt()) : 0;
      }

      public boolean isActive() {
         return this.valid();
      }
   }
}
