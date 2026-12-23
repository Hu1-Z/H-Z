package biomesoplenty.neoforge.datagen;

import biomesoplenty.init.ModBiomes;
import biomesoplenty.init.ModDamageTypes;
import biomesoplenty.init.ModJukeboxSongs;
import biomesoplenty.neoforge.datagen.provider.BOPDataMapProvider;
import biomesoplenty.neoforge.datagen.provider.BOPLootTableProvider;
import biomesoplenty.neoforge.datagen.provider.BOPRecipeProvider;
import biomesoplenty.util.worldgen.BOPFeatureUtils;
import biomesoplenty.util.worldgen.BOPPlacementUtils;
import biomesoplenty.worldgen.carver.BOPConfiguredCarvers;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.Cloner.Factory;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.registries.RegistriesDatapackGenerator;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(bus = Bus.MOD, modid = "biomesoplenty")
public class DataGenerationHandler {
   private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
      .add(Registries.CONFIGURED_CARVER, BOPConfiguredCarvers::bootstrap)
      .add(Registries.CONFIGURED_FEATURE, BOPFeatureUtils::bootstrap)
      .add(Registries.PLACED_FEATURE, BOPPlacementUtils::bootstrap)
      .add(Registries.BIOME, ModBiomes::bootstrapBiomes)
      .add(Registries.DAMAGE_TYPE, ModDamageTypes::bootstrap)
      .add(Registries.JUKEBOX_SONG, ModJukeboxSongs::bootstrap);

   @SubscribeEvent
   public static void onGatherData(GatherDataEvent event) {
      DataGenerator generator = event.getGenerator();
      PackOutput output = generator.getPackOutput();
      ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
      CompletableFuture<Provider> lookupProvider = event.getLookupProvider();
      RegistriesDatapackGenerator datapackProvider = (RegistriesDatapackGenerator)generator.addProvider(
         event.includeServer(),
         new RegistriesDatapackGenerator(output, event.getLookupProvider().thenApply(r -> constructRegistries(r, BUILDER)), Set.of("biomesoplenty"))
      );
      generator.addProvider(event.includeServer(), new BOPRecipeProvider(output, lookupProvider));
      generator.addProvider(event.includeServer(), BOPLootTableProvider.create(output, lookupProvider));
      generator.addProvider(event.includeServer(), new BOPDataMapProvider(output, lookupProvider));
   }

   private static Provider constructRegistries(Provider original, RegistrySetBuilder datapackEntriesBuilder) {
      Factory clonerFactory = new Factory();
      HashSet<? extends ResourceKey<? extends Registry<?>>> builderKeys = new HashSet<>(datapackEntriesBuilder.getEntryKeys());
      RegistryDataLoader.WORLDGEN_REGISTRIES.stream().forEach(data -> {
         if (!builderKeys.contains(data.key())) {
            datapackEntriesBuilder.add(data.key(), context -> {});
         }

         data.runWithArguments(clonerFactory::addCodec);
      });
      return datapackEntriesBuilder.buildPatch(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY), original, clonerFactory).patches();
   }
}
