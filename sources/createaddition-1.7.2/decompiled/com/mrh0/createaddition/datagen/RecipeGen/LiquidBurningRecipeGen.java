package com.mrh0.createaddition.datagen.RecipeGen;

import com.mrh0.createaddition.recipe.liquid_burning.LiquidBurningRecipe;
import com.mrh0.createaddition.recipe.liquid_burning.LiquidBurningRecipeParams;
import com.simibubi.create.api.data.recipe.ProcessingRecipeGen;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

public class LiquidBurningRecipeGen
   extends ProcessingRecipeGen<LiquidBurningRecipeParams, LiquidBurningRecipe, LiquidBurningRecipe.Builder<LiquidBurningRecipe>> {
   public LiquidBurningRecipeGen(PackOutput output, CompletableFuture<Provider> registries, String defaultNamespace) {
      super(output, registries, defaultNamespace);
   }

   protected IRecipeTypeInfo getRecipeType() {
      return LiquidBurningRecipe.TYPE_INFO;
   }

   protected LiquidBurningRecipe.Builder<LiquidBurningRecipe> getBuilder(ResourceLocation id) {
      return new LiquidBurningRecipe.Builder<>(LiquidBurningRecipe::new, id);
   }
}
