package com.mrcrayfish.furniture.refurbished.crafting;

import com.mrcrayfish.furniture.refurbished.core.ModRecipeSerializers;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class ToasterHeatingRecipe extends ProcessingRecipe.Item {
   public ToasterHeatingRecipe(ProcessingRecipe.Category category, Ingredient ingredient, ItemStack result, int time) {
      super((RecipeType<?>)ModRecipeTypes.TOASTER_HEATING.get(), category, ingredient, result, time);
   }

   public RecipeSerializer<?> getSerializer() {
      return (RecipeSerializer<?>)ModRecipeSerializers.TOASTER_RECIPE.get();
   }
}
