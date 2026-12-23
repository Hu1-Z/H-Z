package com.copycatsplus.copycats.datagen.recipes.gen;

import com.copycatsplus.copycats.Copycats;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import org.jetbrains.annotations.NotNull;

public abstract class CopycatsRecipeProvider extends RecipeProvider {
   protected static final List<GeneratedRecipeBuilder.GeneratedRecipe> all = new ArrayList<>();

   public CopycatsRecipeProvider(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries);
   }

   public static GeneratedRecipeBuilder.GeneratedRecipe register(GeneratedRecipeBuilder.GeneratedRecipe recipe) {
      all.add(recipe);
      return recipe;
   }

   public void buildRecipes(@NotNull RecipeOutput output) {
      all.forEach(recipe -> recipe.register(output));
      Copycats.LOGGER.info("{} registered {} recipe{}", new Object[]{this.getName(), all.size(), all.size() == 1 ? "" : "s"});
   }
}
