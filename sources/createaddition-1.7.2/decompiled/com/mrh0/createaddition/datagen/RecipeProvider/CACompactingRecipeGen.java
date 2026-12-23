package com.mrh0.createaddition.datagen.RecipeProvider;

import com.mrh0.createaddition.index.CAFluids;
import com.mrh0.createaddition.index.CAItems;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.data.recipe.CompactingRecipeGen;
import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Builder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags.Items;

public class CACompactingRecipeGen extends CompactingRecipeGen {
   GeneratedRecipe BIOMASS_PELLET = this.create(
      CAItems.BIOMASS_PELLET.getId(), b -> (Builder)((Builder)((Builder)b.require(CAItems.BIOMASS)).output(Fluids.WATER, 50)).output(CAItems.BIOMASS_PELLET)
   );
   GeneratedRecipe CAKE_BASE = this.create(
      CAItems.CAKE_BASE.getId(),
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)b.require(Items.EGGS)).require(net.minecraft.world.item.Items.SUGAR))
               .require(net.minecraft.world.item.Items.SUGAR))
            .require(AllItems.DOUGH))
         .output(CAItems.CAKE_BASE)
   );
   GeneratedRecipe SEED_OIL = this.create(
      ResourceLocation.fromNamespaceAndPath("createaddition", "seed_oil"),
      b -> (Builder)((Builder)b.require(Items.SEEDS)).output(CAFluids.SEED_OIL.getSource().getSource(), 100)
   );

   public CACompactingRecipeGen(PackOutput generator, CompletableFuture<Provider> provider) {
      super(generator, provider, "createaddition");
   }
}
