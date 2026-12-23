package com.concorddeco.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

public final class RecipeMatcher {
   private RecipeMatcher() {
   }

   public static List<Ingredient> required(Recipe<?> recipe) {
      return recipe.getIngredients().stream().filter(ingredient -> !ingredient.isEmpty()).toList();
   }

   @Nullable
   public static int[] match(List<Ingredient> ingredients, List<ItemStack> stacks, int[] counts) {
      List<Integer> order = new ArrayList<>();

      for (int i = 0; i < ingredients.size(); i++) {
         order.add(i);
      }

      order.sort(Comparator.comparingInt(i -> candidates(ingredients.get(i), stacks)));
      int[] chosen = new int[ingredients.size()];
      return assign(ingredients, stacks, counts, order, 0, chosen) ? chosen : null;
   }

   public static int maxCrafts(List<Ingredient> ingredients, List<ItemStack> stacks, int limit) {
      int[] counts = counts(stacks);
      int crafts = 0;

      while (crafts < limit && match(ingredients, stacks, counts) != null) {
         crafts++;
      }

      return crafts;
   }

   public static int[] counts(List<ItemStack> stacks) {
      int[] counts = new int[stacks.size()];

      for (int i = 0; i < counts.length; i++) {
         counts[i] = stacks.get(i).getCount();
      }

      return counts;
   }

   public static int available(Ingredient ingredient, List<ItemStack> stacks) {
      int total = 0;

      for (ItemStack stack : stacks) {
         if (!stack.isEmpty() && ingredient.test(stack)) {
            total += stack.getCount();
         }
      }

      return total;
   }

   private static boolean assign(List<Ingredient> ingredients, List<ItemStack> stacks, int[] counts, List<Integer> order, int position, int[] chosen) {
      if (position == order.size()) {
         return true;
      }

      int ingredient = order.get(position);

      for (int slot = 0; slot < stacks.size(); slot++) {
         if (counts[slot] > 0 && ingredients.get(ingredient).test(stacks.get(slot))) {
            counts[slot]--;
            chosen[ingredient] = slot;
            if (assign(ingredients, stacks, counts, order, position + 1, chosen)) {
               return true;
            }

            counts[slot]++;
         }
      }

      return false;
   }

   private static int candidates(Ingredient ingredient, List<ItemStack> stacks) {
      int found = 0;

      for (ItemStack stack : stacks) {
         if (!stack.isEmpty() && ingredient.test(stack)) {
            found++;
         }
      }

      return found;
   }
}
