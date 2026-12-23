package bin.cnpcplus.recipe.runtime;

import bin.cnpcplus.recipe.MatchResult;
import bin.cnpcplus.recipe.id.RecipeIds;
import net.minecraft.world.inventory.CraftingContainer;
import noppes.npcs.controllers.RecipeController;
import noppes.npcs.controllers.data.RecipeCarpentry;

public final class RecipeRuntime {
   public static final RecipeRuntime INSTANCE = new RecipeRuntime();

   private RecipeRuntime() {
   }

   public RecipeCarpentry getBySyncId(int syncId) {
      return RecipeIds.INSTANCE.bySyncId(syncId);
   }

   public MatchResult findMatchingAnvil(CraftingContainer container) {
      return container != null && RecipeController.instance != null
         ? RecipeMatcher.findMatching(container, RecipeController.instance.anvilRecipes.values())
         : MatchResult.MISS;
   }

   public RecipeCarpentry findMatchingRecipe(CraftingContainer container) {
      MatchResult r = this.findMatchingAnvil(container);
      return r.hit() ? r.recipe : null;
   }
}
