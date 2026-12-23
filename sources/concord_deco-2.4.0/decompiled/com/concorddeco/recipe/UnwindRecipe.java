package com.concorddeco.recipe;

import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.neoforge.common.CommonHooks;

public final class UnwindRecipe extends ShapelessRecipe {
   public UnwindRecipe(ShapelessRecipe recipe) {
      super(recipe.getGroup(), recipe.category(), recipe.getResultItem(RegistryAccess.EMPTY).copy(), copyIngredients(recipe));
   }

   public UnwindRecipe(String group, CraftingBookCategory category, ItemStack result, List<Ingredient> ingredients) {
      super(group, category, result, NonNullList.of(Ingredient.EMPTY, ingredients.toArray(Ingredient[]::new)));
   }

   private static NonNullList<Ingredient> copyIngredients(ShapelessRecipe recipe) {
      NonNullList<Ingredient> ingredients = NonNullList.create();
      ingredients.addAll(recipe.getIngredients());
      return ingredients;
   }

   public ItemStack assemble(CraftingInput input, Provider registries) {
      ItemStack result = this.getResultItem(registries);
      return result.copyWithCount(Math.min(result.getCount(), result.getMaxStackSize()));
   }

   public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
      NonNullList<ItemStack> remaining = super.getRemainingItems(input);
      ItemStack result = this.getResultItem(RegistryAccess.EMPTY);
      int left = result.getCount() - Math.min(result.getCount(), result.getMaxStackSize());

      for (int slot = 0; slot < remaining.size() && left > 0; slot++) {
         if (input.getItem(slot).isEmpty() && ((ItemStack)remaining.get(slot)).isEmpty()) {
            int count = Math.min(left, result.getMaxStackSize());
            remaining.set(slot, result.copyWithCount(count));
            left -= count;
         }
      }

      for (int slot = 0; slot < remaining.size() && left > 0; slot++) {
         if (((ItemStack)remaining.get(slot)).isEmpty()) {
            int count = Math.min(left, result.getMaxStackSize());
            remaining.set(slot, result.copyWithCount(count));
            left -= count;
         }
      }

      Player player = CommonHooks.getCraftingPlayer();

      while (left > 0 && player != null) {
         int count = Math.min(left, result.getMaxStackSize());
         ItemStack coils = result.copyWithCount(count);
         if (!player.getInventory().add(coils)) {
            player.drop(coils, false);
         }

         left -= count;
      }

      return remaining;
   }

   public RecipeSerializer<?> getSerializer() {
      return ModRecipes.UNWIND_SERIALIZER.get();
   }
}
