package com.euphoriapatches.euphoria_patcher.util.shader;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.config.ConfigHandler;
import com.euphoriapatches.euphoria_patcher.features.ModifyPatchedShaderpacks;
import com.euphoriapatches.euphoria_patcher.features.properties.PropertiesWatcher;
import com.euphoriapatches.euphoria_patcher.integration.ShaderLoader;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.services.ShaderNamingService;
import com.euphoriapatches.euphoria_patcher.util.SpacEagle17;
import com.euphoriapatches.euphoria_patcher.util.UpdateChecker;
import com.euphoriapatches.euphoria_patcher.util.VersionComparator;
import com.euphoriapatches.euphoria_patcher.util.mod.ModChecker;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

public class BootShaderModificator {
   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[BootShaderModificator] " + message);
   }

   public static void applyShaderModifications(Path shader, boolean styleUnbound, boolean styleReimagined, boolean isAlreadyInstalled) {
      applyUpdateNotification(shader, styleUnbound, styleReimagined);
      applyCompatibilityModifications(shader, styleUnbound, styleReimagined);
      applyDeveloperModifications(shader, styleUnbound, styleReimagined);
      EuphoriaPatcher instance = EuphoriaPatcher.getInstance();
      ShaderNamingService namingService = instance.getNamingService();
      namingService.createAlternativeShaderNames(shader, isAlreadyInstalled, ConfigHandler.alternativeShaderNames);
      if (ConfigHandler.autoMergeBlockProperties) {
         debugLog("Auto-merge block properties is enabled, starting properties watcher");
         PropertiesWatcher.startWatcher();
      } else {
         debugLog("Auto-merge block properties is disabled, not starting properties watcher");
      }
   }

   private static void applyUpdateNotification(Path shader, boolean styleUnbound, boolean styleReimagined) {
      if (!UpdateChecker.shouldUserUpdate()) {
         if (ConfigHandler.updateMode.equals("none") || UpdateChecker.getNewModVersion() != null) {
            clearUpdateNotification(shader, styleUnbound, styleReimagined);
         }
      } else {
         boolean isOculus = ShaderLoader.getShaderLoader().equals("oculus");
         boolean isOptifine = ShaderLoader.getShaderLoader().equals("optifine");
         String newVersionText = "value.info19.0=§c" + "_1.11.2".replace("_", "") + " §r->§a " + UpdateChecker.getNewModVersion();
         if (isOculus || isOptifine && !ShaderLoader.isMinecraftVersionAtLeast("1.21.1")) {
            newVersionText = "value.info19.0=§c" + "_1.11.2".replace("_", "") + " -> " + UpdateChecker.getNewModVersion();
         }

         try {
            ModifyPatchedShaderpacks.modifyFiles(
               shader, styleUnbound, styleReimagined, "shaders/shaders.properties", null, "screen=<empty> <empty>", "screen=info19 info20"
            );
            ModifyPatchedShaderpacks.modifyFiles(shader, styleUnbound, styleReimagined, "shaders/lang", ".lang", "value\\.info19\\.0=.*", newVersionText);
            ModifyPatchedShaderpacks.modifyFiles(
               shader,
               styleUnbound,
               styleReimagined,
               "shaders/pack.json",
               null,
               "\"shaderDescription\":.*",
               "\"shaderDescription\": \"\\\\u00A7aUPDATE AVAILABLE!\\\\u00A7r\\\\nCurrent version: \\\\u00A7c"
                  + "_1.11.2".replace("_", "")
                  + "\\\\u00A7r -> New version: \\\\u00A7a"
                  + UpdateChecker.getNewModVersion()
                  + "\\\\u00A7r\\\\n----------------\\\\n"
                  + shaderDescriptionText()
                  + "\","
            );
         } catch (IOException e) {
            EuphoriaPatcher.log(3, 0, "Could not modify the shader to show the user that a new version is available" + e.getMessage());
         }
      }
   }

   private static String shaderDescriptionText() {
      return "\\\\u00A7cComplementary Shaders "
         + "_r5.10".replace("_", "")
         + "\\\\u00A7r + \\\\u00A7dEuphoria Patches "
         + "_1.11.2".replace("_", "")
         + "\\\\u00A7r Complementary add-on by SpacEagle17 extending it with many more unique optional features and settings.\\\\nDev versions: \\\\u00A7dwww.euphoriapatches.com/support\\\\u00A7r";
   }

   static void clearUpdateNotification(Path shader, boolean styleUnbound, boolean styleReimagined) {
      try {
         ModifyPatchedShaderpacks.modifyFiles(
            shader, styleUnbound, styleReimagined, "shaders/shaders.properties", null, "screen=info19 info20", "screen=<empty> <empty>"
         );
         ModifyPatchedShaderpacks.modifyFiles(
            shader, styleUnbound, styleReimagined, "shaders/lang", ".lang", "value\\.info19\\.0=.*", "value.info19.0=§cX.Y.Z §r->§a X.Y.Z"
         );
         ModifyPatchedShaderpacks.modifyFiles(
            shader,
            styleUnbound,
            styleReimagined,
            "shaders/pack.json",
            null,
            "\"shaderDescription\":.*UPDATE AVAILABLE.*",
            "\"shaderDescription\": \"" + shaderDescriptionText() + "\","
         );
      } catch (IOException e) {
         EuphoriaPatcher.log(3, 0, "Could not remove the outdated update notification from the shader: " + e.getMessage());
      }
   }

   static boolean needsMacOSWorkarounds(String osName, String shaderLoader, int shaderLoaderVersion) {
      if (osName != null && osName.toLowerCase(Locale.ROOT).contains("mac")) {
         boolean irisSupportsMacOS = "iris".equals(shaderLoader) && VersionComparator.isNewerOrEqual(shaderLoaderVersion, "1.12.0");
         return !irisSupportsMacOS;
      } else {
         return false;
      }
   }

   private static void applyCompatibilityModifications(Path shader, boolean styleUnbound, boolean styleReimagined) {
      boolean isOptifine = ShaderLoader.getShaderLoader().equals("optifine");
      boolean isAngelica = ShaderLoader.getShaderLoader().equals("angelica");
      boolean isMacOS = needsMacOSWorkarounds(System.getProperty("os.name"), ShaderLoader.getShaderLoader(), ShaderLoader.getShaderLoaderVersion());
      boolean isPhotonicsInstalled = ModChecker.isModPresent(ModChecker.ModNames.PHOTONICS);
      if (isOptifine || isMacOS) {
         removeColoredLighting(shader, styleUnbound, styleReimagined);
         removeEndCrystalVortex(shader, styleUnbound, styleReimagined);
         removeDragonDeathEffect(shader, styleUnbound, styleReimagined);
         removeEndPortalBeam(shader, styleUnbound, styleReimagined);
      } else if (isAngelica) {
         removeEndCrystalVortex(shader, styleUnbound, styleReimagined);
         removeDragonDeathEffect(shader, styleUnbound, styleReimagined);
         removeEndPortalBeam(shader, styleUnbound, styleReimagined);
      } else if (isPhotonicsInstalled) {
         removeColoredLighting(shader, styleUnbound, styleReimagined);
      }
   }

   private static void removeColoredLighting(Path shader, boolean styleUnbound, boolean styleReimagined) {
      try {
         ModifyPatchedShaderpacks.modifyFiles(
            shader,
            styleUnbound,
            styleReimagined,
            "shaders/shaders.properties",
            null,
            "(profile2\\.POPULAR\\s+=\\s+.*?COLORED_LIGHTING=)192(\\s+.*)",
            "$10  $2"
         );
         debugLog("Removed COLORED_LIGHTING=192 from POPULAR profile");
      } catch (IOException e) {
         EuphoriaPatcher.log(3, 0, "Could not remove COLORED_LIGHTING=192 from POPULAR profile: " + e.getMessage());
      }
   }

   private static void removeEndCrystalVortex(Path shader, boolean styleUnbound, boolean styleReimagined) {
      try {
         ModifyPatchedShaderpacks.modifyFiles(
            shader, styleUnbound, styleReimagined, "shaders/shaders.properties", null, "(profile2\\.POPULAR\\s+=\\s+.*?END_CRYSTAL_VORTEX=)3(\\s+.*)", "$10$2"
         );
         debugLog("Removed END_CRYSTAL_VORTEX=3 from POPULAR profile");
      } catch (IOException e) {
         EuphoriaPatcher.log(3, 0, "Could not remove END_CRYSTAL_VORTEX=3 from POPULAR profile: " + e.getMessage());
      }
   }

   private static void removeEndPortalBeam(Path shader, boolean styleUnbound, boolean styleReimagined) {
      try {
         ModifyPatchedShaderpacks.modifyFiles(
            shader,
            styleUnbound,
            styleReimagined,
            "shaders/shaders.properties",
            null,
            "(profile2\\.POPULAR\\s+=\\s+.*?)\\s+END_PORTAL_BEAM(\\s+.*)",
            "$1 !END_PORTAL_BEAM$2"
         );
         debugLog("Removed END_PORTAL_BEAM from POPULAR profile");
      } catch (IOException e) {
         EuphoriaPatcher.log(3, 0, "Could not remove END_PORTAL_BEAM=1 from POPULAR profile: " + e.getMessage());
      }
   }

   private static void removeDragonDeathEffect(Path shader, boolean styleUnbound, boolean styleReimagined) {
      try {
         ModifyPatchedShaderpacks.modifyFiles(
            shader,
            styleUnbound,
            styleReimagined,
            "shaders/shaders.properties",
            null,
            "(profile2\\.POPULAR\\s+=\\s+.*?)\\s+DRAGON_DEATH_EFFECT=1(\\s+.*)",
            "$1 DRAGON_DEATH_EFFECT=0$2"
         );
         debugLog("Removed DRAGON_DEATH_EFFECT=1 from POPULAR profile");
      } catch (IOException e) {
         EuphoriaPatcher.log(3, 0, "Could not remove DRAGON_DEATH_EFFECT=1 from POPULAR profile: " + e.getMessage());
      }
   }

   private static void applyDeveloperModifications(Path shader, boolean styleUnbound, boolean styleReimagined) {
      if (SpacEagle17.check()) {
         try {
            ModifyPatchedShaderpacks.modifyFiles(
               shader, styleUnbound, styleReimagined, "shaders/lib/misc/myFile.glsl", null, "\\/\\/ Developed by SpacEagle17", "#define SPACEAGLE17"
            );
         } catch (IOException e) {
            EuphoriaPatcher.log(3, 0, "Could not modify the shader for SpacEagle17" + e.getMessage());
         }
      }
   }
}
