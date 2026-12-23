package dev.lopyluna.dndesires.content.datagen.base_gens;

import com.simibubi.create.api.data.recipe.StandardProcessingRecipeGen;
import com.simibubi.create.content.kinetics.mixer.CompactingRecipe;
import dev.lopyluna.dndesires.register.DesiresRecipeTypes;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;

public class HydraulicCompactingRecipeGen extends StandardProcessingRecipeGen<CompactingRecipe> {
   public HydraulicCompactingRecipeGen(PackOutput output, CompletableFuture<Provider> registries, String defaultNamespace) {
      super(output, registries, defaultNamespace);
   }

   protected DesiresRecipeTypes getRecipeType() {
      return DesiresRecipeTypes.HYDRAULIC_COMPACTING;
   }
}
