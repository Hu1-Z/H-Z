package snownee.kiwi.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public class EmptyRecipeInput implements RecipeInput {
   public ItemStack getItem(int index) {
      return ItemStack.EMPTY;
   }

   public int size() {
      return 0;
   }
}
