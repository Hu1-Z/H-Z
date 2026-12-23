package dev.rilith.swinginglanterns.client.ui.core;

public final class UiPlatformHooks {
   private static volatile String loaderName;
   private static volatile boolean debugKeyAppliesLive;
   private static volatile String modVersion;

   private UiPlatformHooks() {
   }

   public static void setModVersion(String version) {
      modVersion = version != null && !version.isBlank() ? version.trim() : null;
   }

   public static String modVersion() {
      return displayVersion(modVersion);
   }

   public static String displayVersion(String declared) {
      if (declared == null) {
         return null;
      }

      String rest = declared;

      while (true) {
         int dash = rest.indexOf(45);
         if (dash <= 0 || dash == rest.length() - 1 || !Character.isDigit(rest.charAt(dash + 1))) {
            return rest;
         }

         for (int i = 0; i < dash; i++) {
            char ch = rest.charAt(i);
            if (ch != '.' && (ch < '0' || ch > '9')) {
               return rest;
            }
         }

         rest = rest.substring(dash + 1);
      }
   }

   public static void setLoaderName(String name) {
      loaderName = name;
   }

   public static String loaderName() {
      return loaderName;
   }

   public static void setDebugKeyAppliesLive(boolean live) {
      debugKeyAppliesLive = live;
   }

   public static boolean debugKeyAppliesLive() {
      return debugKeyAppliesLive;
   }
}
