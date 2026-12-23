package com.concorddeco.platform;

import com.concorddeco.recipe.ItemsInput;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public final class Recipes {
   private Recipes() {
   }

   public static Map<CraftingRecipe, ResourceLocation> crafting(RecipeManager manager) {
      Map<CraftingRecipe, ResourceLocation> found = new LinkedHashMap<>();
      manager.getRecipes().forEach(holder -> {
         if (holder.value() instanceof CraftingRecipe recipe) {
            found.put(recipe, holder.id());
         }
      });
      return found;
   }

   public static Optional<Recipe<?>> byId(RecipeManager manager, ResourceLocation id) {
      return manager.byKey(id).map(holder -> holder.value());
   }

   public static void award(ServerPlayer player, ResourceLocation id) {
      player.server.getRecipeManager().byKey(id).ifPresent(holder -> player.awardRecipes(List.of(holder)));
   }

   public static boolean matches(CraftingRecipe recipe, CraftingContainer grid, Level level) {
      return recipe.matches(grid.asCraftInput(), level);
   }

   public static ItemStack assemble(CraftingRecipe recipe, CraftingContainer grid, RegistryAccess registries) {
      return recipe.assemble(grid.asCraftInput(), registries);
   }

   public static NonNullList<ItemStack> remaining(CraftingRecipe recipe, CraftingContainer grid) {
      return recipe.getRemainingItems(grid.asCraftInput());
   }

   public static <T extends Recipe<?>> Optional<T> find(Level level, RecipeType<T> type, ItemStack... stacks) {
      return level.getRecipeManager().getRecipeFor(type, input(type, stacks), level).map(holder -> (T)((RecipeHolder)holder).value());
   }

   public static ItemStack assemble(Recipe<?> recipe, Level level, ItemStack... stacks) {
      return recipe.assemble(input(recipe.getType(), stacks), level.registryAccess());
   }

   public static <T extends Recipe<?>> List<T> all(RecipeManager manager, RecipeType<T> type) {
      return manager.getAllRecipesFor(type).stream().map(holder -> (T)holder.value()).toList();
   }

   private static RecipeInput input(RecipeType<?> type, ItemStack... stacks) {
      return (RecipeInput)(type != RecipeType.SMOKING && type != RecipeType.SMELTING && type != RecipeType.BLASTING && type != RecipeType.CAMPFIRE_COOKING
         ? ItemsInput.of(stacks)
         : new SingleRecipeInput(stacks[0]));
   }

   public static Optional<CraftingRecipe> findCrafting(Level level, CraftingContainer grid) {
      return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid.asCraftInput(), level).map(holder -> (CraftingRecipe)holder.value());
   }
}
