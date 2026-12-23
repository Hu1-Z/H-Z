package com.mrcrayfish.framework.platform.services;

import com.mrcrayfish.framework.api.Environment;

public interface IPlatformHelper {
   IPlatformHelper.Platform getPlatform();

   boolean isModLoaded(String var1);

   String getModName(String var1);

   boolean isDevelopmentEnvironment();

   default String getEnvironmentName() {
      return this.isDevelopmentEnvironment() ? "development" : "production";
   }

   Environment getEnvironment();

   enum Platform {
      FORGE,
      FABRIC;

      public boolean isForge() {
         return this == FORGE;
      }

      public boolean isFabric() {
         return this == FABRIC;
      }
   }
}
