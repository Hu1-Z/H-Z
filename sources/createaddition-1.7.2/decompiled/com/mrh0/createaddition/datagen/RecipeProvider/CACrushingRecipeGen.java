package com.mrh0.createaddition.datagen.RecipeProvider;

import com.mrh0.createaddition.datagen.TagProvider.CATagRegister;
import com.mrh0.createaddition.index.CAItems;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.data.recipe.CrushingRecipeGen;
import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import com.simibubi.create.content.decoration.palettes.AllPaletteStoneTypes;
import com.simibubi.create.content.kinetics.crusher.CrushingRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Builder;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.neoforge.common.conditions.TagEmptyCondition;

public class CACrushingRecipeGen extends CrushingRecipeGen {
   GeneratedRecipe DIAMOND = this.create(
      "createaddition",
      () -> Items.DIAMOND,
      b -> (Builder)((Builder)((Builder)b.duration(300)).output(CAItems.DIAMOND_GRIT))
         .withCondition(new NotCondition(new TagEmptyCondition(CATagRegister.Items.DIAMOND_DUSTS)))
   );
   GeneratedRecipe OCHRUM = this.mineralRecyclingCCA(
      "ochrum",
      AllPaletteStoneTypes.OCHRUM,
      b -> (Builder)((Builder)((Builder)((Builder)b.duration(250)).output(0.2F, AllItems.CRUSHED_GOLD)).output(0.2F, Items.GOLD_NUGGET))
         .output(0.2F, CAItems.ELECTRUM_NUGGET)
   );
   GeneratedRecipe TUFF = this.mineralRecyclingCCA(
      "tuff",
      AllPaletteStoneTypes.TUFF,
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.duration(350)).output(0.25F, Items.FLINT)).output(0.1F, Items.GOLD_NUGGET))
                  .output(0.1F, AllItems.COPPER_NUGGET))
               .output(0.1F, AllItems.ZINC_NUGGET))
            .output(0.1F, Items.IRON_NUGGET))
         .output(0.1F, CAItems.ELECTRUM_NUGGET)
   );

   public CACrushingRecipeGen(PackOutput output, CompletableFuture<Provider> provider) {
      super(output, provider, "createaddition");
   }

   protected GeneratedRecipe mineralRecyclingCCA(String name, AllPaletteStoneTypes type, UnaryOperator<Builder<CrushingRecipe>> transform) {
      this.create(
         ResourceLocation.fromNamespaceAndPath("create", name + "_recycling"), b -> transform.apply((Builder<CrushingRecipe>)b.require(type.materialTag))
      );
      return this.create(type.getBaseBlock()::get, transform);
   }
}
