package com.mrcrayfish.furniture.refurbished.inventory.slot;

import com.mrcrayfish.furniture.refurbished.mail.DeliveryService;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class PostBoxSlot extends Slot {
   public PostBoxSlot(Container container, int slot, int x, int y) {
      super(container, slot, x, y);
   }

   public boolean mayPlace(ItemStack stack) {
      return !DeliveryService.isBannedItem(stack);
   }
}
