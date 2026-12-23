package com.euphoriapatches.euphoria_patcher;

import com.euphoriapatches.euphoria_patcher.config.Config;
import com.euphoriapatches.euphoria_patcher.config.ConfigHandler;
import com.euphoriapatches.euphoria_patcher.features.ModFolderVersionChecker;
import com.euphoriapatches.euphoria_patcher.features.ModifyOutdatedPatches;
import com.euphoriapatches.euphoria_patcher.features.properties.PropertiesWatcher;
import com.euphoriapatches.euphoria_patcher.features.shader_settings.UpdateShaderConfig;
import com.euphoriapatches.euphoria_patcher.features.shader_settings.UpdateShaderLoaderConfig;
import com.euphoriapatches.euphoria_patcher.integration.ShaderLoader;
import com.euphoriapatches.euphoria_patcher.io.ArchiveOperations;
import com.euphoriapatches.euphoria_patcher.io.JsonUtilReader;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.monitoring.PotatoFileMonitor;
import com.euphoriapatches.euphoria_patcher.monitoring.ShaderpacksWatcherUtils;
import com.euphoriapatches.euphoria_patcher.services.PatchLibrary;
import com.euphoriapatches.euphoria_patcher.services.ShaderDetector;
import com.euphoriapatches.euphoria_patcher.services.ShaderNamingService;
import com.euphoriapatches.euphoria_patcher.services.ShaderPatchingService;
import com.euphoriapatches.euphoria_patcher.util.SpacEagle17;
import com.euphoriapatches.euphoria_patcher.util.UpdateChecker;
import com.euphoriapatches.euphoria_patcher.util.UserInstallErrorMessages;
import com.euphoriapatches.euphoria_patcher.util.UserPersistentData;
import com.euphoriapatches.euphoria_patcher.util.mod.ModLoaderSpecifics;
import com.euphoriapatches.euphoria_patcher.util.shader.BootShaderModificator;
import com.euphoriapatches.euphoria_patcher.util.shader.ShaderVersionComparator;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.ShaderPatcherException;
import java.nio.file.Path;

public class EuphoriaPatcher {
   public static final String BRAND_NAME = "Complementary";
   public static final String PATCH_NAME = "EuphoriaPatches";
   public static final String VERSION = "_r5.10";
   public static final String PATCH_VERSION = "_1.11.2";
   public static final String COMP_DOWNLOAD_URL = "https://www.complementary.dev/manual-download/";
   public static final String EP_DOWNLOAD_URL = "https://euphoriapatches.com/download";
   public static final String COMMON_LOCATION = "shaders/lib/common.glsl";
   public static final String LANG_LOCATION = "shaders/lang";
   public static final String SHADERS_PROPERTIES_LOCATION = "shaders/shaders.properties";
   public static final String SHADER_MYFILE_LOCATION = "shaders/lib/misc/myFile.glsl";
   public static Path shaderpacks = ModLoaderSpecifics.shaderpacks();
   public static Path configDirectory = ModLoaderSpecifics.configDirectory();
   private static boolean ALREADY_LAUNCHED = false;
   private static EuphoriaPatcher instance;
   private static EuphoriaLogger loggerInstance;
   private ShaderDetector shaderDetector;
   private ShaderPatchingService patchingService;
   private ShaderVersionComparator versionComparator;
   private ShaderNamingService namingService;

   public EuphoriaPatcher() {
      if (!ALREADY_LAUNCHED) {
         ALREADY_LAUNCHED = true;
         instance = this;
         System.out.println("\nEuphoria Patcher:");
         loggerInstance = new EuphoriaLogger();
         loggerInstance.checkErrorLogFileAndAddSeparator();
         JarLauncher.touch();
         ConfigHandler.configStuff();
         UserPersistentData.validateShaderDataHash();
         if (UserPersistentData.isIncorrectVersion()) {
            UserPersistentData.resetShaderStyles();
         }

         if (!ModFolderVersionChecker.existsNewerModInFolder()) {
            if (ConfigHandler.doPopUpLogging) {
               loggerInstance.checkAndSetupSodiumLogging();
            }

            UpdateChecker.checkForUpdates();
            ShaderLoader.getShaderLoader();
            log(0, JsonUtilReader.getRandomMessage("startupMessages"));
            this.initializeServices();
            new ShaderpacksWatcherUtils();
            UpdateShaderConfig.markAllEPSettingsFiles();
            ShaderDetector.ShaderInfo shaderInfo = this.shaderDetector.detectInstalledShaders(this.namingService);
            if (!shaderInfo.isAlreadyInstalled) {
               ShaderPatcherException patchFailure = PatchLibrary.getFailure();
               if (patchFailure != null) {
                  UserInstallErrorMessages.handlePatchUnavailable(patchFailure);
               } else if (shaderInfo.baseFile == null) {
                  UserInstallErrorMessages.handleShaderNotFound(this.versionComparator);
               } else {
                  Path temp = ArchiveOperations.createTempDirectory();
                  if (temp != null && shaderInfo.baseFile != null) {
                     this.completeShaderPatching(shaderInfo, temp);
                  }
               }
            } else {
               if (!shaderInfo.styleReimagined && !shaderInfo.styleUnbound && UserPersistentData.dataFileExists()) {
                  UserPersistentData.PersistentShaderData data = UserPersistentData.load();
                  if (data.styleReimagined != null && data.styleUnbound != null) {
                     shaderInfo.styleReimagined = data.styleReimagined;
                     shaderInfo.styleUnbound = data.styleUnbound;
                  } else {
                     debugLog("Could not load data.json, cannot check for missing styles");
                  }
               }

               this.thankYouMessage(shaderInfo.baseFile, shaderInfo.styleUnbound, shaderInfo.styleReimagined, shaderInfo.installedDir, true);
            }
         }
      }
   }

   private void initializeServices() {
      this.versionComparator = new ShaderVersionComparator("Complementary", "EuphoriaPatches", "_r5.10", shaderpacks);
      this.shaderDetector = new ShaderDetector(
         "Complementary", "EuphoriaPatches", "_r5.10", "_1.11.2", "shaders/lib/common.glsl", "shaders/lib/misc/myFile.glsl", shaderpacks
      );
      this.namingService = new ShaderNamingService(
         "Complementary", "EuphoriaPatches", "_r5.10", "_1.11.2", "shaders/lib/common.glsl", "shaders/lib/misc/myFile.glsl", shaderpacks, this.shaderDetector
      );
      this.patchingService = new ShaderPatchingService("EuphoriaPatches", "shaders/lib/common.glsl", shaderpacks);
   }

   public static EuphoriaPatcher getInstance() {
      return instance;
   }

   public ShaderVersionComparator getVersionComparator() {
      return this.versionComparator;
   }

   public ShaderDetector getShaderDetector() {
      return this.shaderDetector;
   }

   public ShaderNamingService getNamingService() {
      return this.namingService;
   }

   public boolean completeShaderPatching(ShaderDetector.ShaderInfo shaderInfo, Path temp) {
      if (!this.patchingService.processAndPatchShaders(shaderInfo, temp)) {
         return false;
      }

      UpdateShaderConfig.updateShaderTxtConfigFile(shaderInfo.styleUnbound, shaderInfo.styleReimagined);
      UpdateShaderLoaderConfig.updateShaderLoaderConfig(shaderInfo.styleUnbound, shaderInfo.styleReimagined);
      if (ConfigHandler.doDeleteOldShaderFiles) {
         ModifyOutdatedPatches.delete();
      }

      if (ConfigHandler.doRenameOldShaderFiles) {
         ModifyOutdatedPatches.rename();
      }

      UserPersistentData.saveShaderStyles(shaderInfo.styleReimagined, shaderInfo.styleUnbound);
      this.thankYouMessage(shaderInfo.baseFile, shaderInfo.styleUnbound, shaderInfo.styleReimagined, shaderInfo.installedDir, shaderInfo.isAlreadyInstalled);
      return true;
   }

   public static void log(int messageLevel, int messageFadeTimer, String message) {
      if (loggerInstance == null) {
         System.out.println("EuphoriaPatcher (early log): " + message);
      } else {
         loggerInstance.log(messageLevel, messageFadeTimer, message);
      }
   }

   public static void log(int messageLevel, String message) {
      if (loggerInstance == null) {
         System.out.println("EuphoriaPatcher (early log): " + message);
      } else {
         loggerInstance.log(messageLevel, message);
      }
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[EuphoriaPatcher] " + message);
   }

   public void thankYouMessage(Path baseFile, boolean styleUnbound, boolean styleReimagined, Path installedDir, boolean isAlreadyInstalled) {
      Path shader = this.shaderDetector.findInstalledShaderPath(baseFile, installedDir);
      if (shader != null) {
         BootShaderModificator.applyShaderModifications(shader, styleUnbound, styleReimagined, isAlreadyInstalled);
         this.displayFinalMessage();
      } else {
         debugLog("No valid shader path found for thank you message");
         log(-1, "Thank you for using Euphoria Patches - SpacEagle17");
      }
   }

   private void displayFinalMessage() {
      if (SpacEagle17.check()) {
         log(1, "Have fun developing Euphoria Patches!\n\n ");
      } else {
         log(-1, "Thank you for using Euphoria Patches - SpacEagle17");
      }
   }

   static {
      Runtime.getRuntime().addShutdownHook(new Thread(() -> {
         try {
            Config.stopConfigWatcher();
            ShaderpacksWatcherUtils.getInstance().getShaderpacksWatcher().stopWatching();
            PotatoFileMonitor.stopMonitoring();
            PropertiesWatcher.stopMonitoring();
         } catch (Throwable var1) {
         }
      }));
   }
}
