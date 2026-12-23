package com.tryken.trydeas_meleez.recipe;

import com.tryken.trydeas_meleez.weapon.ModWeapons;
import javax.annotation.Nonnull;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public class SpikeBaseballBatRecipe extends CustomRecipe {
   public SpikeBaseballBatRecipe(CraftingBookCategory pCategory) {
      super(pCategory);
   }

   public boolean matches(CraftingInput pInput, Level pLevel) {
      boolean foundBaseballBat = false;
      boolean foundIngot = false;
      int nonEmptySlots = 0;

      for (int i = 0; i < pInput.size(); i++) {
         ItemStack stack = pInput.getItem(i);
         if (!stack.isEmpty()) {
            nonEmptySlots++;
            if (stack.is((Item)ModWeapons.BASEBALL_BAT.get())) {
               foundBaseballBat = true;
            } else if (stack.is(Items.IRON_INGOT)) {
               foundIngot = true;
            }
         }
      }

      return foundBaseballBat && foundIngot && nonEmptySlots == 2;
   }

   @Nonnull
   public ItemStack assemble(CraftingInput pInput, Provider pRegistries) {
      ItemStack baseballBatStack = ItemStack.EMPTY;
      ItemStack spikeBaseballBatStack = new ItemStack((ItemLike)ModWeapons.SPIKE_BASEBALL_BAT.get());

      for (int i = 0; i < pInput.size(); i++) {
         ItemStack stack = pInput.getItem(i);
         if (!stack.isEmpty() && stack.is((Item)ModWeapons.BASEBALL_BAT.get())) {
            baseballBatStack = stack;
            break;
         }
      }

      if (!baseballBatStack.isEmpty()) {
         int currentDamage = baseballBatStack.getDamageValue();
         spikeBaseballBatStack.setDamageValue(currentDamage);
      }

      return spikeBaseballBatStack;
   }

   public boolean canCraftInDimensions(int pWidth, int pHeight) {
      return pWidth * pHeight >= 2;
   }

   public RecipeSerializer<?> getSerializer() {
      return (RecipeSerializer<?>)ModRecipes.SPIKE_BASEBALL_BAT_SERIALIZER.get();
   }
}
