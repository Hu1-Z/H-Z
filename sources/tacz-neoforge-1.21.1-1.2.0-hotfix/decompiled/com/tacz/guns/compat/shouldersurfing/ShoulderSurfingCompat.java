package com.tacz.guns.compat.shouldersurfing;

import net.neoforged.fml.ModList;

public final class ShoulderSurfingCompat {
   private static final String MOD_ID = "shouldersurfing";
   private static boolean INSTALLED = false;

   public static void init() {
      INSTALLED = ModList.get().isLoaded("shouldersurfing");
   }

   public static boolean showCrosshair() {
      return INSTALLED ? ShoulderSurfingCompatInner.showCrosshair() : false;
   }

   public static boolean isInstalled() {
      return INSTALLED;
   }
}
