package com.euphoriapatches.euphoria_patcher.monitoring;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.io.ArchiveOperations;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.services.ShaderDetector;
import com.euphoriapatches.euphoria_patcher.util.shader.ShaderPropertyReader;
import java.nio.file.Path;

public class ShaderpacksWatcherUtils {
   private ShaderpacksWatcher shaderpacksWatcher;
   private static ShaderpacksWatcherUtils instance;

   public ShaderpacksWatcherUtils() {
      instance = this;
   }

   public static ShaderpacksWatcherUtils getInstance() {
      return instance;
   }

   public void startShaderpacksWatcher() {
      if (this.shaderpacksWatcher == null || !this.shaderpacksWatcher.isRunning()) {
         this.shaderpacksWatcher = ShaderpacksWatcher.createAndStart(this, true);
         if (this.shaderpacksWatcher != null) {
            EuphoriaPatcher.log(0, "Watching shaderpacks folder for changes...");
         }
      }
   }

   public ShaderpacksWatcher getShaderpacksWatcher() {
      return this.shaderpacksWatcher;
   }

   private void stopShaderpacksWatcher() {
      if (this.shaderpacksWatcher != null) {
         this.shaderpacksWatcher.stopWatching();
      }
   }

   public void startWatcherAfterByteSizeFailure() {
      if (this.shaderpacksWatcher != null) {
         this.shaderpacksWatcher.resetAfterByeSizeFailure();
      } else {
         this.startShaderpacksWatcher();
      }
   }

   public synchronized boolean processNewShaderpack(Path baseFile) {
      try {
         EuphoriaPatcher.log(0, "Processing newly detected shader pack: " + baseFile.getFileName());
         EuphoriaPatcher instance = EuphoriaPatcher.getInstance();
         ShaderDetector shaderDetector = instance.getShaderDetector();
         ShaderDetector.ShaderInfo shaderInfo = new ShaderDetector.ShaderInfo();
         shaderInfo.baseFile = baseFile;
         String name = baseFile.getFileName().toString();
         if (shaderDetector.isNewerDevVersion(baseFile, shaderInfo)) {
            debugLog("Accepted newer dev version: " + baseFile.getFileName());
            this.stopShaderpacksWatcher();
            instance.thankYouMessage(baseFile, shaderInfo.styleUnbound, shaderInfo.styleReimagined, shaderInfo.installedDir, true);
            return true;
         }

         Path temp = ArchiveOperations.createTempDirectory();
         if (temp == null) {
            return false;
         }

         if (name.contains("Reimagined")) {
            shaderInfo.styleReimagined = true;
         } else if (name.contains("Unbound")) {
            shaderInfo.styleUnbound = true;
         } else {
            String detectedStyle = ShaderPropertyReader.detectStyleFromCommonFile(baseFile, "shaders/lib/common.glsl");
            shaderInfo.styleReimagined = "Reimagined".equals(detectedStyle);
            shaderInfo.styleUnbound = "Unbound".equals(detectedStyle);
         }

         boolean success = instance.completeShaderPatching(shaderInfo, temp);
         if (success) {
            this.stopShaderpacksWatcher();
         } else if (this.shaderpacksWatcher != null) {
            this.shaderpacksWatcher.trackInvalidByteSizeFile(baseFile.getFileName().toString());
         }

         return success;
      } catch (Exception e) {
         EuphoriaPatcher.log(3, "Error processing newly detected shader pack: " + e.getMessage());
         return false;
      }
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ShaderpacksWatcherUtils] " + message);
   }
}
