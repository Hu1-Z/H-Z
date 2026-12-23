package com.concorddeco.util;

import com.concorddeco.init.ModBlocks;
import com.concorddeco.init.ModItems;
import com.concorddeco.platform.Recipes;
import com.concorddeco.recipe.ModRecipes;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;

public final class WorkbenchCrafting {
   public static final int MAX_BATCH = 64;

   private WorkbenchCrafting() {
   }

   public static boolean isWorkbenchRecipe(Recipe<?> recipe, ItemStack result) {
      return recipe.getType() == ModRecipes.WORKBENCH_TYPE.get()
         || recipe.getType() == RecipeType.CRAFTING && (result.is(ModBlocks.VRSTK.asItem()) || result.is(ModBlocks.BARBED_WIRE_SPOOL.asItem()));
   }

   private static boolean makesWorkbenchItem(ItemStack result) {
      return ModBlocks.isModBlockItem(result.getItem()) || ModItems.isWorkbenchItem(result.getItem());
   }

   public static Component craft(ServerPlayer player, ResourceLocation recipeId, int times) {
      Recipe<?> recipe = Recipes.byId(player.server.getRecipeManager(), recipeId).orElse(null);
      if (recipe instanceof CraftingRecipe crafting
         && isWorkbenchRecipe(recipe, recipe.getResultItem(player.level().registryAccess()))
         && makesWorkbenchItem(recipe.getResultItem(player.level().registryAccess()))) {
         int crafted = 0;
         Component failure = null;

         for (int i = 0; i < Math.max(1, Math.min(times, 64)); i++) {
            failure = craftOnce(player, crafting);
            if (failure != null) {
               break;
            }

            crafted++;
         }

         if (crafted == 0) {
            return failure;
         }

         Recipes.award(player, recipeId);
         player.playNotifySound(SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 1.0F);
         return Component.translatable("message.concord_deco.workbench.crafted", new Object[]{crafted});
      } else {
         return Component.translatable("message.concord_deco.workbench.recipe_missing");
      }
   }

   @Nullable
   private static Component craftOnce(ServerPlayer player, CraftingRecipe recipe) {
      NonNullList<ItemStack> main = player.getInventory().items;
      TransientCraftingContainer grid = layout(player, recipe);
      List<Integer> cells = new ArrayList<>();
      List<Ingredient> ingredients = new ArrayList<>();

      for (int cell = 0; cell < recipe.getIngredients().size(); cell++) {
         Ingredient ingredient = (Ingredient)recipe.getIngredients().get(cell);
         if (!ingredient.isEmpty()) {
            cells.add(cell);
            ingredients.add(ingredient);
         }
      }

      int[] slots = RecipeMatcher.match(ingredients, main, RecipeMatcher.counts(main));
      if (slots == null) {
         return Component.translatable("message.concord_deco.workbench.missing_items");
      }

      for (int i = 0; i < slots.length; i++) {
         grid.setItem(cells.get(i), ((ItemStack)main.get(slots[i])).copyWithCount(1));
      }

      if (!Recipes.matches(recipe, grid, player.level())) {
         return Component.translatable("message.concord_deco.workbench.missing_items");
      }

      ItemStack output = Recipes.assemble(recipe, grid, player.level().registryAccess());
      List<ItemStack> after = new ArrayList<>(main.size());

      for (ItemStack stack : main) {
         after.add(stack.copy());
      }

      for (int slot : slots) {
         after.get(slot).shrink(1);
      }

      for (ItemStack leftover : Recipes.remaining(recipe, grid)) {
         if (!leftover.isEmpty() && !insert(after, leftover)) {
            return Component.translatable("message.concord_deco.workbench.inventory_full");
         }
      }

      if (!insert(after, output)) {
         return Component.translatable("message.concord_deco.workbench.inventory_full");
      }

      for (int slot = 0; slot < after.size(); slot++) {
         main.set(slot, after.get(slot));
      }

      player.getInventory().setChanged();
      return null;
   }

   private static TransientCraftingContainer layout(ServerPlayer player, CraftingRecipe recipe) {
      return recipe instanceof ShapedRecipe shaped
         ? new TransientCraftingContainer(player.containerMenu, shaped.getWidth(), shaped.getHeight())
         : new TransientCraftingContainer(player.containerMenu, 3, 3);
   }

   private static boolean insert(List<ItemStack> inventory, ItemStack incoming) {
      ItemStack remaining = incoming.copy();

      for (ItemStack stack : inventory) {
         if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, remaining)) {
            int moved = Math.min(stack.getMaxStackSize() - stack.getCount(), remaining.getCount());
            if (moved > 0) {
               stack.grow(moved);
               remaining.shrink(moved);
            }
         }

         if (remaining.isEmpty()) {
            return true;
         }
      }

      for (int slot = 0; slot < inventory.size() && !remaining.isEmpty(); slot++) {
         if (inventory.get(slot).isEmpty()) {
            inventory.set(slot, remaining.split(remaining.getMaxStackSize()));
         }
      }

      return remaining.isEmpty();
   }
}
