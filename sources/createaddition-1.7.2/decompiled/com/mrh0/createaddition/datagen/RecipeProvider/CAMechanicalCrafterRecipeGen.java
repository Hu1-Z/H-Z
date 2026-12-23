package com.mrh0.createaddition.datagen.RecipeProvider;

import com.mrh0.createaddition.datagen.TagProvider.CATagRegister;
import com.mrh0.createaddition.index.CABlocks;
import com.mrh0.createaddition.index.CAItems;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.data.recipe.MechanicalCraftingRecipeGen;
import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;

public class CAMechanicalCrafterRecipeGen extends MechanicalCraftingRecipeGen {
   GeneratedRecipe ALTERNATOR = this.create(CABlocks.ALTERNATOR::get)
      .recipe(
         b -> b.key('I', CATagRegister.Items.commonTags("plates", "iron"))
            .key('R', CATagRegister.Items.IRON_RODS)
            .key('S', CAItems.COPPER_SPOOL)
            .key('A', AllItems.ANDESITE_ALLOY)
            .patternLine("  A  ")
            .patternLine(" ISI ")
            .patternLine("ISRSI")
            .patternLine(" ISI ")
            .patternLine("  A  ")
      );
   GeneratedRecipe ELECTRIC_MOTOR = this.create(CABlocks.ELECTRIC_MOTOR::get)
      .recipe(
         b -> b.key('A', AllItems.ANDESITE_ALLOY)
            .key('B', CATagRegister.Items.commonTags("plates", "brass"))
            .key('C', CAItems.CAPACITOR)
            .key('R', CATagRegister.Items.IRON_RODS)
            .key('S', CAItems.COPPER_SPOOL)
            .patternLine("  A  ")
            .patternLine(" BSB ")
            .patternLine("BSRSB")
            .patternLine(" BCB ")
      );
   GeneratedRecipe TESLA_COIL = this.create(CABlocks.TESLA_COIL::get)
      .recipe(
         b -> b.key('A', AllItems.ANDESITE_ALLOY)
            .key('B', AllBlocks.BRASS_CASING.asItem())
            .key('C', CAItems.CAPACITOR)
            .key('P', CATagRegister.Items.commonTags("plates", "brass"))
            .key('S', CAItems.COPPER_SPOOL)
            .key('E', AllItems.ELECTRON_TUBE)
            .patternLine("SSS")
            .patternLine(" A ")
            .patternLine("CBC")
            .patternLine("PEP")
      );
   GeneratedRecipe ELECTRIC_PUMP = this.create(CABlocks.ELECTRIC_PUMP::get)
      .recipe(
         b -> b.key('K', Items.DRIED_KELP)
            .key('P', AllBlocks.MECHANICAL_PUMP.asItem())
            .key('S', CAItems.COPPER_SPOOL)
            .key('C', CAItems.CAPACITOR)
            .patternLine(" K ")
            .patternLine("SPS")
            .patternLine(" K ")
            .patternLine(" C ")
      );

   public CAMechanicalCrafterRecipeGen(PackOutput generator, CompletableFuture<Provider> registries) {
      super(generator, registries, "createaddition");
   }
}
