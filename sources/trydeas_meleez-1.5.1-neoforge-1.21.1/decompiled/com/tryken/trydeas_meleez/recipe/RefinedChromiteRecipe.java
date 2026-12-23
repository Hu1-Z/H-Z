package com.tryken.trydeas_meleez.recipe;

import com.tryken.trydeas_meleez.item.ModItems;
import com.tryken.trydeas_meleez.util.ModTags;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public class RefinedChromiteRecipe extends CustomRecipe {
   public RefinedChromiteRecipe(CraftingBookCategory pCategory) {
      super(pCategory);
   }

   public boolean matches(CraftingInput pInput, Level pLevel) {
      boolean hasChromite = false;
      boolean hasHammer = false;
      int nonEmptyCount = 0;

      for (int i = 0; i < pInput.size(); i++) {
         ItemStack stack = pInput.getItem(i);
         if (!stack.isEmpty()) {
            nonEmptyCount++;
            if (stack.is((Item)ModItems.CHROMITE.get())) {
               hasChromite = true;
            } else {
               if (!stack.is(ModTags.Items.HAMMERS) || !stack.isDamageableItem()) {
                  return false;
               }

               hasHammer = true;
            }
         }
      }

      return hasChromite && hasHammer && nonEmptyCount == 2;
   }

   public ItemStack assemble(CraftingInput pInput, Provider pRegistries) {
      return new ItemStack((ItemLike)ModItems.REFINED_CHROMITE.get());
   }

   public NonNullList<ItemStack> getRemainingItems(CraftingInput pInput) {
      NonNullList<ItemStack> remainingItems = NonNullList.withSize(pInput.size(), ItemStack.EMPTY);

      for (int i = 0; i < pInput.size(); i++) {
         ItemStack stack = pInput.getItem(i);
         if (stack.is(ModTags.Items.HAMMERS)) {
            ItemStack damagedHammer = stack.copy();
            if (damagedHammer.isDamageableItem()) {
               int newDamage = damagedHammer.getDamageValue() + 1;
               if (newDamage < damagedHammer.getMaxDamage()) {
                  damagedHammer.setDamageValue(newDamage);
                  remainingItems.set(i, damagedHammer);
               } else {
                  remainingItems.set(i, ItemStack.EMPTY);
               }
            }
         } else if (stack.hasCraftingRemainingItem()) {
            remainingItems.set(i, stack.getCraftingRemainingItem());
         }
      }

      return remainingItems;
   }

   public ItemStack getResultItem(Provider pRegistries) {
      return new ItemStack((ItemLike)ModItems.REFINED_CHROMITE.get());
   }

   public boolean canCraftInDimensions(int pWidth, int pHeight) {
      return pWidth * pHeight >= 2;
   }

   public RecipeSerializer<?> getSerializer() {
      return (RecipeSerializer<?>)ModRecipes.REFINED_CHROMITE_SERIALIZER.get();
   }

   public static class Serializer extends SimpleCraftingRecipeSerializer<RefinedChromiteRecipe> {
      public Serializer() {
         super(RefinedChromiteRecipe::new);
      }
   }
}
