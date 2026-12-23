package com.mrh0.createaddition.datagen.RecipeGen;

import com.mrh0.createaddition.recipe.rolling.RollingRecipe;
import com.simibubi.create.api.data.recipe.StandardProcessingRecipeGen;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;

public class RollingRecipeGen extends StandardProcessingRecipeGen<RollingRecipe> {
   public RollingRecipeGen(PackOutput output, CompletableFuture<Provider> registries, String defaultNamespace) {
      super(output, registries, defaultNamespace);
   }

   protected IRecipeTypeInfo getRecipeType() {
      return RollingRecipe.TYPE_INFO;
   }
}
