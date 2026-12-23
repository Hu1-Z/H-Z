package com.mrcrayfish.furniture.refurbished.platform.services;

public interface IPlatformHelper {
   IPlatformHelper.Platform getPlatform();

   boolean isModLoaded(String var1);

   boolean isDevelopmentEnvironment();

   default String getEnvironmentName() {
      return this.isDevelopmentEnvironment() ? "development" : "production";
   }

   enum Platform {
      FORGE,
      NEOFORGE,
      FABRIC;

      public boolean isForge() {
         return this == FORGE;
      }

      public boolean isFabric() {
         return this == FABRIC;
      }

      public boolean isNeoForge() {
         return this == NEOFORGE;
      }
   }
}
