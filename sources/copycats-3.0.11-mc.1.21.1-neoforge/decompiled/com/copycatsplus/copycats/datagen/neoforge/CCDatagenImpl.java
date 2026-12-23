package com.copycatsplus.copycats.datagen.neoforge;

import com.copycatsplus.copycats.datagen.CCDatagen;
import com.copycatsplus.copycats.datagen.recipes.CCStandardRecipes;
import com.copycatsplus.copycats.datagen.recipes.gen.CopycatsRecipeProvider;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class CCDatagenImpl extends CCDatagen {
   protected static final List<CopycatsRecipeProvider> GENERATORS = new ArrayList<>();

   public static void gatherDataHighPriority(GatherDataEvent event) {
      if (event.getMods().contains("copycats")) {
         addExtraRegistrateData();
      }
   }

   public static void gatherData(GatherDataEvent event) {
      if (event.getMods().contains("copycats")) {
         DataGenerator generator = event.getGenerator();
         PackOutput output = generator.getPackOutput();
         CompletableFuture<Provider> lookupProvider = event.getLookupProvider();
         generator.addProvider(event.includeServer(), new CCStandardRecipes(output, lookupProvider));
      }
   }
}
