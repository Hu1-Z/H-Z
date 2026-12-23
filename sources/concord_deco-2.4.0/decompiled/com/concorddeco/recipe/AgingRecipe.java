package com.concorddeco.recipe;

import com.concorddeco.init.ModBlocks;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public final class AgingRecipe implements Recipe<ItemsInput> {
   private final Ingredient ingredient;
   private final ItemStack result;

   public AgingRecipe(Ingredient ingredient, ItemStack result) {
      this.ingredient = ingredient;
      this.result = result;
   }

   public Ingredient ingredient() {
      return this.ingredient;
   }

   public ItemStack result() {
      return this.result;
   }

   public boolean matches(ItemsInput input, Level level) {
      return this.ingredient.test(input.getItem(0));
   }

   public ItemStack assemble(ItemsInput input, Provider registries) {
      return this.result.copy();
   }

   public boolean canCraftInDimensions(int width, int height) {
      return true;
   }

   public ItemStack getResultItem(Provider registries) {
      return this.result;
   }

   public NonNullList<Ingredient> getIngredients() {
      return NonNullList.of(Ingredient.EMPTY, new Ingredient[]{this.ingredient});
   }

   public boolean isSpecial() {
      return true;
   }

   public ItemStack getToastSymbol() {
      return new ItemStack(ModBlocks.VRSTK_PAINT.asItem());
   }

   public RecipeSerializer<?> getSerializer() {
      return ModRecipes.AGING_SERIALIZER.get();
   }

   public RecipeType<?> getType() {
      return ModRecipes.AGING_TYPE.get();
   }
}
