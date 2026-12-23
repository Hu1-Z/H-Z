package com.concorddeco.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CrateMenu extends AbstractContainerMenu {
   public static final int PAGE_ROWS = 6;
   public static final int PAGE_SIZE = 54;
   public static final int PREVIOUS_PAGE = 0;
   public static final int NEXT_PAGE = 1;
   private final Container container;
   private final int pages;
   private final DataSlot page = DataSlot.standalone();

   public CrateMenu(int id, Inventory inventory, FriendlyByteBuf data) {
      this(id, inventory, new SimpleContainer(data.readVarInt() * 9));
   }

   public CrateMenu(int id, Inventory inventory, Container container) {
      super(ModMenus.CRATE.get(), id);
      this.container = container;
      this.pages = Math.max(1, (container.getContainerSize() + 54 - 1) / 54);
      container.startOpen(inventory.player);

      for (int row = 0; row < 6; row++) {
         for (int column = 0; column < 9; column++) {
            this.addSlot(new CrateMenu.PageSlot(row * 9 + column, 8 + column * 18, 18 + row * 18));
         }
      }

      int below = 36;

      for (int row = 0; row < 3; row++) {
         for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 103 + row * 18 + below));
         }
      }

      for (int column = 0; column < 9; column++) {
         this.addSlot(new Slot(inventory, column, 8 + column * 18, 161 + below));
      }

      this.addDataSlot(this.page);
   }

   public int page() {
      return this.page.get();
   }

   public int pages() {
      return this.pages;
   }

   public boolean clickMenuButton(Player player, int id) {
      int turned = this.page.get() + (id == 1 ? 1 : (id == 0 ? -1 : 0));
      if (turned >= 0 && turned < this.pages) {
         this.page.set(turned);
         return true;
      } else {
         return false;
      }
   }

   public ItemStack quickMoveStack(Player player, int index) {
      Slot slot = (Slot)this.slots.get(index);
      if (!slot.hasItem()) {
         return ItemStack.EMPTY;
      }

      ItemStack stack = slot.getItem();
      ItemStack original = stack.copy();
      boolean moved = index < 54 ? this.moveItemStackTo(stack, 54, this.slots.size(), true) : this.moveItemStackTo(stack, 0, 54, false);
      if (!moved) {
         return ItemStack.EMPTY;
      }

      if (stack.isEmpty()) {
         slot.setByPlayer(ItemStack.EMPTY);
      } else {
         slot.setChanged();
      }

      return original;
   }

   public boolean stillValid(Player player) {
      return this.container.stillValid(player);
   }

   public void removed(Player player) {
      super.removed(player);
      this.container.stopOpen(player);
   }

   private final class PageSlot extends Slot {
      private final int onPage;

      PageSlot(int onPage, int x, int y) {
         super(CrateMenu.this.container, onPage, x, y);
         this.onPage = onPage;
      }

      public int getContainerSlot() {
         return CrateMenu.this.page.get() * 54 + this.onPage;
      }

      public boolean isActive() {
         return this.getContainerSlot() < this.container.getContainerSize();
      }

      public ItemStack getItem() {
         return this.isActive() ? this.container.getItem(this.getContainerSlot()) : ItemStack.EMPTY;
      }

      public void set(ItemStack stack) {
         if (this.isActive()) {
            this.container.setItem(this.getContainerSlot(), stack);
            this.setChanged();
         }
      }

      public ItemStack remove(int amount) {
         return this.isActive() ? this.container.removeItem(this.getContainerSlot(), amount) : ItemStack.EMPTY;
      }

      public boolean mayPlace(ItemStack stack) {
         return this.isActive() && this.container.canPlaceItem(this.getContainerSlot(), stack);
      }
   }
}
