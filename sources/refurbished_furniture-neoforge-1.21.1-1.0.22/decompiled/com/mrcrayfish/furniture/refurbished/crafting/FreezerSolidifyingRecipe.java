package com.mrcrayfish.furniture.refurbished.crafting;

import com.mrcrayfish.furniture.refurbished.core.ModRecipeSerializers;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class FreezerSolidifyingRecipe extends ProcessingRecipe.ItemWithCount {
   public FreezerSolidifyingRecipe(ProcessingRecipe.Category category, Ingredient ingredient, ItemStack result, int time) {
      super((RecipeType<?>)ModRecipeTypes.FREEZER_SOLIDIFYING.get(), category, ingredient, result, time);
   }

   public RecipeSerializer<?> getSerializer() {
      return (RecipeSerializer<?>)ModRecipeSerializers.FREEZER_RECIPE.get();
   }
}
