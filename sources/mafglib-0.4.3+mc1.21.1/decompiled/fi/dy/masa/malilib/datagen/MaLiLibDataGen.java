package fi.dy.masa.malilib.datagen;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.packs.PackType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.thinkingstudio.mafglib.helper.RuntimePackHelper;

public class MaLiLibDataGen {
   public static void onInitializeDataGenerator(AddPackFindersEvent event) {
      PackType type = event.getPackType();
      CompletableFuture<Provider> lookupProvider = CompletableFuture.completedFuture(RegistryLayer.createRegistryAccess().compositeAccess());
      if (type == PackType.SERVER_DATA) {
         RuntimePackHelper pack = RuntimePackHelper.simpleRuntimePack("mafglib", type);
         PackOutput output = pack.getPackOutput();
         ExistingFileHelper existingFileHelper = pack.getExistingFileHelper();
         BlockTagDataGenerator blockTag = new BlockTagDataGenerator(output, lookupProvider, existingFileHelper);
         pack.addDataProvider(blockTag);
         event.addRepositorySource(pack);
      }
   }
}
