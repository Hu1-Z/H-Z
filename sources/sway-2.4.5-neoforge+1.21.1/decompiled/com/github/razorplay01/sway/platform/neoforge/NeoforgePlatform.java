package com.github.razorplay01.sway.platform.neoforge;

import com.github.razorplay01.sway.platform.Platform;
import java.nio.file.Path;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;

public class NeoforgePlatform implements Platform {
   @Override
   public boolean isModLoaded(String modId) {
      return ModList.get().isLoaded(modId);
   }

   @Override
   public Platform.ModLoader loader() {
      return Platform.ModLoader.NEOFORGE;
   }

   @Override
   public String mcVersion() {
      return "";
   }

   @Override
   public boolean isDevelopmentEnvironment() {
      return !FMLLoader.isProduction();
   }

   @Override
   public Path getConfigDir() {
      return FMLPaths.CONFIGDIR.get();
   }
}
