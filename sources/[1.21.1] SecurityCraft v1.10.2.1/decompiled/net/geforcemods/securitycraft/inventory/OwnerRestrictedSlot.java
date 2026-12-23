package net.geforcemods.securitycraft.inventory;

import net.geforcemods.securitycraft.api.IOwnable;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class OwnerRestrictedSlot extends Slot {
   private final AbstractContainerMenu menu;
   private final IOwnable ownable;
   private final boolean isHighlightable;
   private final boolean isGhostSlot;

   public OwnerRestrictedSlot(
      AbstractContainerMenu menu, Container inventory, IOwnable ownable, int index, int xPos, int yPos, boolean highlightable, boolean ghostSlot
   ) {
      super(inventory, index, xPos, yPos);
      this.menu = menu;
      this.ownable = ownable;
      this.isHighlightable = highlightable;
      this.isGhostSlot = ghostSlot;
   }

   public boolean mayPickup(Player player) {
      return this.ownable.isOwnedBy(player) && !this.isGhostSlot;
   }

   public boolean mayPlace(ItemStack stack) {
      return !this.isGhostSlot;
   }

   public void set(ItemStack stack) {
      if (this.mayPlace(stack)) {
         this.container.setItem(this.getSlotIndex(), stack);
         this.setChanged();
         this.menu.slotsChanged(this.container);
      }
   }

   public boolean isHighlightable() {
      return this.isHighlightable;
   }

   public boolean isActive() {
      return this.isHighlightable || !this.getItem().isEmpty();
   }

   public boolean isGhostSlot() {
      return this.isGhostSlot;
   }
}
