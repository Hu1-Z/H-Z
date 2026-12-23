package com.mrh0.createaddition.datagen.RecipeProvider;

import com.mrh0.createaddition.datagen.TagProvider.CATagRegister;
import com.mrh0.createaddition.index.CAItems;
import com.simibubi.create.api.data.recipe.PressingRecipeGen;
import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Builder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

public class CAPressingRecipeGen extends PressingRecipeGen {
   GeneratedRecipe ZINC = this.create(
      ResourceLocation.fromNamespaceAndPath("createaddition", "zinc_ingot"),
      b -> (Builder)((Builder)b.require(CATagRegister.Items.ZINC_INGOTS)).output(CAItems.ZINC_SHEET)
   );
   GeneratedRecipe ELECTRUM = this.create(
      ResourceLocation.fromNamespaceAndPath("createaddition", "electrum_ingot"),
      b -> (Builder)((Builder)b.require(CATagRegister.Items.ELECTRUM_INGOTS)).output(CAItems.ELECTRUM_SHEET)
   );

   public CAPressingRecipeGen(PackOutput generator, CompletableFuture<Provider> registries) {
      super(generator, registries, "createaddition");
   }
}
