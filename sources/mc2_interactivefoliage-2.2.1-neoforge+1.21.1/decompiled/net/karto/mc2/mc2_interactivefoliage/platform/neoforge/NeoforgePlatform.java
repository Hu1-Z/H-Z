package net.karto.mc2.mc2_interactivefoliage.platform.neoforge;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.karto.mc2.mc2_interactivefoliage.platform.Platform;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforgespi.language.IModFileInfo;

public class NeoforgePlatform implements Platform {
   @Override
   public boolean isModLoaded(String modId) {
      return ModList.get().isLoaded(modId);
   }

   @Override
   public Path configDir() {
      return FMLPaths.CONFIGDIR.get();
   }

   @Override
   public Platform.ModLoader loader() {
      return Platform.ModLoader.NEOFORGE;
   }

   @Override
   public List<byte[]> readAll(String path) {
      List<byte[]> found = new ArrayList<>();

      for (IModFileInfo file : ModList.get().getModFiles()) {
         try {
            Path at = file.getFile().findResource(new String[]{path});
            if (Files.exists(at)) {
               found.add(Files.readAllBytes(at));
            }
         } catch (IOException var6) {
         }
      }

      return found;
   }
}
