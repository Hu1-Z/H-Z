package net.conczin.immersive_furniture.recipe;

import net.conczin.immersive_furniture.item.FurnitureItem;
import net.conczin.immersive_furniture.item.Items;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class RecyclingRecipe extends CustomRecipe {
   public RecyclingRecipe(CraftingBookCategory category) {
      super(category);
   }

   public boolean matches(CraftingInput input, Level level) {
      boolean hasFurniture = false;

      for (int j = 0; j < input.size(); j++) {
         ItemStack itemstack = input.getItem(j);
         if (!itemstack.isEmpty()) {
            if (!itemstack.is(Items.FURNITURE)) {
               return false;
            }

            hasFurniture = true;
         }
      }

      return hasFurniture;
   }

   public ItemStack assemble(CraftingInput input, Provider provider) {
      int amount = 0;

      for (int j = 0; j < input.size(); j++) {
         ItemStack itemstack = input.getItem(j);
         if (itemstack.is(Items.FURNITURE)) {
            amount += FurnitureItem.getData(itemstack).getCost();
         }
      }

      return new ItemStack(Items.CRAFTING_MATERIAL, amount);
   }

   public boolean canCraftInDimensions(int width, int height) {
      return true;
   }

   public RecipeSerializer<?> getSerializer() {
      return Recipes.RECYCLING;
   }
}
