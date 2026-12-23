package sereneseasons.datagen;

import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import sereneseasons.datagen.provider.SSRecipeProvider;

@EventBusSubscriber(bus = Bus.MOD)
public class DataGenerationHandler {
   @SubscribeEvent
   public static void onGatherData(GatherDataEvent event) {
      DataGenerator generator = event.getGenerator();
      PackOutput output = generator.getPackOutput();
      ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
      generator.addProvider(event.includeClient(), new SSBlockStateProvider(output, existingFileHelper));
      generator.addProvider(event.includeClient(), new SSItemModelProvider(output, existingFileHelper));
      generator.addProvider(event.includeServer(), new SSRecipeProvider(output, event.getLookupProvider()));
   }
}
