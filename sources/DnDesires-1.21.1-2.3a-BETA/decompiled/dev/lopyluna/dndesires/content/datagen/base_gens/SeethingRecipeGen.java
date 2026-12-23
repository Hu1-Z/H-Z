package dev.lopyluna.dndesires.content.datagen.base_gens;

import dev.lopyluna.dndesires.content.datagen.recipes.helper.FanProcessingRecipeGen;
import dev.lopyluna.dndesires.content.recipes.SeethingRecipe;
import dev.lopyluna.dndesires.register.DesiresRecipeTypes;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;

public class SeethingRecipeGen extends FanProcessingRecipeGen<SeethingRecipe> {
   public SeethingRecipeGen(PackOutput output, CompletableFuture<Provider> registries, String defaultNamespace) {
      super(output, registries, defaultNamespace);
   }

   protected DesiresRecipeTypes getRecipeType() {
      return DesiresRecipeTypes.SEETHING;
   }
}
