package com.github.razorplay01.sway.platform;

import java.nio.file.Path;

public interface Platform {
   boolean isModLoaded(String var1);

   Platform.ModLoader loader();

   String mcVersion();

   boolean isDevelopmentEnvironment();

   default boolean isDebug() {
      return this.isDevelopmentEnvironment();
   }

   Path getConfigDir();

   enum ModLoader {
      FABRIC,
      NEOFORGE,
      FORGE,
      QUILT;
   }
}
