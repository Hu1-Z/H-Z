package com.mrh0.createaddition.datagen.RecipeProvider;

import com.mrh0.createaddition.index.CABlocks;
import com.mrh0.createaddition.index.CAItems;
import com.simibubi.create.AllFluids;
import com.simibubi.create.api.data.recipe.FillingRecipeGen;
import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Builder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags.Fluids;

public class CAFillingRecipeGen extends FillingRecipeGen {
   GeneratedRecipe CAKE = this.create(
      ResourceLocation.fromNamespaceAndPath("createaddition", "cake"),
      b -> (Builder)((Builder)((Builder)b.require(CAItems.CAKE_BASE_BAKED)).require(Fluids.MILK, 1000)).output(Items.CAKE)
   );
   GeneratedRecipe CHOCOLATE_CAKE = this.create(
      CABlocks.CHOCOLATE_CAKE.getId(),
      b -> (Builder)((Builder)((Builder)b.require(CAItems.CAKE_BASE_BAKED)).require(AllFluids.CHOCOLATE.getSource(), 500))
         .output(CABlocks.CHOCOLATE_CAKE.asItem())
   );
   GeneratedRecipe HONEY_CAKE = this.create(
      CABlocks.HONEY_CAKE.getId(),
      b -> (Builder)((Builder)((Builder)b.require(CAItems.CAKE_BASE_BAKED)).require(Fluids.HONEY, 500)).output(CABlocks.HONEY_CAKE.asItem())
   );

   public CAFillingRecipeGen(PackOutput generator, CompletableFuture<Provider> registries) {
      super(generator, registries, "createaddition");
   }
}
