package com.mrcrayfish.furniture.refurbished.data;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;

public class FurnitureRecipeProvider extends RecipeProvider {
   public FurnitureRecipeProvider(PackOutput output, CompletableFuture<Provider> lookupProvider) {
      super(output, lookupProvider);
   }

   protected void buildRecipes(RecipeOutput output) {
      new CommonRecipeProvider(
            output,
            (modId, recipeName, builder) -> builder.save(output.withConditions(new ICondition[]{new ModLoadedCondition(modId)}), recipeName),
            x$0 -> RecipeProvider.has(x$0),
            x$0 -> RecipeProvider.has(x$0)
         )
         .run();
   }
}
