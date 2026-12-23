package net.conczin.immersive_furniture.recipe;

import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.item.FurnitureItem;
import net.conczin.immersive_furniture.item.Items;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class FurnitureDuplicationRecipe extends CustomRecipe {
   public FurnitureDuplicationRecipe(CraftingBookCategory category) {
      super(category);
   }

   public boolean matches(CraftingInput input, Level level) {
      ItemStack template = ItemStack.EMPTY;
      int materials = 0;

      for (int i = 0; i < input.size(); i++) {
         ItemStack stack = input.getItem(i);
         if (!stack.isEmpty()) {
            if (stack.is(Items.FURNITURE)) {
               if (!template.isEmpty()) {
                  return false;
               }

               template = stack;
            } else {
               if (!stack.is(Items.CRAFTING_MATERIAL)) {
                  return false;
               }

               materials += stack.getCount();
            }
         }
      }

      if (template.isEmpty()) {
         return false;
      }

      FurnitureData data = FurnitureItem.getData(template);
      return data != FurnitureData.EMPTY && materials >= data.getCost();
   }

   public ItemStack assemble(CraftingInput input, Provider provider) {
      ItemStack template = findTemplate(input);
      if (template.isEmpty()) {
         return ItemStack.EMPTY;
      }

      ItemStack result = template.copy();
      result.setCount(1);
      return result;
   }

   public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
      NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
      int materialsToConsume = getCost(input);

      for (int i = 0; i < input.size(); i++) {
         ItemStack stack = input.getItem(i);
         if (stack.is(Items.FURNITURE)) {
            ItemStack template = stack.copy();
            template.setCount(1);
            remaining.set(i, template);
         } else if (stack.is(Items.CRAFTING_MATERIAL)) {
            int consumed = Math.min(stack.getCount(), materialsToConsume);
            materialsToConsume -= consumed;
            if (consumed > 0) {
               stack.setCount(stack.getCount() - consumed + 1);
            } else {
               ItemStack material = stack.copy();
               material.setCount(1);
               remaining.set(i, material);
            }
         }
      }

      return remaining;
   }

   public boolean canCraftInDimensions(int width, int height) {
      return width * height >= 2;
   }

   public RecipeSerializer<?> getSerializer() {
      return Recipes.FURNITURE_DUPLICATION;
   }

   private static ItemStack findTemplate(CraftingInput input) {
      for (int i = 0; i < input.size(); i++) {
         ItemStack stack = input.getItem(i);
         if (stack.is(Items.FURNITURE)) {
            return stack;
         }
      }

      return ItemStack.EMPTY;
   }

   private static int getCost(CraftingInput input) {
      ItemStack template = findTemplate(input);
      return template.isEmpty() ? 0 : FurnitureItem.getData(template).getCost();
   }
}
