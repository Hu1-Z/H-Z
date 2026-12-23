package com.moulberry.axiom.utils;

import net.fabricmc.loader.api.FabricLoader;
import net.irisshaders.iris.api.v0.IrisApi;

public class IrisApiWrapper {
   private static Object irisApi = null;

   public static void setupIfIrisInstalled() {
      if (FabricLoader.getInstance().isModLoaded("iris")) {
         irisApi = IrisApi.getInstance();
      } else {
         irisApi = null;
      }
   }

   public static boolean isUsingShaders() {
      return irisApi == null ? false : ((IrisApi)irisApi).isShaderPackInUse();
   }
}
