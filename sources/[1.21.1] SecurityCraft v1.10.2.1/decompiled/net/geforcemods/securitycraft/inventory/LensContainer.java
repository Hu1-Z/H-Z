package net.geforcemods.securitycraft.inventory;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class LensContainer extends SimpleContainer {
   public LensContainer(int size) {
      super(size);
   }

   public boolean canAddItem(ItemStack stack) {
      return stack.is((Item)SCContent.LENS.get()) && stack.has(DataComponents.DYED_COLOR);
   }

   public boolean canPlaceItem(int slot, ItemStack stack) {
      return this.canAddItem(stack);
   }

   public int getMaxStackSize() {
      return 1;
   }

   public void setItemExclusively(int index, ItemStack stack) {
      this.items.set(index, stack);
      if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
         stack.setCount(this.getMaxStackSize());
      }
   }
}
