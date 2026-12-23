package com.concorddeco.client.workbench;

import com.concorddeco.init.Category;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.init.ModItems;
import com.concorddeco.platform.Recipes;
import com.concorddeco.util.RecipeMatcher;
import com.concorddeco.util.WorkbenchCrafting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ItemLike;

public final class Catalog {
   private final List<Catalog.Entry> entries;
   private final Map<CraftingRecipe, Integer> affordable = new IdentityHashMap<>();
   private final Map<CraftingRecipe, ResourceLocation> ids;
   private int inventoryVersion = -1;

   public Catalog(RecipeManager recipes, RegistryAccess registries) {
      Map<Item, List<CraftingRecipe>> byResult = new IdentityHashMap<>();
      this.ids = Recipes.crafting(recipes);
      this.ids
         .keySet()
         .stream()
         .filter(recipe -> WorkbenchCrafting.isWorkbenchRecipe(recipe, recipe.getResultItem(registries)))
         .sorted(Comparator.comparing(recipe -> this.ids.get(recipe).toString()))
         .forEach(recipe -> byResult.computeIfAbsent(recipe.getResultItem(registries).getItem(), itemx -> new ArrayList<>()).add(recipe));
      List<Catalog.Entry> list = new ArrayList<>();

      for (DecoBlock block : ModBlocks.all()) {
         list.add(new Catalog.Entry(block, block.category(), block.name(), new ItemStack(block), List.copyOf(byResult.getOrDefault(block.asItem(), List.of()))));
      }

      for (ModItems.WorkbenchItem item : ModItems.WORKBENCH) {
         list.add(
            new Catalog.Entry(
               null,
               item.category(),
               item.item().getId().getPath(),
               new ItemStack((ItemLike)item.item().get()),
               List.copyOf(byResult.getOrDefault(item.item().get(), List.of()))
            )
         );
      }

      list.sort(Comparator.comparingInt(entry -> entry.category().ordinal()));
      this.entries = List.copyOf(list);
   }

   public List<Catalog.Entry> filter(@Nullable Category category, String query) {
      String needle = query.trim().toLowerCase(Locale.ROOT);
      return this.entries.stream().filter(entry -> category == null || entry.category() == category).filter(entry -> entry.matches(needle)).toList();
   }

   public ItemStack iconOf(Category category) {
      return this.entries.stream().filter(entry -> entry.category() == category).findFirst().map(Catalog.Entry::stack).orElse(ItemStack.EMPTY);
   }

   public boolean hasAny(Category category) {
      return this.entries.stream().anyMatch(entry -> entry.category() == category);
   }

   public void refresh(Inventory inventory) {
      if (inventory.getTimesChanged() != this.inventoryVersion) {
         this.inventoryVersion = inventory.getTimesChanged();
         this.affordable.clear();
         NonNullList<ItemStack> main = inventory.items;

         for (Catalog.Entry entry : this.entries) {
            for (CraftingRecipe recipe : entry.recipes()) {
               this.affordable.put(recipe, RecipeMatcher.maxCrafts(RecipeMatcher.required(recipe), main, 64));
            }
         }
      }
   }

   public ResourceLocation id(CraftingRecipe recipe) {
      return this.ids.get(recipe);
   }

   public int affordable(CraftingRecipe recipe) {
      return this.affordable.getOrDefault(recipe, 0);
   }

   public boolean craftable(Catalog.Entry entry) {
      return entry.recipes().stream().anyMatch(recipe -> this.affordable(recipe) > 0);
   }

   public record Entry(@Nullable DecoBlock block, Category category, String name, ItemStack stack, List<CraftingRecipe> recipes) {
      public boolean matches(String query) {
         return query.isEmpty() || this.stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(query) || this.name.contains(query);
      }
   }
}
