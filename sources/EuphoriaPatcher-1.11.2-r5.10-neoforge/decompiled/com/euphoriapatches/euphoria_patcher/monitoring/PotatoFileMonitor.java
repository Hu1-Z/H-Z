package com.euphoriapatches.euphoria_patcher.monitoring;

import com.euphoriapatches.euphoria_patcher.integration.iris.IrisReloadManager;
import com.euphoriapatches.euphoria_patcher.io.ArchiveOperations;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.WatchEvent.Kind;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class PotatoFileMonitor {
   private static final int[] INITIAL_POTATO_CHECK_DELAYS_MS = new int[]{0, 50, 150, 300};
   private static final int REQUIRED_CONSECUTIVE_POTATO_CHECKS = 2;
   private static final Map<String, Boolean> shaderpackStates = new HashMap<>();
   private static final Map<String, Boolean> shaderpackInitialStates = new HashMap<>();
   private static volatile String currentShaderpackPath = null;
   private static Thread potatoMonitorThread = null;
   private static volatile boolean running = false;
   private static WatchService watchService = null;
   private static WatchKey watchKey = null;

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[PotatoFileMonitor] " + message);
   }

   public static boolean checkPotatoExists(Path shaderpackPath) {
      if (shaderpackPath == null) {
         debugLog("Shaderpack path is null");
         return true;
      }

      String pathKey = shaderpackPath.toString();
      Boolean initialState = shaderpackInitialStates.get(pathKey);
      if (initialState != null && !initialState && !Files.isDirectory(shaderpackPath)) {
         debugLog("Using cached result for zip shaderpack that never had potato.png");
         return false;
      }

      boolean exists = performPotatoCheck(shaderpackPath);
      debugLog("Fresh check for potato.png: " + exists);
      if (!exists && Files.isDirectory(shaderpackPath) && Boolean.TRUE.equals(shaderpackStates.get(pathKey))) {
         boolean recheck = performPotatoCheck(shaderpackPath);
         if (recheck) {
            debugLog("Ignored transient false reading for potato.png, confirmed still present on recheck");
            return true;
         }
      }

      if (Files.isDirectory(shaderpackPath)) {
         shaderpackStates.put(pathKey, exists);
      }

      return exists;
   }

   public static void setCurrentShaderpack(Path shaderpackPath) {
      if (shaderpackPath == null) {
         stopMonitoring();
         currentShaderpackPath = null;
      } else {
         String pathKey = shaderpackPath.toString();
         if (!pathKey.equals(currentShaderpackPath)) {
            debugLog("Shaderpack changed from " + currentShaderpackPath + " to " + pathKey);
            if (running) {
               debugLog("Stopping monitoring for previous shaderpack");
               stopMonitoring();
            }

            currentShaderpackPath = pathKey;
            boolean currentState;
            if (!shaderpackInitialStates.containsKey(pathKey)) {
               currentState = determineInitialPotatoState(shaderpackPath);
            } else {
               currentState = checkPotatoExists(shaderpackPath);
            }

            Boolean lastKnownState = shaderpackStates.get(pathKey);
            if (!shaderpackInitialStates.containsKey(pathKey)) {
               shaderpackInitialStates.put(pathKey, currentState);
               debugLog("Recording initial potato.png state for " + pathKey + ": " + currentState);
            }

            if (!shaderpackInitialStates.get(pathKey)) {
               return;
            }

            if (lastKnownState != null && lastKnownState != currentState) {
               debugLog("State changed for " + pathKey + " while it was not active: " + lastKnownState + " -> " + currentState);
               if (currentState) {
                  debugLog("potato.png has been added - triggering shader reload");
               } else {
                  debugLog("potato.png has been removed - triggering shader reload");
               }

               IrisReloadManager.findAndScheduleReload();
            } else if (lastKnownState == null) {
               debugLog("First time loading this shaderpack, potato.png state: " + currentState);
            } else {
               debugLog("No state change detected, potato.png state: " + currentState);
            }

            shaderpackStates.put(pathKey, currentState);
            if (Files.isDirectory(shaderpackPath) && currentState) {
               debugLog("Directory shaderpack with potato.png detected - starting continuous monitoring");
               startMonitoring();
            } else if (Files.isDirectory(shaderpackPath)) {
               debugLog("Directory shaderpack without potato.png - no monitoring needed");
            } else {
               debugLog("ZIP shaderpack detected - no continuous monitoring needed");
            }
         }
      }
   }

   private static boolean determineInitialPotatoState(Path shaderpackPath) {
      int consecutiveMatches = 0;
      Boolean previousResult = null;

      for (int i = 0; i < INITIAL_POTATO_CHECK_DELAYS_MS.length; i++) {
         int delayMs = INITIAL_POTATO_CHECK_DELAYS_MS[i];
         if (delayMs > 0) {
            try {
               Thread.sleep(delayMs);
            } catch (InterruptedException e) {
               Thread.currentThread().interrupt();
               debugLog("Interrupted before initial potato.png check #" + (i + 1));
               break;
            }
         }

         boolean exists = performPotatoCheck(shaderpackPath);
         debugLog("Initial potato.png check #" + (i + 1) + " result: " + exists);
         if (previousResult != null && previousResult == exists) {
            consecutiveMatches++;
         } else {
            if (previousResult != null) {
               debugLog("Initial potato.png checks unstable, resetting streak");
            }

            consecutiveMatches = 1;
         }

         previousResult = exists;
         if (consecutiveMatches >= 2) {
            debugLog("Committing initial potato.png state=" + exists + " after " + consecutiveMatches + " consecutive matching checks");
            return exists;
         }
      }

      debugLog("Refusing to commit initial false due to unstable results, defaulting to true");
      return true;
   }

   public static void startMonitoring() {
      if (running) {
         debugLog("Monitoring already running - stopping old thread first");
         stopMonitoring();

         try {
            Thread.sleep(100L);
         } catch (InterruptedException var3) {
         }
      }

      if (currentShaderpackPath == null) {
         debugLog("No shaderpack path set, skipping monitoring");
      } else {
         Path shaderpackPath = new File(currentShaderpackPath).toPath();
         if (!Files.isDirectory(shaderpackPath)) {
            debugLog("Shaderpack is not a directory, skipping continuous monitoring");
         } else {
            Boolean currentState = shaderpackStates.get(currentShaderpackPath);
            if (currentState != null && currentState) {
               running = true;
               String monitoringPath = currentShaderpackPath;
               potatoMonitorThread = new Thread(() -> {
                  debugLog("Started potato.png monitoring thread for: " + monitoringPath);

                  try {
                     monitorDirectoryShaderpack(shaderpackPath);
                  } catch (Exception e) {
                     debugLog("Error in monitoring thread: " + e.getMessage());
                  }

                  debugLog("Stopped potato.png monitoring thread for: " + monitoringPath);
               }, "PotatoFileMonitor");
               potatoMonitorThread.setDaemon(true);
               potatoMonitorThread.start();
            } else {
               debugLog("Shaderpack doesn't have potato.png currently, skipping monitoring");
            }
         }
      }
   }

   public static void stopMonitoring() {
      if (running) {
         debugLog("Stopping monitoring thread");
         running = false;
         if (potatoMonitorThread != null) {
            potatoMonitorThread.interrupt();

            try {
               potatoMonitorThread.join(2000L);
            } catch (InterruptedException e) {
               debugLog("Interrupted while waiting for monitor thread to stop");
            }

            potatoMonitorThread = null;
         }

         watchKey = null;
         watchService = null;
      }
   }

   private static boolean performPotatoCheck(Path shaderpackPath) {
      String potatoRelativePath = "shaders/lib/textures/potato.png";

      try {
         if (Files.isDirectory(shaderpackPath)) {
            Path potatoPath = shaderpackPath.resolve(potatoRelativePath);
            return Files.exists(potatoPath);
         } else if (Files.isRegularFile(shaderpackPath) && shaderpackPath.toString().toLowerCase(Locale.ROOT).endsWith(".zip")) {
            boolean exists = ArchiveOperations.fileExistsInZip(shaderpackPath, potatoRelativePath);
            debugLog("ZIP shaderpack: potato.png " + (exists ? "exists" : "does not exist"));
            return exists;
         } else {
            debugLog("Shaderpack is neither a directory nor a ZIP file");
            return true;
         }
      } catch (Exception e) {
         debugLog("Exception checking for potato.png: " + e.getMessage());
         return true;
      }
   }

   private static void monitorDirectoryShaderpack(Path shaderpackPath) {
      debugLog("Using WatchService for directory monitoring");
      String monitoredPath = shaderpackPath.toString();

      try {
         watchService = FileSystems.getDefault().newWatchService();
         Path texturesDir = shaderpackPath.resolve("shaders/lib/textures");
         if (Files.exists(texturesDir)) {
            watchKey = texturesDir.register(
               watchService, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_DELETE, StandardWatchEventKinds.ENTRY_MODIFY
            );
            debugLog("Registered WatchService on: " + texturesDir);

            while (running) {
               try {
                  if (!monitoredPath.equals(currentShaderpackPath)) {
                     debugLog("Shaderpack changed during monitoring, stopping old monitor");
                     return;
                  }

                  WatchKey key = watchService.poll(1L, TimeUnit.SECONDS);
                  if (key != null) {
                     for (WatchEvent<?> event : key.pollEvents()) {
                        Kind<?> kind = event.kind();
                        if (kind == StandardWatchEventKinds.OVERFLOW) {
                           debugLog("WatchService overflow event");
                        } else {
                           WatchEvent<Path> ev = (WatchEvent<Path>)event;
                           Path filename = ev.context();
                           if (filename.toString().equals("potato.png") && monitoredPath.equals(currentShaderpackPath)) {
                              debugLog("Detected potato.png change: " + kind.name());
                              handlePotatoStateChange(shaderpackPath);
                           }
                        }
                     }

                     boolean valid = key.reset();
                     if (!valid) {
                        debugLog("WatchKey no longer valid");
                        return;
                     }
                  }
               } catch (InterruptedException e) {
                  debugLog("WatchService interrupted");
                  return;
               } catch (Exception e) {
                  debugLog("Error in WatchService loop: " + e.getMessage());
               }
            }

            return;
         }

         debugLog("Textures directory doesn't exist, cannot monitor");
      } catch (IOException e) {
         debugLog("Failed to create WatchService: " + e.getMessage());
         return;
      } finally {
         if (watchKey != null) {
            watchKey.cancel();
         }

         if (watchService != null) {
            try {
               watchService.close();
            } catch (IOException e) {
               debugLog("Error closing WatchService: " + e.getMessage());
            }
         }
      }
   }

   private static void handlePotatoStateChange(Path shaderpackPath) {
      boolean currentState = performPotatoCheck(shaderpackPath);
      String pathKey = shaderpackPath.toString();
      Boolean previousState = shaderpackStates.get(pathKey);
      debugLog("Potato.png state changed from " + previousState + " to " + currentState);
      shaderpackStates.put(pathKey, currentState);
      if (currentState) {
         debugLog("potato.png has returned - triggering shader reload");
      } else {
         debugLog("potato.png has been removed - triggering shader reload");
      }

      IrisReloadManager.findAndScheduleReload();
   }

   public static boolean shouldAddPotatoRemovedDefine(Path shaderpackPath) {
      if (shaderpackPath == null) {
         return false;
      }

      setCurrentShaderpack(shaderpackPath);
      boolean potatoExists = checkPotatoExists(shaderpackPath);
      return !potatoExists;
   }
}
