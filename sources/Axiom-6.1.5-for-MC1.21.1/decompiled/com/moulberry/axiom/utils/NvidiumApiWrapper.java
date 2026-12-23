package com.moulberry.axiom.utils;

import me.cortex.nvidium.api0.NvidiumAPI;
import net.fabricmc.loader.api.FabricLoader;

public class NvidiumApiWrapper {
   private static Object nvidiumApi = null;

   public static void setupIfNvidiumInstalled() {
      if (FabricLoader.getInstance().isModLoaded("nvidium")) {
         nvidiumApi = new NvidiumAPI("axiom");
      } else {
         nvidiumApi = null;
      }
   }

   public static boolean isNvidiumAvailable() {
      return nvidiumApi != null;
   }

   public static void hideSection(int x, int y, int z) {
      if (nvidiumApi != null) {
         ((NvidiumAPI)nvidiumApi).hideSection(x, y, z);
      }
   }

   public static void showSection(int x, int y, int z) {
      if (nvidiumApi != null) {
         ((NvidiumAPI)nvidiumApi).showSection(x, y, z);
      }
   }
}
