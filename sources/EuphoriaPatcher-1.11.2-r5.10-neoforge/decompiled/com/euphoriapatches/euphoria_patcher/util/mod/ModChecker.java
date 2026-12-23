package com.euphoriapatches.euphoria_patcher.util.mod;

import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.ReflectionUtils;
import java.lang.reflect.Field;
import java.util.EnumMap;

public class ModChecker {
   private static final String IRIS = "iris";
   private static final String OCULUS = "oculus";
   private static final String OPTIFINE = "optifine";
   private static final String ANGELICA = "angelica";
   private static final String NEOCULUS = "neoculus";
   private static Class<?> cachedIrisClass = null;
   private static boolean irisClassSearched = false;
   private static String cachedIrisLikeLoader = null;
   private static final String MODERN_IRIS_CLASS = "net.irisshaders.iris.Iris";
   private static final String LEGACY_IRIS_CLASS = "net.coderbot.iris.Iris";
   private static final EnumMap<ModChecker.ModNames, Boolean> modNameCache = new EnumMap<>(ModChecker.ModNames.class);

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ModChecker] " + message);
   }

   public static boolean isModPresent(ModChecker.ModNames modName) {
      Boolean cached = modNameCache.get(modName);
      if (cached != null) {
         debugLog("Cached mod found for " + modName + ": " + cached);
         return cached;
      } else {
         boolean present = modName.isPresent();
         modNameCache.put(modName, present);
         return present;
      }
   }

   public static String[] getClassNames(ModChecker.ModNames modName) {
      return modName.getClassNames();
   }

   private static boolean hasAnyClass(String... classNames) {
      for (String className : classNames) {
         if (ReflectionUtils.checkClassExists(className)) {
            return true;
         }
      }

      return false;
   }

   public static Class<?> findIrisClass() {
      if (irisClassSearched) {
         return cachedIrisClass;
      }

      irisClassSearched = true;
      if (ReflectionUtils.checkClassExists("net.irisshaders.iris.Iris")) {
         try {
            cachedIrisClass = Class.forName("net.irisshaders.iris.Iris");
            return cachedIrisClass;
         } catch (ClassNotFoundException e) {
            debugLog("Class exists but couldn't load: net.irisshaders.iris.Iris");
         }
      }

      if (ReflectionUtils.checkClassExists("net.coderbot.iris.Iris")) {
         try {
            cachedIrisClass = Class.forName("net.coderbot.iris.Iris");
            return cachedIrisClass;
         } catch (ClassNotFoundException e) {
            debugLog("Class exists but couldn't load: net.coderbot.iris.Iris");
         }
      }

      cachedIrisClass = null;
      return null;
   }

   private static String getModIdFromIrisClass(Class<?> classObj) {
      try {
         try {
            Field modNameField = classObj.getField("MODNAME");
            Object modNameValue = modNameField.get(null);
            if (modNameValue instanceof String) {
               String modName = (String)modNameValue;
               debugLog("Found MODNAME field in " + classObj.getName() + ": " + modName);
               switch (modName) {
                  case "Iris":
                     debugLog("Detected Iris via MODNAME='Iris'");
                     return "iris";
                  case "Oculus":
                  case "Emberlens":
                     debugLog("Detected Oculus via MODNAME='" + modName + "'");
                     return "oculus";
                  case "AngelicaShaders":
                     debugLog("Detected Angelica via MODNAME='AngelicaShaders'");
                     return "angelica";
                  case "NeOculus":
                     debugLog("Detected NeOculus  via MODNAME='NeOculus'");
                     return "neoculus";
               }
            }
         } catch (NoSuchFieldException e) {
            debugLog("MODNAME field not found");
         }
      } catch (Exception e) {
         debugLog("Error reading fields from " + classObj.getName() + ": " + e.getMessage());
      }

      return null;
   }

   private static String getIrisLikeLoader() {
      if (cachedIrisLikeLoader != null) {
         return cachedIrisLikeLoader;
      }

      Class<?> irisClass = findIrisClass();
      if (irisClass != null) {
         String modId = getModIdFromIrisClass(irisClass);
         if ("iris".equals(modId)) {
            debugLog("Detected IRIS via class check and MODNAME field");
            cachedIrisLikeLoader = "iris";
            return cachedIrisLikeLoader;
         } else if ("oculus".equals(modId)) {
            debugLog("Detected OCULUS via class check and MODNAME field");
            cachedIrisLikeLoader = "oculus";
            return cachedIrisLikeLoader;
         } else if ("angelica".equals(modId)) {
            debugLog("Detected ANGELICA via class check and MODNAME field");
            cachedIrisLikeLoader = "angelica";
            return cachedIrisLikeLoader;
         } else if ("neoculus".equals(modId)) {
            debugLog("Detected NEOCULUS via class check and MODNAME field");
            cachedIrisLikeLoader = "neoculus";
            return cachedIrisLikeLoader;
         } else {
            debugLog("Found Iris-like class but MODNAME was: " + modId);
            debugLog("Assuming IRIS as default for Iris-like class");
            cachedIrisLikeLoader = "iris";
            return cachedIrisLikeLoader;
         }
      } else {
         cachedIrisLikeLoader = null;
         return null;
      }
   }

   public static String detectShaderLoaderByClass() {
      debugLog("Attempting shader loader detection via class checks");
      String irisLikeLoader = getIrisLikeLoader();
      if (irisLikeLoader != null) {
         return irisLikeLoader;
      } else if (isModPresent(ModChecker.ModNames.OPTIFINE)) {
         debugLog("Detected OPTIFINE via class check");
         return "optifine";
      } else {
         debugLog("No shader loader detected via class checks");
         return null;
      }
   }

   public enum ModNames {
      IRIS(ModChecker.Registers.irisLike("iris")),
      OCULUS(ModChecker.Registers.irisLike("oculus")),
      ANGELICA(ModChecker.Registers.irisLike("angelica")),
      NEOCULUS(ModChecker.Registers.irisLike("neoculus")),
      PHOTONICS(ModChecker.Registers.classes("at.redi2go.photonics.client.Photonics", "at.redi2go.photonic.client.Photonic")),
      ASTROCRAFT(ModChecker.Registers.classes("mod.lwhrvw.astrocraft.Astrocraft")),
      OPTIFINE(ModChecker.Registers.classes("optifine.OptiFineTweaker")),
      FABRIC_SKYBOXES(ModChecker.Registers.classes("io.github.amerebagatelle.fabricskyboxes.SkyboxManager", "me.flashyreese.mods.nuit.SkyboxManager")),
      FORGE_SKYBOXES(ModChecker.Registers.classes("com.foopy.forgeskyboxes.SkyboxManager")),
      SKYBOXIFY(ModChecker.Registers.classes("btw.lowercase.skyboxify.SkyboxifyClient", "btw.lowercase.optiboxes.OptiBoxesClient")),
      STELLAR_VIEW(ModChecker.Registers.classes("net.povstalec.stellarview.StellarView")),
      CELESTIAL(ModChecker.Registers.classes("fishcute.celestial.Celestial")),
      HORIZON(ModChecker.Registers.classes("com.jeff.horizon.SkyboxManager")),
      SPYGLASS_ASTRONOMY(ModChecker.Registers.classes("com.nettakrim.spyglass_astronomy.SpyglassAstronomyClient")),
      THREE_D_SKIN_LAYERS(ModChecker.Registers.classes("dev.tr7zw.skinlayers.SkinLayersMod")),
      CAELUM(ModChecker.Registers.classes("nuparu.caelum.Caelum", "space.ajcool.Caelum")),
      SERENE_SEASONS(ModChecker.Registers.classes("sereneseasons.api.season.SeasonHelper")),
      FABRIC_SEASONS(ModChecker.Registers.classes("io.github.lucaargolo.seasons.FabricSeasons")),
      ECLIPTIC_SEASONS(ModChecker.Registers.classes("com.teamtea.eclipticseasons.api.EclipticSeasonsApi"));

      private final ModChecker.Registers register;

      ModNames(ModChecker.Registers register) {
         this.register = register;
      }

      boolean isPresent() {
         return this.register.isPresent();
      }

      public String[] getClassNames() {
         return this.register.getClassNames();
      }
   }

   private static final class Registers {
      private final String shaderLoaderId;
      private final String[] classNames;

      private Registers(String shaderLoaderId, String... classNames) {
         this.shaderLoaderId = shaderLoaderId;
         this.classNames = classNames;
      }

      static ModChecker.Registers classes(String... classNames) {
         return new ModChecker.Registers(null, classNames);
      }

      static ModChecker.Registers irisLike(String shaderLoaderId) {
         return new ModChecker.Registers(shaderLoaderId, "net.irisshaders.iris.Iris", "net.coderbot.iris.Iris");
      }

      boolean isPresent() {
         return this.shaderLoaderId != null ? this.shaderLoaderId.equals(ModChecker.getIrisLikeLoader()) : ModChecker.hasAnyClass(this.classNames);
      }

      String[] getClassNames() {
         return this.classNames;
      }
   }
}
