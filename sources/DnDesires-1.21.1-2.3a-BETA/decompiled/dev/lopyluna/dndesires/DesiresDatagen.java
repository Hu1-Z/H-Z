package dev.lopyluna.dndesires;

import com.google.gson.JsonElement;
import com.simibubi.create.foundation.utility.FilesHelper;
import com.tterrag.registrate.providers.ProviderType;
import dev.lopyluna.dndesires.content.datagen.DatagenTags;
import dev.lopyluna.dndesires.content.datagen.DesiresRecipeProvider;
import dev.lopyluna.dndesires.content.datagen.recipes.MechanicalCraftingGen;
import dev.lopyluna.dndesires.register.DesiresSoundEvents;
import dev.lopyluna.dndesires.register.client.DesiresKeys;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class DesiresDatagen {
   public static void gatherDataHighPriority(GatherDataEvent event) {
      if (event.getMods().contains("dndesires")) {
         addExtraRegistrateData();
      }
   }

   public static void gatherData(GatherDataEvent event) {
      if (event.getMods().contains("dndesires")) {
         DataGenerator generator = event.getGenerator();
         PackOutput output = generator.getPackOutput();
         CompletableFuture<Provider> lookupProvider = event.getLookupProvider();
         ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
         generator.addProvider(event.includeClient(), DesiresSoundEvents.provider(generator));
         generator.addProvider(event.includeServer(), new MechanicalCraftingGen(output, lookupProvider));
         if (event.includeServer()) {
            DesiresRecipeProvider.registerAllProcessing(generator, output, lookupProvider);
         }
      }
   }

   private static void addExtraRegistrateData() {
      DatagenTags.addGenerators();
      DnDesires.REG.addDataGenerator(ProviderType.LANG, provider -> {
         BiConsumer<String, String> langConsumer = provider::add;
         DesiresSoundEvents.provideLang(langConsumer);
         DesiresKeys.provideLang(langConsumer);
      });
   }

   private static void provideDefaultLang(String fileName, BiConsumer<String, String> consumer) {
      String path = "assets/dndesires/lang/default/" + fileName + ".json";
      JsonElement jsonElement = FilesHelper.loadJsonResource(path);
      if (jsonElement == null) {
         throw new IllegalStateException(String.format("Could not find default lang file: %s", path));
      }

      for (Entry<String, JsonElement> entry : jsonElement.getAsJsonObject().entrySet()) {
         consumer.accept(entry.getKey(), entry.getValue().getAsString());
      }
   }
}
