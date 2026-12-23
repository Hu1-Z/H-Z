package com.tryken.trydeas_meleez.client.screen;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class GhostSlot extends Slot {
   private ItemStack displayStack = ItemStack.EMPTY;

   public GhostSlot(int x, int y) {
      super(new SimpleContainer(1), 0, x, y);
   }

   public boolean mayPlace(ItemStack stack) {
      return false;
   }

   public boolean mayPickup(Player player) {
      return false;
   }

   public void setDisplayStack(ItemStack stack) {
      this.displayStack = stack;
   }

   public ItemStack getDisplayStack() {
      return this.displayStack;
   }
}
