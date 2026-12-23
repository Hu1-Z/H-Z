package com.euphoriapatches.euphoria_patcher.util.mod;

import com.euphoriapatches.euphoria_patcher.util.ReflectionUtils;
import java.nio.file.Path;

public abstract class ModLoaderSpecifics {
   public static final String FABRIC = "Fabric";
   public static final String FORGE = "Forge";
   public static final String NEOFORGE = "NeoForge";
   public static final String FORGE_LEGACY = "ForgeLegacy";
   public static final String FORGE_1_7_10 = "Forge1.7.10";
   private static ModLoaderSpecifics instance;
   private static boolean instanceLogged = false;
   private Path defaultShaderpacksPath;

   public static void setInstance(ModLoaderSpecifics impl) {
      instance = impl;
      if (!instanceLogged && impl != null) {
         instanceLogged = true;
      }
   }

   public static ModLoaderSpecifics getInstance() {
      if (instance == null) {
         throw new IllegalStateException(
            "[EuphoriaPatcher] ModLoaderSpecifics instance not set! This indicates a serious initialization error. - ModLoaderSpecifics getInstance() called before setInstance()"
         );
      } else {
         return instance;
      }
   }

   public abstract String getInstanceName();

   public abstract Path getShaderpacksPath();

   public abstract Path getConfigDirectory();

   public abstract boolean serverCheck();

   public abstract String getCurrentDimension();

   public abstract boolean isCurrentDimensionInMappings();

   public abstract boolean setClipboard(String var1);

   public abstract boolean isTimeAdvancing();

   public abstract Object getLevel();

   public abstract String getCurrentBiomeName();

   public abstract boolean isCurrentBiomeModded();

   public static String getInstanceNameStatic() {
      return getInstance().getInstanceName();
   }

   public static boolean isInstance(String name) {
      return getInstance().getInstanceName().equals(name);
   }

   protected Path resolveShaderpacks(Path fallback) {
      this.defaultShaderpacksPath = fallback;

      try {
         Class<?> irisClass = ReflectionUtils.firstClass("net.irisshaders.iris.Iris", "net.coderbot.iris.Iris");
         if (irisClass == null) {
            return fallback;
         }

         Object result = irisClass.getMethod("getShaderpacksDirectory").invoke(null);
         return result instanceof Path ? (Path)result : fallback;
      } catch (Throwable t) {
         return fallback;
      }
   }

   public static Path shaderpacks() {
      return getInstance().getShaderpacksPath();
   }

   public static Path defaultShaderpacks() {
      return getInstance().defaultShaderpacksPath;
   }

   public static Path gameDirectory() {
      return defaultShaderpacks().getParent();
   }

   public static Path configDirectory() {
      return getInstance().getConfigDirectory();
   }

   public static boolean serverCheckStatic() {
      return getInstance().serverCheck();
   }

   public static String getCurrentDimensionStatic() {
      return getInstance().getCurrentDimension();
   }

   public static boolean isCurrentDimensionInMappingsStatic() {
      return getInstance().isCurrentDimensionInMappings();
   }

   public static boolean setClipboardStatic(String str) {
      return getInstance().setClipboard(str);
   }

   public static boolean isTimeAdvancingStatic() {
      return getInstance().isTimeAdvancing();
   }

   public static Object getLevelStatic() {
      return getInstance().getLevel();
   }

   public static String getCurrentBiomeNameStatic() {
      return getInstance().getCurrentBiomeName();
   }

   public static boolean isCurrentBiomeModdedStatic() {
      return getInstance().isCurrentBiomeModded();
   }
}
