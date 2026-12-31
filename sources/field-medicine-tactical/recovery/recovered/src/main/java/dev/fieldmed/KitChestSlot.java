package dev.fieldmed;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

final class KitChestSlot extends Slot {
   private final Slot original;
   private final int equipmentIndex;

   KitChestSlot(Slot original, int equipmentIndex) {
      super(original.container, original.getContainerSlot(), original.x, original.y);
      this.original = original;
      this.equipmentIndex = equipmentIndex;
   }

   public boolean mayPlace(ItemStack stack) {
      return KitEquipmentRules.accepts(this.equipmentIndex, KitEquipmentRouting.target(stack)) && this.original.mayPlace(stack);
   }

   public boolean mayPickup(Player player) {
      return this.original.mayPickup(player);
   }

   public boolean isActive() {
      return this.original.isActive();
   }

   public ItemStack getItem() {
      return this.original.getItem();
   }

   public void set(ItemStack stack) {
      this.original.set(stack);
   }

   public void setByPlayer(ItemStack stack) {
      this.original.setByPlayer(stack);
   }

   public void setByPlayer(ItemStack stack, ItemStack oldStack) {
      this.original.setByPlayer(stack, oldStack);
   }

   public ItemStack remove(int count) {
      return this.original.remove(count);
   }

   public void setChanged() {
      this.original.setChanged();
   }

   public int getMaxStackSize() {
      return this.original.getMaxStackSize();
   }

   public int getMaxStackSize(ItemStack stack) {
      return this.original.getMaxStackSize(stack);
   }

   public void onTake(Player player, ItemStack stack) {
      this.original.onTake(player, stack);
   }
}
