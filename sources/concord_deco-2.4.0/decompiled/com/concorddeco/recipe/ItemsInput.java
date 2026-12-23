package com.concorddeco.recipe;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record ItemsInput(List<ItemStack> items) implements RecipeInput {
   public static ItemsInput of(ItemStack... stacks) {
      return new ItemsInput(List.of(stacks));
   }

   public ItemStack getItem(int index) {
      return index < this.items.size() ? this.items.get(index) : ItemStack.EMPTY;
   }

   public int size() {
      return this.items.size();
   }
}
