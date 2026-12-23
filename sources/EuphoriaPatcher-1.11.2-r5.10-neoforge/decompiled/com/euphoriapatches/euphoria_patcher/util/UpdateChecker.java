package com.euphoriapatches.euphoria_patcher.util;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.config.ConfigHandler;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.shadow.com.google.gson.JsonArray;
import com.euphoriapatches.shadow.com.google.gson.JsonObject;
import com.euphoriapatches.shadow.com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class UpdateChecker {
   private static final String PROJECT_ID = "4H6sumDB";
   private static final String UPDATE_URL = "https://api.modrinth.com/v2/project/4H6sumDB/version";
   private static final String MOD_VERSION = "_1.11.2".replace("_", "");
   private static final String USER_AGENT = "SpacEagle17/EuphoriaPatcher";
   private static final int TIMEOUT_MS = 10000;
   private static final long MAX_WAIT_MS = 30000L;
   private static final AtomicBoolean CHECK_STARTED = new AtomicBoolean(false);
   private static final CountDownLatch CHECK_DONE = new CountDownLatch(1);
   private static volatile String NEW_MOD_VERSION = null;
   private static volatile String COMPLEMENTARY_VERSION = null;
   private static volatile boolean NEW_VERSION_AVAILABLE = false;
   private static volatile boolean IMPORTANT_UPDATE = false;
   private static volatile boolean PATCH_UPDATE_RECOMMENDED = false;
   private static volatile boolean GAVE_UP_WAITING = false;

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[UpdateChecker] " + message);
   }

   public static boolean isUpdateAvailable() {
      awaitCheck();
      return NEW_VERSION_AVAILABLE;
   }

   public static String getNewModVersion() {
      awaitCheck();
      return NEW_MOD_VERSION;
   }

   public static String getComplementaryVersion() {
      awaitCheck();
      return COMPLEMENTARY_VERSION;
   }

   public static boolean isNewerCompVersionAvailable() {
      awaitCheck();
      String complementaryVersion = COMPLEMENTARY_VERSION;
      if (complementaryVersion != null && !complementaryVersion.isEmpty()) {
         String currentCompVersion = "_r5.10".replace("_r", "");
         boolean isNewer = VersionComparator.isNewerVersion(complementaryVersion, currentCompVersion);
         debugLog("Current Complementary Shaders version: " + currentCompVersion);
         debugLog("Latest Complementary Shaders version: " + complementaryVersion);
         debugLog("Is newer Complementary Shaders version available? " + isNewer);
         return isNewer;
      } else {
         return false;
      }
   }

   public static boolean shouldUserUpdate() {
      return ConfigHandler.updateMode.equals("all") ? isUpdateAvailable() : isUpdateAvailable() && (isImportantUpdate() || isPatchUpdateRecommended());
   }

   public static boolean isImportantUpdate() {
      awaitCheck();
      return IMPORTANT_UPDATE;
   }

   public static boolean isPatchUpdateRecommended() {
      awaitCheck();
      return PATCH_UPDATE_RECOMMENDED;
   }

   public static void checkForUpdates() {
      if (ConfigHandler.updateMode.equals("none")) {
         debugLog("Update check skipped, update checking mode set to: " + ConfigHandler.updateMode);
      } else if (CHECK_STARTED.compareAndSet(false, true)) {
         debugLog("Starting update check...");
         debugLog("Current version: " + MOD_VERSION);
         Thread thread = new Thread(UpdateChecker::runCheck, "EuphoriaPatcher-UpdateChecker");
         thread.setDaemon(true);
         thread.start();
      }
   }

   private static void awaitCheck() {
      checkForUpdates();
      if (CHECK_STARTED.get() && !GAVE_UP_WAITING) {
         try {
            if (!CHECK_DONE.await(30000L, TimeUnit.MILLISECONDS)) {
               GAVE_UP_WAITING = true;
               debugLog("Update check has not finished within 30000ms, continuing without its result");
            }
         } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
         }
      }
   }

   private static void runCheck() {
      try {
         evaluate(MOD_VERSION, UpdateChecker::fetchVersions);
      } catch (Exception e) {
         String errorType = e.getClass().getSimpleName();
         String errorMessage = e.getMessage() != null ? e.getMessage() : "Unknown error";
         EuphoriaPatcher.log(2, 0, "Update check failed: " + errorType + " - " + errorMessage);
         debugLog("Update check failed with " + errorType + ": " + errorMessage);
         debugLog("Full exception: " + e);
      } finally {
         CHECK_DONE.countDown();
      }
   }

   static void evaluate(String currentVersion, UpdateChecker.VersionSource source) throws Exception {
      NEW_MOD_VERSION = null;
      COMPLEMENTARY_VERSION = null;
      NEW_VERSION_AVAILABLE = false;
      IMPORTANT_UPDATE = false;
      PATCH_UPDATE_RECOMMENDED = false;
      JsonArray versions = source.fetch(false);
      if (versions != null) {
         debugLog("Fetched " + versions.size() + " versions from Modrinth");
         if (versions.size() == 0) {
            EuphoriaPatcher.log(2, 0, "No versions found on Modrinth.");
         } else {
            String fullVersionNumber = versions.get(0).getAsJsonObject().get("version_number").getAsString();
            debugLog("Full version number from Modrinth: " + fullVersionNumber);
            String latestVersion = extractEuphoriaPatchesVersion(fullVersionNumber);
            NEW_MOD_VERSION = latestVersion;
            COMPLEMENTARY_VERSION = extractComplementaryVersion(fullVersionNumber);
            debugLog("Latest version from Modrinth: " + latestVersion);
            if (!VersionComparator.isNewerVersion(latestVersion, currentVersion)) {
               debugLog("Mod is up to date");
               EuphoriaPatcher.log(0, "The EuphoriaPatcher Mod is up to date");
            } else {
               NEW_VERSION_AVAILABLE = true;
               debugLog("New version available!");
               EuphoriaPatcher.log(2, 0, "A new version of the EuphoriaPatcher Mod is available: " + latestVersion);
               EuphoriaPatcher.log(2, 0, "Download it from Modrinth: https://euphoriapatches.com/download");
               EuphoriaPatcher.log(2, 0, "Current Version: " + currentVersion);
               int[] current = VersionComparator.parseVersionToIntArray(currentVersion);
               int[] latest = VersionComparator.parseVersionToIntArray(latestVersion);
               if (current != null && latest != null) {
                  IMPORTANT_UPDATE = latest[0] > current[0] || latest[0] == current[0] && latest[1] > current[1];
                  debugLog((IMPORTANT_UPDATE ? "Important" : "Minor (patch)") + " update detected: " + currentVersion + " -> " + latestVersion);
                  if (current.length < 3 || latest.length < 3) {
                     debugLog("Invalid version format, patch update not recommended");
                  } else if (current[0] != latest[0] || current[1] != latest[1]) {
                     debugLog("Not in the same patch cycle: current " + current[0] + "." + current[1] + ", new " + latest[0] + "." + latest[1]);
                  } else if (ConfigHandler.updateMode.equals("all")) {
                     debugLog("Every update is reported in this mode, not fetching the changelogs");
                  } else {
                     JsonArray versionsWithChangelogs = source.fetch(true);
                     if (versionsWithChangelogs != null) {
                        PATCH_UPDATE_RECOMMENDED = isRecommendedPatchNewerThan(versionsWithChangelogs, current);
                     }
                  }
               } else {
                  debugLog("Could not parse versions, current: " + currentVersion + ", latest: " + latestVersion);
               }
            }
         }
      }
   }

   private static boolean isRecommendedPatchNewerThan(JsonArray versions, int[] current) {
      String recommended = findRecommendedPatchVersion(versions, current[0], current[1]);
      if (recommended == null) {
         debugLog("No recommended patch version found in current cycle");
         return false;
      } else {
         int[] recommendedParts = VersionComparator.parseVersionToIntArray(recommended);
         if (recommendedParts != null && recommendedParts.length >= 3 && current[2] < recommendedParts[2]) {
            debugLog("Recommended patch update found: " + recommended + " (current: " + MOD_VERSION + ")");
            return true;
         } else {
            debugLog("Current version is up to date with recommended patches");
            return false;
         }
      }
   }

   private static String findRecommendedPatchVersion(JsonArray versions, int major, int minor) {
      debugLog("Looking for a recommended patch version for " + major + "." + minor + ".x");
      String lastCheckedVersion = null;

      for (int i = 0; i < versions.size(); i++) {
         JsonObject version = versions.get(i).getAsJsonObject();
         String mainVersion = extractEuphoriaPatchesVersion(version.get("version_number").getAsString());
         if (!mainVersion.equals(lastCheckedVersion)) {
            lastCheckedVersion = mainVersion;
            int[] parts = VersionComparator.parseVersionToIntArray(mainVersion);
            if (parts != null && parts.length >= 3) {
               if (parts[0] == major && parts[1] == minor) {
                  debugLog("Checking version " + mainVersion + " in current patch cycle");
                  if (version.has("changelog") && !version.get("changelog").isJsonNull()) {
                     String changelog = version.get("changelog").getAsString();
                     debugLog("Fetched Changelog is:\n" + changelog);
                     if (isRecommendedUpdate(changelog)) {
                        debugLog("Found recommended patch version: " + mainVersion);
                        return mainVersion;
                     }
                  }
               } else if (parts[0] < major || parts[0] == major && parts[1] < minor) {
                  debugLog("Reached versions below current patch cycle, stopping");
                  break;
               }
            }
         }
      }

      return null;
   }

   private static boolean isRecommendedUpdate(String changelog) {
      if (changelog != null && !changelog.isEmpty()) {
         String[] lines = changelog.split("\n");

         for (String line : lines) {
            String lowerLine = line.toLowerCase(Locale.ROOT);
            if (lowerLine.contains("updated to complementary shaders") && lowerLine.contains("euphoria patches") && lowerLine.contains("update recommended")) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static String extractEuphoriaPatchesVersion(String versionString) {
      return versionString.split("-")[0];
   }

   private static String extractComplementaryVersion(String versionString) {
      String[] parts = versionString.split("-");
      return parts.length >= 2 && parts[1].startsWith("r") ? parts[1].substring(1) : null;
   }

   private static JsonArray fetchVersions(boolean includeChangelog) throws Exception {
      String url = "https://api.modrinth.com/v2/project/4H6sumDB/version?include_changelog=" + includeChangelog;
      debugLog("Fetching versions from Modrinth API: " + url);
      HttpURLConnection connection = (HttpURLConnection)new URL(url).openConnection();

      JsonArray var5;
      try {
         connection.setRequestMethod("GET");
         connection.setRequestProperty("Accept", "application/json");
         connection.setRequestProperty("User-Agent", "SpacEagle17/EuphoriaPatcher");
         connection.setConnectTimeout(10000);
         connection.setReadTimeout(10000);
         int responseCode = connection.getResponseCode();
         debugLog("Modrinth API response code: " + responseCode);
         if (responseCode != 200) {
            EuphoriaPatcher.log(2, 0, "Failed to connect to Modrinth API. Response code: " + responseCode);
            return null;
         }

         BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));

         try {
            var5 = new JsonParser().parse(reader).getAsJsonArray();
         } catch (Throwable var12) {
            try {
               reader.close();
            } catch (Throwable var11) {
               var12.addSuppressed(var11);
            }

            throw var12;
         }

         reader.close();
      } finally {
         connection.disconnect();
      }

      return var5;
   }

   interface VersionSource {
      JsonArray fetch(boolean var1) throws Exception;
   }
}
