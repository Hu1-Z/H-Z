package com.railwayteam.railways.neoforge.datagen;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.base.data.RailwaysHatOffsetGenerator;
import com.railwayteam.railways.base.data.recipe.RailwaysSequencedAssemblyRecipeGen;
import com.railwayteam.railways.base.data.recipe.RailwaysStandardRecipeGen;
import com.railwayteam.railways.base.data.recipe.neoforge.RailwaysMechanicalCraftingRecipeGenImpl;
import com.railwayteam.railways.base.data.recipe.processing.RailwaysItemApplicationRecipeGen;
import com.railwayteam.railways.base.data.recipe.processing.RailwaysMixingRecipeGen;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.DataGenerator.PackGenerator;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = "railways", bus = Bus.MOD)
public class DataGenerators {
   @SubscribeEvent
   public static void onGatherData(GatherDataEvent event) {
      PackGenerator pack = event.getGenerator().getVanillaPack(true);
      Railways.gatherData(pack);
      boolean runServer = event.includeServer();
      DataGenerator generator = event.getGenerator();
      CompletableFuture<Provider> lookupProvider = event.getLookupProvider();
      PackOutput packOutput = generator.getPackOutput();
      generator.addProvider(runServer, new RailwaysGeneratedEntriesProvider(packOutput, lookupProvider));
      final RailwaysSequencedAssemblyRecipeGen sequencedAssembly = RailwaysSequencedAssemblyRecipeGen.create(packOutput, lookupProvider);
      final RailwaysStandardRecipeGen standardRecipes = RailwaysStandardRecipeGen.create(packOutput, lookupProvider);
      final RailwaysMechanicalCraftingRecipeGenImpl mechanicalCrafting = RailwaysMechanicalCraftingRecipeGenImpl.createImpl(packOutput, lookupProvider);
      final RailwaysMixingRecipeGen mixingRecipes = new RailwaysMixingRecipeGen(packOutput, lookupProvider);
      final RailwaysItemApplicationRecipeGen itemApplicationRecipes = new RailwaysItemApplicationRecipeGen(packOutput, lookupProvider);
      generator.addProvider(runServer, new RecipeProvider(packOutput, lookupProvider) {
         protected void buildRecipes(@NotNull RecipeOutput output) {
            sequencedAssembly.buildRecipes(output);
            standardRecipes.buildRecipes(output);
            mechanicalCrafting.buildRecipes(output);
            mixingRecipes.buildRecipes(output);
            itemApplicationRecipes.buildRecipes(output);
         }
      });
      generator.addProvider(runServer, new RailwaysHatOffsetGenerator(packOutput, lookupProvider));
      generator.addProvider(runServer, new CompatTrackLootTableProvider(packOutput, lookupProvider));
      generator.addProvider(runServer, new CompatTrackTagProvider(packOutput, lookupProvider));
   }
}
