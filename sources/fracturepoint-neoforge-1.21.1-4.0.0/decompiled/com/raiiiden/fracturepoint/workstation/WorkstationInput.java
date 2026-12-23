package com.raiiiden.fracturepoint.workstation;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public class WorkstationInput extends SimpleContainer implements RecipeInput {
   public WorkstationInput(ItemStack... items) {
      super(items);
   }

   public int size() {
      return this.getContainerSize();
   }
}
