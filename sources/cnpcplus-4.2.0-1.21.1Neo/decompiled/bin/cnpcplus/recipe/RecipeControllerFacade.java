package bin.cnpcplus.recipe;

import bin.cnpcplus.recipe.id.RecipeIds;
import bin.cnpcplus.recipe.runtime.RecipeRuntime;
import bin.cnpcplus.recipe.services.RecipeServices;
import bin.cnpcplus.recipe.storage.RecipeStorage;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import noppes.npcs.CustomNpcs;
import noppes.npcs.controllers.RecipeController;
import noppes.npcs.controllers.data.RecipeCarpentry;

public final class RecipeControllerFacade {
   private RecipeControllerFacade() {
   }

   public static void loadAll(Provider provider, RecipeController controller) {
      RecipeStorage.INSTANCE.loadAll(provider, controller);
      reloadGlobalRecipes(controller);
   }

   public static void reloadGlobalRecipes(RecipeController controller) {
      RecipeServices.reloadGlobalIntoRecipeManager(controller);
   }

   public static RecipeCarpentry saveRecipe(RecipeCarpentry recipe, RecipeController controller) {
      return saveRecipe(recipe, controller, -1);
   }

   public static RecipeCarpentry saveRecipe(RecipeCarpentry recipe, RecipeController controller, int preferredSyncId) {
      if (recipe == null) {
         return null;
      }

      if (recipe.name == null || recipe.name.isEmpty()) {
         recipe.name = "unnamed";
      }

      Integer syncId = preferredSyncId > 0 ? preferredSyncId : null;
      if (syncId == null) {
         syncId = RecipeIds.INSTANCE.syncIdOfRecipe(recipe);
      }

      if (syncId != null && RecipeIds.INSTANCE.bySyncId(syncId) != null) {
         ResourceLocation oldLoc = RecipeIds.INSTANCE.locationBySyncId(syncId);
         if (oldLoc != null) {
            controller.globalRecipes.remove(oldLoc);
            controller.anvilRecipes.remove(oldLoc);
         }

         String base = recipe.name;
         int n = 0;

         while (nameTakenByOther(recipe.name, syncId)) {
            recipe.name = base + "_" + ++n;
         }

         RecipeIds.INSTANCE.unregister(syncId);
         RecipeIds.INSTANCE.register(recipe, syncId);
      } else {
         String base = recipe.name;
         int n = 0;

         while (RecipeIds.INSTANCE.syncIdByName(recipe.name) != null) {
            recipe.name = base + "_" + ++n;
         }

         RecipeIds.INSTANCE.register(recipe);
         syncId = RecipeIds.INSTANCE.syncIdOfRecipe(recipe);
      }

      ResourceLocation loc = RecipeIds.INSTANCE.locationOf(syncId != null ? syncId : 0);
      controller.globalRecipes.remove(loc);
      controller.anvilRecipes.remove(loc);
      purgeNameFromMaps(controller, recipe.name, loc);
      if (recipe.isGlobal) {
         controller.globalRecipes.put(loc, recipe);
      } else {
         controller.anvilRecipes.put(loc, recipe);
      }

      if (CustomNpcs.Server != null) {
         RecipeStorage.INSTANCE.saveAll(CustomNpcs.Server.registryAccess(), controller);
      }

      RecipeServices.updateGlobalRecipe(loc, recipe);
      return recipe;
   }

   private static boolean nameTakenByOther(String name, int selfSyncId) {
      Integer id = RecipeIds.INSTANCE.syncIdByName(name);
      return id != null && id != selfSyncId;
   }

   private static void purgeNameFromMaps(RecipeController controller, String name, ResourceLocation keepLoc) {
      if (name != null) {
         controller.globalRecipes
            .entrySet()
            .removeIf(e -> e.getValue() != null && name.equals(((RecipeCarpentry)e.getValue()).name) && !((ResourceLocation)e.getKey()).equals(keepLoc));
         controller.anvilRecipes
            .entrySet()
            .removeIf(e -> e.getValue() != null && name.equals(((RecipeCarpentry)e.getValue()).name) && !((ResourceLocation)e.getKey()).equals(keepLoc));
      }
   }

   public static RecipeCarpentry delete(int syncId, RecipeController controller) {
      RecipeCarpentry recipe = RecipeIds.INSTANCE.bySyncId(syncId);
      if (recipe == null) {
         return new RecipeCarpentry("");
      }

      ResourceLocation loc = RecipeIds.INSTANCE.locationBySyncId(syncId);
      if (loc != null) {
         controller.globalRecipes.remove(loc);
         controller.anvilRecipes.remove(loc);
      }

      RecipeIds.INSTANCE.unregister(syncId);
      if (CustomNpcs.Server != null) {
         RecipeStorage.INSTANCE.saveAll(CustomNpcs.Server.registryAccess(), controller);
      }

      if (loc != null) {
         RecipeServices.updateGlobalRecipe(loc, null);
      }

      return recipe;
   }

   public static RecipeCarpentry getRecipe(int syncId) {
      return RecipeIds.INSTANCE.bySyncId(syncId);
   }

   public static RecipeCarpentry findMatchingRecipe(CraftingContainer container) {
      return RecipeRuntime.INSTANCE.findMatchingRecipe(container);
   }
}
