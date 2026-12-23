package com.yuushya.neoforge;

import java.nio.file.Path;
import net.neoforged.fml.loading.FMLPaths;

public class YuushyaExpectPlatformImpl {
   public static Path getConfigDirectory() {
      return FMLPaths.CONFIGDIR.get();
   }
}
