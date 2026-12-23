package snownee.kiwi.recipe;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;

public abstract class SimpleRecipe<T extends RecipeInput> implements Recipe<T> {
   public boolean canCraftInDimensions(int width, int height) {
      return true;
   }

   public ItemStack assemble(T input, Provider registryAccess) {
      return ItemStack.EMPTY;
   }

   public ItemStack getResultItem(Provider registryAccess) {
      return ItemStack.EMPTY;
   }
}
