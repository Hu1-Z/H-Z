package cc.cassian.mru.neoforge;

import cc.cassian.mru.Platform;
import java.nio.file.Path;
import java.util.ArrayList;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

public class NeoforgePlatformImpl implements Platform {
   public static RegisterGuiLayersEvent guiLayersEvent;

   @Override
   public boolean isLoaded(String mod) {
      return ModList.get().isLoaded(mod);
   }

   @Override
   public boolean isLoadingLoaded(String mod) {
      return LoadingModList.get().getModFileById(mod) != null;
   }

   @Override
   public String loader() {
      return "neoforge";
   }

   @Override
   public Path configPath() {
      return FMLPaths.CONFIGDIR.get();
   }

   @Override
   public ArrayList<String> getMods() {
      ArrayList<String> ids = new ArrayList<>();
      ModList.get().getMods().forEach(mod -> ids.add(mod.getModId()));
      return ids;
   }

   @Override
   public boolean isDeveloperEnvironment() {
      return !FMLEnvironment.production;
   }
}
