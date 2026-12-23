package com.tryken.trydeas_meleez.recipe;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.tryken.trydeas_meleez.util.WeaponList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public class GuiRecipeLoader extends SimpleJsonResourceReloadListener {
   private static final Map<ResourceLocation, GuiRecipeLoader.RecipeDefinition> RECIPES = new LinkedHashMap<>();
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

   public GuiRecipeLoader() {
      super(GSON, "inventor_table_recipes");
   }

   public static Collection<GuiRecipeLoader.RecipeDefinition> getAllRecipes() {
      return RECIPES.values();
   }

   protected void apply(Map<ResourceLocation, JsonElement> jsonMap, ResourceManager resourceManager, ProfilerFiller profiler) {
      RECIPES.clear();

      record LoadedEntry(GuiRecipeLoader.RecipeDefinition def, int order) {
      }

      List<LoadedEntry> loadedEntries = new ArrayList<>();
      jsonMap.forEach((id, json) -> {
         try {
            JsonObject obj = GsonHelper.convertToJsonObject(json, "recipe");
            if (obj.has("enabled") && !GsonHelper.getAsBoolean(obj, "enabled")) {
               return;
            }

            if (!obj.has("result")) {
               return;
            }

            String resultStr = GsonHelper.getAsString(obj, "result");
            if (resultStr.isEmpty()) {
               return;
            }

            ResourceLocation resultId = ResourceLocation.parse(resultStr);
            Item resultItem = (Item)BuiltInRegistries.ITEM.get(resultId);
            if (resultItem == Items.AIR) {
               return;
            }

            int resultCount = GsonHelper.getAsInt(obj, "count", 1);
            int customOrder = GsonHelper.getAsInt(obj, "order", WeaponList.getDefaultOrderIndex(resultId));
            JsonArray ingredientsArray = GsonHelper.getAsJsonArray(obj, "ingredients", new JsonArray());
            List<GuiRecipeLoader.RecipeIngredient> ingredients = new ArrayList<>();

            for (JsonElement el : ingredientsArray) {
               JsonObject ingObj = el.getAsJsonObject();
               JsonObject ingredientJson = GsonHelper.getAsJsonObject(ingObj, "ingredient");
               Ingredient ingredient = (Ingredient)Ingredient.CODEC.parse(JsonOps.INSTANCE, ingredientJson).getOrThrow();
               int count = GsonHelper.getAsInt(ingObj, "count", 1);
               String tagName = null;
               if (ingredientJson.has("tag")) {
                  tagName = GsonHelper.getAsString(ingredientJson, "tag");
               }

               ingredients.add(new GuiRecipeLoader.RecipeIngredient(ingredient, count, tagName));
            }

            if (!ingredients.isEmpty()) {
               loadedEntries.add(new LoadedEntry(new GuiRecipeLoader.RecipeDefinition(resultId, resultCount, ingredients), customOrder));
            }
         } catch (Exception var18) {
         }
      });
      loadedEntries.sort(Comparator.comparingInt(LoadedEntry::order).thenComparing(entryx -> entryx.def().resultId().toString()));

      for (LoadedEntry entry : loadedEntries) {
         RECIPES.put(entry.def().resultId(), entry.def());
      }

      WeaponList.updateFromRecipes(RECIPES.values());
   }

   public static List<GuiRecipeLoader.RecipeIngredient> getRecipeFor(ItemStack stack) {
      ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
      if (id == null) {
         return Collections.emptyList();
      }

      GuiRecipeLoader.RecipeDefinition def = RECIPES.get(id);
      return def != null ? def.ingredients() : Collections.emptyList();
   }

   public static GuiRecipeLoader.RecipeDefinition getRecipeByItemId(ResourceLocation resultId) {
      return RECIPES.get(resultId);
   }

   public static boolean playerHasIngredients(Player player, GuiRecipeLoader.RecipeDefinition recipe) {
      if (recipe.ingredients().isEmpty()) {
         return false;
      }

      for (GuiRecipeLoader.RecipeIngredient required : recipe.ingredients()) {
         int countNeeded = required.count();
         int countFound = 0;

         for (ItemStack stackInInventory : player.getInventory().items) {
            if (required.ingredient().test(stackInInventory)) {
               countFound += stackInInventory.getCount();
            }
         }

         if (countFound < countNeeded) {
            return false;
         }
      }

      return true;
   }

   public static double consumeIngredientsAndGetDamageRatio(Player player, GuiRecipeLoader.RecipeDefinition recipe) {
      double maxDamageRatio = 0.0;

      for (GuiRecipeLoader.RecipeIngredient required : recipe.ingredients()) {
         int countToRemove = required.count();

         for (ItemStack stackInInventory : player.getInventory().items) {
            if (countToRemove <= 0) {
               break;
            }

            if (required.ingredient().test(stackInInventory)) {
               if (stackInInventory.isDamageableItem() && stackInInventory.getMaxDamage() > 0 && stackInInventory.getDamageValue() > 0) {
                  double ratio = (double)stackInInventory.getDamageValue() / stackInInventory.getMaxDamage();
                  if (ratio > maxDamageRatio) {
                     maxDamageRatio = ratio;
                  }
               }

               int amountToRemove = Math.min(stackInInventory.getCount(), countToRemove);
               stackInInventory.shrink(amountToRemove);
               countToRemove -= amountToRemove;
            }
         }
      }

      return maxDamageRatio;
   }

   public static void consumeIngredients(Player player, GuiRecipeLoader.RecipeDefinition recipe) {
      consumeIngredientsAndGetDamageRatio(player, recipe);
   }

   public static void syncFromServer(Map<ResourceLocation, GuiRecipeLoader.RecipeDefinition> serverRecipes) {
      RECIPES.clear();
      RECIPES.putAll(serverRecipes);
      WeaponList.updateFromRecipes(RECIPES.values());
   }

   public record RecipeDefinition(ResourceLocation resultId, int resultCount, List<GuiRecipeLoader.RecipeIngredient> ingredients) {
      public RecipeDefinition(ResourceLocation resultId, List<GuiRecipeLoader.RecipeIngredient> ingredients) {
         this(resultId, 1, ingredients);
      }
   }

   public record RecipeIngredient(Ingredient ingredient, int count, @Nullable String tagName) {
   }
}
