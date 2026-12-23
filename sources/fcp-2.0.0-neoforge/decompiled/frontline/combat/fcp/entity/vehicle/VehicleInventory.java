package frontline.combat.fcp.entity.vehicle;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

public interface VehicleInventory {
   void openHoldForRider(ServerPlayer var1);

   void openVehicleInventory(ServerPlayer var1);

   int inventorySize();

   default VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   default int bulkChannels() {
      return 1;
   }

   default boolean canPlaceIntoStorage() {
      return true;
   }

   default boolean canStoreItem(ItemStack stack) {
      return true;
   }

   SimpleContainer getVehicleInventory();

   default boolean hasVehicleInventory() {
      return this.inventoryStyle() != VehicleInventory.InventoryStyle.NONE && this.inventorySize() > 0;
   }

   default boolean opensVehicleScreen() {
      return this.inventoryStyle() == VehicleInventory.InventoryStyle.NONE || this.hasVehicleInventory();
   }

   default int bulkSlotsPerChannel() {
      return this.getVehicleInventory().getContainerSize() / Math.max(1, this.bulkChannels());
   }

   default ItemStack bulkTypeOf(int channel) {
      SimpleContainer inventory = this.getVehicleInventory();
      int per = this.bulkSlotsPerChannel();

      for (int i = channel * per; i < (channel + 1) * per && i < inventory.getContainerSize(); i++) {
         ItemStack stack = inventory.getItem(i);
         if (!stack.isEmpty()) {
            return stack;
         }
      }

      return ItemStack.EMPTY;
   }

   default int bulkChannelOf(ItemStack stack) {
      if (stack.isEmpty()) {
         return -1;
      }

      for (int channel = 0; channel < Math.max(1, this.bulkChannels()); channel++) {
         ItemStack type = this.bulkTypeOf(channel);
         if (!type.isEmpty() && ItemStack.isSameItemSameComponents(type, stack)) {
            return channel;
         }
      }

      return -1;
   }

   default int firstFreeBulkChannel() {
      for (int channel = 0; channel < Math.max(1, this.bulkChannels()); channel++) {
         if (this.bulkTypeOf(channel).isEmpty()) {
            return channel;
         }
      }

      return -1;
   }

   default ItemStack bulkStoredType() {
      return this.bulkTypeOf(0);
   }

   default ItemStack storeItem(ItemStack stack) {
      if (!stack.isEmpty() && this.hasVehicleInventory()) {
         SimpleContainer inventory = this.getVehicleInventory();
         if (this.inventoryStyle() != VehicleInventory.InventoryStyle.BULK) {
            return inventory.addItem(stack);
         }

         int channel = this.bulkChannelOf(stack);
         if (channel < 0) {
            channel = this.firstFreeBulkChannel();
         }

         if (channel < 0) {
            return stack;
         }

         int per = this.bulkSlotsPerChannel();
         int end = Math.min((channel + 1) * per, inventory.getContainerSize());

         for (int i = channel * per; i < end && !stack.isEmpty(); i++) {
            ItemStack slot = inventory.getItem(i);
            if (slot.isEmpty()) {
               inventory.setItem(i, stack.split(Math.min(stack.getCount(), stack.getMaxStackSize())));
            } else if (ItemStack.isSameItemSameComponents(slot, stack)) {
               int space = slot.getMaxStackSize() - slot.getCount();
               if (space > 0) {
                  int moved = Math.min(space, stack.getCount());
                  slot.grow(moved);
                  stack.shrink(moved);
               }
            }
         }

         inventory.setChanged();
         return stack;
      } else {
         return stack;
      }
   }

   enum InventoryStyle {
      NONE,
      GRID,
      BULK;
   }
}
