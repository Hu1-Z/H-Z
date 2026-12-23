package com.concorddeco.recipe;

import com.concorddeco.init.ModBlocks;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;

public final class WorkbenchShapedRecipe extends ShapedRecipe {
   public WorkbenchShapedRecipe(ShapedRecipe recipe) {
      super(recipe.getGroup(), recipe.category(), recipe.pattern, recipe.getResultItem(RegistryAccess.EMPTY).copy(), recipe.showNotification());
   }

   private static NonNullList<Ingredient> copyIngredients(ShapedRecipe recipe) {
      NonNullList<Ingredient> ingredients = NonNullList.create();
      ingredients.addAll(recipe.getIngredients());
      return ingredients;
   }

   public RecipeType<?> getType() {
      return ModRecipes.WORKBENCH_TYPE.get();
   }

   public RecipeSerializer<?> getSerializer() {
      return ModRecipes.WORKBENCH_SERIALIZER.get();
   }

   public ItemStack getToastSymbol() {
      return new ItemStack(ModBlocks.VRSTK.asItem());
   }
}
