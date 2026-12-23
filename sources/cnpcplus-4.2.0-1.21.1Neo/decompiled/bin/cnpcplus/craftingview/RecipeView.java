package bin.cnpcplus.craftingview;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import noppes.npcs.controllers.data.RecipeCarpentry;

public final class RecipeView {
   public final ResourceLocation id;
   public final String name;
   public final ItemStack output;
   public final List<ItemStack> ingredients;
   public final int recipeWidth;
   public final int recipeHeight;
   public final int offsetX;
   public final int offsetY;
   public final boolean ignoreDamage;
   public final boolean ignoreNBT;

   public RecipeView(ResourceLocation id, RecipeCarpentry recipe, int offsetX, int offsetY) {
      this.id = id;
      this.name = recipe.name != null ? recipe.name : "";
      this.output = recipe.getResult() != null ? recipe.getResult().copy() : ItemStack.EMPTY;
      this.recipeWidth = Math.max(1, recipe.getWidth());
      this.recipeHeight = Math.max(1, recipe.getHeight());
      this.offsetX = offsetX;
      this.offsetY = offsetY;
      this.ignoreDamage = recipe.ignoreDamage;
      this.ignoreNBT = recipe.ignoreNBT;
      this.ingredients = new ArrayList<>();
      NonNullList<Ingredient> ings = recipe.getIngredients();
      int size = this.recipeWidth * this.recipeHeight;

      for (int i = 0; i < size; i++) {
         ItemStack stack = ItemStack.EMPTY;
         if (ings != null && i < ings.size()) {
            Ingredient ing = (Ingredient)ings.get(i);
            if (ing != null && !ing.isEmpty()) {
               ItemStack[] arr = ing.getItems();
               if (arr.length > 0) {
                  stack = arr[0].copy();
               }
            }
         }

         this.ingredients.add(stack);
      }
   }

   public ItemStack getRecipeOutput() {
      return this.output;
   }

   public ItemStack getIngredient(int index) {
      if (index >= 0 && index < this.ingredients.size()) {
         ItemStack s = this.ingredients.get(index);
         return s == null ? ItemStack.EMPTY : s;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public ItemStack getCraftingItem(int index) {
      return this.getIngredient(index);
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return !(o instanceof RecipeView other) ? false : this.id != null && this.id.equals(other.id);
      }
   }

   @Override
   public int hashCode() {
      return this.id != null ? this.id.hashCode() : 0;
   }
}
