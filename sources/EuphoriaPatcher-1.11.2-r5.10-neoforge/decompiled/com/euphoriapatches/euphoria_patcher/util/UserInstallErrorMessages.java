package com.euphoriapatches.euphoria_patcher.util;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.PatchInfo;
import com.euphoriapatches.euphoria_patcher.integration.ShaderLoader;
import com.euphoriapatches.euphoria_patcher.io.JsonUtilReader;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.monitoring.ShaderpacksWatcher;
import com.euphoriapatches.euphoria_patcher.monitoring.ShaderpacksWatcherUtils;
import com.euphoriapatches.euphoria_patcher.util.mod.ModLoaderSpecifics;
import com.euphoriapatches.euphoria_patcher.util.shader.ShaderVersionComparator;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.PatchNotFoundException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.ShaderPatcherException;
import java.nio.file.Path;

public class UserInstallErrorMessages {
   private static final String MODRINTH_URL = "https://modrinth.com/mod/4H6sumDB";
   private static boolean patchUnavailableReported = false;

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ShaderMessageErrorHandler] " + message);
   }

   public static void handleShaderNotFound(ShaderVersionComparator versionComparator) {
      debugLog("Handling shader not found scenario");
      Path devOnlyVersion = versionComparator.findDevOnlyComplementaryVersion();
      if (devOnlyVersion != null) {
         debugLog("Only a dev Complementary version found: " + devOnlyVersion.getFileName());
         handleCompDevVersionDetected(devOnlyVersion.getFileName().toString(), versionComparator);
      } else if (UpdateChecker.isNewerCompVersionAvailable()) {
         EuphoriaPatcher.log(3, 8, "=== SHADER NOT FOUND ===");
         EuphoriaPatcher.log(3, 8, "Required: ComplementaryShaders " + "_r5.10".replace("_", ""));
         EuphoriaPatcher.log(3, 8, "");
         EuphoriaPatcher.log(3, 8, "A newer version of EuphoriaPatches is available!");
         EuphoriaPatcher.log(
            3,
            8,
            "SOLUTION: Update to version "
               + UpdateChecker.getNewModVersion()
               + " along with the compatible shader version: Complementary_r"
               + UpdateChecker.getComplementaryVersion()
         );
         EuphoriaPatcher.log(3, 8, "Download from: https://euphoriapatches.com/download");
         copyLinkMessage();
      } else {
         Path newerVersion = versionComparator.findNewerComplementaryVersion();
         if (newerVersion != null) {
            debugLog("Found newer shader version: " + newerVersion.getFileName());
            String fileName = newerVersion.getFileName().toString();
            String detectedVersion = versionComparator.getComplementaryVersionFromFileName(fileName);
            EuphoriaPatcher.log(3, 8, "=== VERSION MISMATCH ===");
            EuphoriaPatcher.log(3, 8, "Found shader: " + fileName + " (version " + detectedVersion + ")");
            EuphoriaPatcher.log(3, 8, "Required shader: ComplementaryShaders _r5.10");
            EuphoriaPatcher.log(3, 8, "You have a NEWER shader version than what this mod version supports.");
            EuphoriaPatcher.log(3, 8, "");
            EuphoriaPatcher.log(3, 8, "SOLUTION 1: Wait for a EuphoriaPatches update that supports version " + detectedVersion);
            EuphoriaPatcher.log(3, 8, "SOLUTION 2: Manually check if a newer EuphoriaPatches version is available.");
            EuphoriaPatcher.log(3, 8, "SOLUTION 3: Download the compatible shader version _r5.10");
            EuphoriaPatcher.log(3, 8, "Download from: https://www.complementary.dev/manual-download/");
            copyLinkMessage();
         } else {
            Path highestOlderVersion = versionComparator.findHighestOlderComplementaryVersion();
            EuphoriaPatcher.log(3, 8, "=== SHADER NOT FOUND ===");
            EuphoriaPatcher.log(3, 8, "Required: ComplementaryShaders " + "_r5.10".replace("_", ""));
            if (highestOlderVersion != null) {
               EuphoriaPatcher.log(3, 8, "Found: " + highestOlderVersion.getFileName().toString());
               EuphoriaPatcher.log(3, 8, "You have an older version installed.");
               EuphoriaPatcher.log(3, 8, "");
               EuphoriaPatcher.log(3, 8, "SOLUTION:");
               EuphoriaPatcher.log(3, 8, "Step 1: Download and install ComplementaryShaders " + "_r5.10".replace("_", ""));
               EuphoriaPatcher.log(3, 8, "Download from: https://www.complementary.dev/manual-download/");
               copyLinkMessage();
               EuphoriaPatcher.log(3, 8, "");
               EuphoriaPatcher.log(3, 8, "Step 2: Paste the downloaded zip file into your shaderpacks folder.");
            } else {
               EuphoriaPatcher.log(3, 8, "");
               EuphoriaPatcher.log(3, 8, "No Complementary shader found in your shaderpacks folder.");
               EuphoriaPatcher.log(3, 8, "");
               EuphoriaPatcher.log(3, 8, "SOLUTION:");
               EuphoriaPatcher.log(3, 8, "Step 1: Download ComplementaryShaders " + "_r5.10".replace("_", ""));
               EuphoriaPatcher.log(3, 8, "Download from: https://www.complementary.dev/manual-download/");
               copyLinkMessage();
               EuphoriaPatcher.log(3, 8, "");
               EuphoriaPatcher.log(3, 8, "Step 2: Paste the downloaded zip file into your shaderpacks folder.");
            }
         }
      }

      ShaderpacksWatcherUtils instance = ShaderpacksWatcherUtils.getInstance();
      if (instance != null) {
         instance.startShaderpacksWatcher();
      }
   }

   public static void handleSizeMismatch(String fileName, String originalFileName, ShaderVersionComparator versionComparator) {
      debugLog("Handling size mismatch for file: " + fileName);
      if (versionComparator == null || !ShaderVersionComparator.isTestOrDevVersion(fileName) && !ShaderVersionComparator.isTestOrDevVersion(originalFileName)) {
         if (versionComparator != null && versionComparator.isNewerShaderVersion(fileName)) {
            debugLog("Detected newer shader version");
            handleNewerVersionDetected(fileName, originalFileName, versionComparator);
         } else if (fileName.matches("Complementary.*_r5.10.*")) {
            debugLog("Detected incomplete file with matching version");
            handleIncompleteFile(originalFileName);
         } else {
            debugLog("Detected wrong version");
            handleWrongVersion(originalFileName);
         }
      } else {
         debugLog("Detected dev Complementary version");
         handleCompDevVersionDetected(originalFileName, versionComparator);
      }

      startWatcherAndTrackFile(fileName);
   }

   private static void handleCompDevVersionDetected(String originalFileName, ShaderVersionComparator versionComparator) {
      boolean hasVersion = versionComparator.extractComplementaryVersionNumbers(originalFileName)[0] > 0;
      String detectedVersion = versionComparator.getComplementaryVersionFromFileName(originalFileName);
      EuphoriaPatcher.log(3, 8, "=== DEV SHADER VERSION ===");
      EuphoriaPatcher.log(3, 8, "Found shader: " + originalFileName + (hasVersion ? " (version " + detectedVersion + ")" : ""));
      EuphoriaPatcher.log(3, 8, "Required shader: ComplementaryShaders _r5.10");
      EuphoriaPatcher.log(3, 8, "EuphoriaPatches is not made to patch dev versions of Complementary.");
      EuphoriaPatcher.log(3, 8, "");
      if (UpdateChecker.isNewerCompVersionAvailable()) {
         EuphoriaPatcher.log(3, 8, "SOLUTION:");
         EuphoriaPatcher.log(3, 8, "Step 1: Update EuphoriaPatches to the latest version: " + UpdateChecker.getNewModVersion());
         EuphoriaPatcher.log(3, 8, "Download from: https://euphoriapatches.com/download");
         copyLinkMessage();
         EuphoriaPatcher.log(3, 8, "");
         EuphoriaPatcher.log(3, 8, "Step 2: Download the compatible release shader version: Complementary_r" + UpdateChecker.getComplementaryVersion());
         EuphoriaPatcher.log(3, 8, "Download from: https://www.complementary.dev/manual-download/");
         EuphoriaPatcher.log(3, 8, "");
         EuphoriaPatcher.log(3, 8, "Step 3: Paste the downloaded zip file into your shaderpacks folder.");
      } else if (hasVersion && versionComparator.isNewerShaderVersion(originalFileName)) {
         EuphoriaPatcher.log(3, 8, "SOLUTION 1: Wait for a EuphoriaPatches update that supports the release of " + detectedVersion);
         EuphoriaPatcher.log(3, 8, "SOLUTION 2: Download the compatible release shader version _r5.10");
         EuphoriaPatcher.log(3, 8, "Download from: https://www.complementary.dev/manual-download/");
         copyLinkMessage();
      } else {
         EuphoriaPatcher.log(3, 8, "SOLUTION:");
         EuphoriaPatcher.log(3, 8, "Step 1: Download the latest compatible release shader version _r5.10");
         EuphoriaPatcher.log(3, 8, "Download from: https://www.complementary.dev/manual-download/");
         copyLinkMessage();
         EuphoriaPatcher.log(3, 8, "");
         EuphoriaPatcher.log(3, 8, "Step 2: Paste the downloaded zip file into your shaderpacks folder.");
      }
   }

   private static void handleNewerVersionDetected(String fileName, String originalFileName, ShaderVersionComparator versionComparator) {
      String detectedVersion = versionComparator.getComplementaryVersionFromFileName(fileName);
      EuphoriaPatcher.log(3, 8, "=== VERSION MISMATCH ===");
      EuphoriaPatcher.log(3, 8, "Found shader: " + originalFileName + " (version " + detectedVersion + ")");
      EuphoriaPatcher.log(3, 8, "Required shader: ComplementaryShaders _r5.10");
      EuphoriaPatcher.log(3, 8, "You have a NEWER shader version than what this mod version supports.");
      if (UpdateChecker.isNewerCompVersionAvailable()) {
         EuphoriaPatcher.log(3, 8, "");
         EuphoriaPatcher.log(3, 8, "SOLUTION:");
         EuphoriaPatcher.log(3, 8, "Step 1: Update EuphoriaPatches to the latest version: " + UpdateChecker.getNewModVersion());
         EuphoriaPatcher.log(3, 8, "Download from: https://euphoriapatches.com/download");
         copyLinkMessage();
         EuphoriaPatcher.log(3, 8, "");
         EuphoriaPatcher.log(3, 8, "Step 2: Download the compatible shader version: Complementary_r" + UpdateChecker.getComplementaryVersion());
         EuphoriaPatcher.log(3, 8, "Download from: https://www.complementary.dev/manual-download/");
         EuphoriaPatcher.log(3, 8, "");
         EuphoriaPatcher.log(3, 8, "Step 3: Paste the downloaded zip file into your shaderpacks folder.");
      } else {
         EuphoriaPatcher.log(3, 8, "");
         EuphoriaPatcher.log(3, 8, "SOLUTION 1: Wait for a EuphoriaPatches update that supports version " + detectedVersion);
         EuphoriaPatcher.log(3, 8, "SOLUTION 2: Download the compatible shader version _r5.10");
         EuphoriaPatcher.log(3, 8, "Download from: https://www.complementary.dev/manual-download/");
         copyLinkMessage();
      }
   }

   private static void handleIncompleteFile(String originalFileName) {
      EuphoriaPatcher.log(3, 8, "=== FILE VERIFICATION FAILED ===");
      EuphoriaPatcher.log(3, 8, "Shader file: " + originalFileName);
      EuphoriaPatcher.log(3, 8, "This file appears to be incomplete or has been modified.");
      EuphoriaPatcher.log(3, 8, "This can happen if the shader was manually edited or if it's from an unofficial source.");
      EuphoriaPatcher.log(3, 8, "");
      EuphoriaPatcher.log(3, 8, "SOLUTION:");
      EuphoriaPatcher.log(3, 8, "Step 1: Re-download ComplementaryShaders _r5.10");
      EuphoriaPatcher.log(3, 8, "Download from: https://www.complementary.dev/manual-download/");
      copyLinkMessage();
      EuphoriaPatcher.log(3, 8, "");
      EuphoriaPatcher.log(3, 8, "Step 2: Paste the downloaded zip file into your shaderpacks folder.");
   }

   private static void handleWrongVersion(String originalFileName) {
      EuphoriaPatcher.log(3, 8, "=== WRONG SHADER VERSION ===");
      EuphoriaPatcher.log(3, 8, "Found: " + originalFileName);
      EuphoriaPatcher.log(3, 8, "Required: ComplementaryShaders _r5.10");
      EuphoriaPatcher.log(3, 8, "");
      EuphoriaPatcher.log(3, 8, "SOLUTION:");
      EuphoriaPatcher.log(3, 8, "Step 1: Download the correct shader version _r5.10");
      EuphoriaPatcher.log(3, 8, "Download from: https://www.complementary.dev/manual-download/");
      copyLinkMessage();
      EuphoriaPatcher.log(3, 8, "");
      EuphoriaPatcher.log(3, 8, "Step 2: Paste the downloaded zip file into your shaderpacks folder.");
   }

   public static void handleDevVersion(String fileName, String originalFileName) {
      EuphoriaPatcher.log(3, 8, "=== DEV VERSION DETECTED ===");
      EuphoriaPatcher.log(3, 8, "Found: " + originalFileName);
      EuphoriaPatcher.log(3, 8, "This appears to be a test, dev, or pre-release version.");
      EuphoriaPatcher.log(3, 8, "");
      EuphoriaPatcher.log(3, 8, "SOLUTION:");
      EuphoriaPatcher.log(3, 8, "Step 1: Download the official Complementary release version: _r5.10");
      EuphoriaPatcher.log(3, 8, "Download from: https://www.complementary.dev/manual-download/");
      copyLinkMessage();
      EuphoriaPatcher.log(3, 8, "");
      EuphoriaPatcher.log(3, 8, "Step 2: Paste the downloaded zip file into your shaderpacks folder.");
      startWatcherAndTrackFile(fileName);
   }

   public static void handleHashMismatch(String fileName, String originalFileName) {
      EuphoriaPatcher.log(3, 8, "=== FILE VERIFICATION FAILED ===");
      EuphoriaPatcher.log(3, 8, "Shader file: " + originalFileName);
      EuphoriaPatcher.log(3, 8, "This file appears to have been modified.");
      EuphoriaPatcher.log(3, 8, "This can happen if the shader was manually edited or if it's from an unofficial source.");
      EuphoriaPatcher.log(3, 8, "File size matches but content hash does not.");
      EuphoriaPatcher.log(3, 8, "");
      EuphoriaPatcher.log(3, 8, "SOLUTION:");
      EuphoriaPatcher.log(3, 8, "Step 1: Download the original unmodified Complementary shader");
      EuphoriaPatcher.log(3, 8, "Download from: https://www.complementary.dev/manual-download/");
      copyLinkMessage();
      EuphoriaPatcher.log(3, 8, "");
      EuphoriaPatcher.log(3, 8, "Step 2: Paste the downloaded zip file into your shaderpacks folder.");
      startWatcherAndTrackFile(fileName);
   }

   public static void handlePatchUnavailable(ShaderPatcherException cause) {
      if (!patchUnavailableReported) {
         patchUnavailableReported = true;
         debugLog("Handling unavailable patch: " + cause);
         if (!(cause instanceof PatchNotFoundException)) {
            EuphoriaPatcher.log(3, "Error applying patch file: " + cause.getMessage());
            EuphoriaPatcher.log(3, EuphoriaLogger.getStackTrace(cause));
         } else {
            if ("true".equals(JsonUtilReader.getString("ciBuild"))) {
               EuphoriaPatcher.log(3, 12, "=== CI BUILD: NO PATCH FILE ===");
               EuphoriaPatcher.log(
                  3, 12, "This is a CI build, it does not contain " + PatchInfo.PATCH_RESOURCE + " and can not create the patched shader by itself."
               );
               EuphoriaPatcher.log(3, 12, "");
               EuphoriaPatcher.log(3, 12, "SOLUTION:");
               EuphoriaPatcher.log(3, 12, "Step 1: Download the official release of EuphoriaPatches from Modrinth: https://modrinth.com/mod/4H6sumDB");
               EuphoriaPatcher.log(3, 12, "Step 2: Start the game once with the official release so it creates the patched shader.");
               EuphoriaPatcher.log(3, 12, "Step 3: Close the game and replace the official release with this CI build again.");
               EuphoriaPatcher.log(3, 12, "The CI build uses the patched shader that already exists.");
            } else {
               EuphoriaPatcher.log(3, 12, "========================");
               EuphoriaPatcher.log(3, 12, "CRITICAL BUILD ERROR");
               EuphoriaPatcher.log(3, 12, "========================");
               EuphoriaPatcher.log(3, 12, "Patch file not found in mod resources!");
               EuphoriaPatcher.log(3, 12, "Expected: " + PatchInfo.PATCH_RESOURCE);
               EuphoriaPatcher.log(3, 12, "");
               EuphoriaPatcher.log(3, 12, "This indicates the mod was built incorrectly.");
               EuphoriaPatcher.log(3, 12, "The patch file should be in the JAR resources.");
               EuphoriaPatcher.log(3, 12, "");
               EuphoriaPatcher.log(3, 12, "Please report this issue to the mod developer");
               EuphoriaPatcher.log(3, 12, "at: https://github.com/EuphoriaPatches/EuphoriaPatcher/issues");
               EuphoriaPatcher.log(3, 12, "========================");
            }
         }
      }
   }

   public static void copyLinkMessage() {
      if (!ModLoaderSpecifics.isInstance("Forge1.7.10") && !ModLoaderSpecifics.isInstance("ForgeLegacy")) {
         if (ShaderLoader.getShaderLoader().equals("optifine")) {
            EuphoriaPatcher.log(3, 8, "The download link has been copied to your clipboard. Paste it in your browser.");
         }
      } else {
         EuphoriaPatcher.log(3, 8, "Copy the download link from _0EUPHORIA_PATCHES_ERROR_LOGS.txt in your shaderpacks folder.");
      }
   }

   private static void startWatcherAndTrackFile(String fileName) {
      EuphoriaPatcher.log(0, "Watching for the correct shader to be added...");
      ShaderpacksWatcherUtils instance = ShaderpacksWatcherUtils.getInstance();
      if (instance != null) {
         instance.startWatcherAfterByteSizeFailure();
         ShaderpacksWatcher watcher = instance.getShaderpacksWatcher();
         if (watcher != null) {
            watcher.trackInvalidByteSizeFile(fileName);
         }
      }
   }
}
