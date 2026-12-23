package com.mrcrayfish.furniture.refurbished.crafting;

import com.mrcrayfish.furniture.refurbished.core.ModRecipeSerializers;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class OvenBakingRecipe extends ProcessingRecipe.ItemWithCount {
   public OvenBakingRecipe(ProcessingRecipe.Category category, Ingredient ingredient, ItemStack result, int time) {
      super((RecipeType<?>)ModRecipeTypes.OVEN_BAKING.get(), category, ingredient, result, time);
   }

   public RecipeSerializer<?> getSerializer() {
      return (RecipeSerializer<?>)ModRecipeSerializers.OVEN_BAKING.get();
   }
}
