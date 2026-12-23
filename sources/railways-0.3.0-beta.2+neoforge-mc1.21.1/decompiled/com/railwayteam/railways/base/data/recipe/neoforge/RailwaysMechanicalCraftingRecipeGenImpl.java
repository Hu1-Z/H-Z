package com.railwayteam.railways.base.data.recipe.neoforge;

import com.railwayteam.railways.base.data.recipe.RailwaysMechanicalCraftingRecipeGen;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import org.jetbrains.annotations.NotNull;

public class RailwaysMechanicalCraftingRecipeGenImpl extends RailwaysMechanicalCraftingRecipeGen {
   protected RailwaysMechanicalCraftingRecipeGenImpl(PackOutput pPackoutput, CompletableFuture<Provider> lookupProvider) {
      super(pPackoutput, lookupProvider);
   }

   public static RailwaysMechanicalCraftingRecipeGenImpl createImpl(PackOutput gen, CompletableFuture<Provider> lookupProvider) {
      return new RailwaysMechanicalCraftingRecipeGenImpl(gen, lookupProvider);
   }

   public static RecipeProvider create(PackOutput gen, CompletableFuture<Provider> lookupProvider) {
      final RailwaysMechanicalCraftingRecipeGenImpl provider = new RailwaysMechanicalCraftingRecipeGenImpl(gen, lookupProvider);
      return new RecipeProvider(gen, lookupProvider) {
         protected void buildRecipes(@NotNull RecipeOutput writer) {
            provider.buildRecipes(writer);
         }
      };
   }
}
