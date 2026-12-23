package com.euphoriapatches.euphoria_patcher.features.properties;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.integration.ShaderLoader;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.services.ShaderDetector;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.WatchEvent.Kind;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

public class PropertiesWatcher {
   private static volatile String currentShaderpackPath = null;
   private static Thread configWatcherThread = null;
   private static Thread propertiesWatcherThread = null;
   private static volatile boolean running = false;
   private static WatchService configWatchService = null;
   private static WatchService propertiesWatchService = null;
   private static final Map<WatchKey, Path> propertiesWatchKeys = new ConcurrentHashMap<>();
   private static final Map<Path, Long> lastModificationTimes = new ConcurrentHashMap<>();
   private static final long DEBOUNCE_DELAY_MS = 1000L;
   private static volatile long lastMergeTime = 0L;
   private static final long MERGE_COOLDOWN_MS = 2000L;
   private static final String PROPERTIES_DIR_NAME = "blockProperties";
   private static final String TARGET_PROPERTIES_FILE_NAME = "block.properties";

   public static void startWatcher() {
      if (running) {
         debugLog("Watcher already running - stopping old threads first");
         stopMonitoring();

         try {
            Thread.sleep(100L);
         } catch (InterruptedException var1) {
         }
      }

      running = true;
      debugLog("Starting PropertiesWatcher");
      startConfigWatcher();
      updateCurrentShader();
   }

   private static void startConfigWatcher() {
      configWatcherThread = new Thread(() -> {
         debugLog("Started config file monitoring thread");

         label162: {
            try {
               Path configPath = ShaderLoader.getShaderLoaderConfigPath();
               if (configPath != null && Files.exists(configPath)) {
                  configWatchService = FileSystems.getDefault().newWatchService();
                  Path configDir = configPath.getParent();
                  debugLog("Registered WatchService on config directory: " + configDir);

                  while (true) {
                     if (!running) {
                        break label162;
                     }

                     try {
                        WatchKey key = configWatchService.poll(500L, TimeUnit.MILLISECONDS);
                        if (key != null) {
                           for (WatchEvent<?> event : key.pollEvents()) {
                              Kind<?> kind = event.kind();
                              if (kind != StandardWatchEventKinds.OVERFLOW) {
                                 WatchEvent<Path> ev = (WatchEvent<Path>)event;
                                 Path filename = ev.context();
                                 Path changedFile = configDir.resolve(filename);
                                 if (Files.isSameFile(changedFile, configPath)) {
                                    debugLog("Config file changed, checking for shader change");

                                    try {
                                       Thread.sleep(500L);
                                    } catch (InterruptedException var22) {
                                    }

                                    updateCurrentShader();
                                 }
                              }
                           }

                           boolean valid = key.reset();
                           if (!valid) {
                              debugLog("Config WatchKey no longer valid");
                              break label162;
                           }
                        }
                     } catch (InterruptedException e) {
                        if (running) {
                           debugLog("Config watcher interrupted");
                        }
                        break label162;
                     } catch (Exception e) {
                        debugLog("Error in config watcher: " + e.getMessage());
                        debugLog(EuphoriaLogger.getStackTrace(e));
                     }
                  }
               }

               debugLog("No shader loader config file found, cannot monitor");
            } catch (IOException e) {
               debugLog("Failed to create config WatchService: " + e.getMessage());
               debugLog(EuphoriaLogger.getStackTrace(e));
               break label162;
            } finally {
               if (configWatchService != null) {
                  try {
                     configWatchService.close();
                  } catch (IOException e) {
                     debugLog("Error closing config watch service: " + e.getMessage());
                  }
               }
            }

            return;
         }

         debugLog("Stopped config file monitoring thread");
      }, "PropertiesWatcher-Config");
      configWatcherThread.setDaemon(true);
      configWatcherThread.start();
   }

   private static void updateCurrentShader() {
      Path shaderpackPath = ShaderLoader.getCurrentShaderpackPath();
      if (shaderpackPath == null) {
         debugLog("No current shaderpack detected");
         stopPropertiesWatcher();
         currentShaderpackPath = null;
      } else {
         String pathKey = shaderpackPath.toString();
         if (!pathKey.equals(currentShaderpackPath)) {
            debugLog("Shaderpack changed to: " + pathKey);
            if (currentShaderpackPath != null) {
               debugLog("Stopping monitoring for previous shaderpack");
               stopPropertiesWatcher();
            }

            currentShaderpackPath = pathKey;
            EuphoriaPatcher instance = EuphoriaPatcher.getInstance();
            if (instance == null) {
               debugLog("EuphoriaPatcher instance not available yet");
               return;
            }

            ShaderDetector shaderDetector = instance.getShaderDetector();
            if (!shaderDetector.isEuphoriaPatchesShader(shaderpackPath)) {
               debugLog("Shaderpack is not an Euphoria Patches shader, skipping monitoring");
               return;
            }

            Path propertiesDir = shaderpackPath.resolve("shaders/blockProperties");
            if (!Files.exists(propertiesDir) || !Files.isDirectory(propertiesDir)) {
               debugLog("Properties directory does not exist, skipping monitoring");
               return;
            }

            debugLog("Euphoria Patches shader with properties directory detected");
            performMerge(shaderpackPath);
            if (Files.isDirectory(shaderpackPath)) {
               debugLog("Starting properties monitoring for directory shaderpack");
               startPropertiesWatcher(shaderpackPath);
            } else {
               debugLog("Shaderpack is not a directory, skipping continuous monitoring");
            }
         }
      }
   }

   private static void startPropertiesWatcher(Path shaderpackPath) {
      propertiesWatcherThread = new Thread(() -> {
         debugLog("Started properties monitoring thread for: " + shaderpackPath);

         try {
            monitorPropertiesDirectory(shaderpackPath);
         } catch (Exception e) {
            debugLog("Error in properties monitoring thread: " + e.getMessage());
            debugLog(EuphoriaLogger.getStackTrace(e));
         }

         debugLog("Stopped properties monitoring thread");
      }, "PropertiesWatcher-Properties");
      propertiesWatcherThread.setDaemon(true);
      propertiesWatcherThread.start();
   }

   private static void stopPropertiesWatcher() {
      if (propertiesWatcherThread != null) {
         debugLog("Stopping properties watcher thread");
         propertiesWatcherThread.interrupt();

         try {
            propertiesWatcherThread.join(2000L);
         } catch (InterruptedException e) {
            debugLog("Interrupted while waiting for properties watcher to stop");
         }

         propertiesWatcherThread = null;
      }

      for (WatchKey key : propertiesWatchKeys.keySet()) {
         key.cancel();
      }

      propertiesWatchKeys.clear();
      if (propertiesWatchService != null) {
         try {
            propertiesWatchService.close();
         } catch (IOException e) {
            debugLog("Error closing properties watch service: " + e.getMessage());
         }

         propertiesWatchService = null;
      }

      lastModificationTimes.clear();
   }

   public static void stopMonitoring() {
      if (running) {
         debugLog("Stopping all monitoring threads");
         running = false;
         if (configWatcherThread != null) {
            configWatcherThread.interrupt();

            try {
               configWatcherThread.join(2000L);
            } catch (InterruptedException e) {
               debugLog("Interrupted while waiting for config watcher to stop");
            }

            configWatcherThread = null;
         }

         if (configWatchService != null) {
            try {
               configWatchService.close();
            } catch (IOException e) {
               debugLog("Error closing config watch service: " + e.getMessage());
            }

            configWatchService = null;
         }

         stopPropertiesWatcher();
         currentShaderpackPath = null;
      }
   }

   private static void monitorPropertiesDirectory(Path shaderpackPath) {
      Path propertiesDir = shaderpackPath.resolve("shaders/blockProperties");
      if (Files.exists(propertiesDir) && Files.isDirectory(propertiesDir)) {
         try {
            propertiesWatchService = FileSystems.getDefault().newWatchService();
            registerDirectoryTree(propertiesDir);
            debugLog("Registered WatchService on properties directory and subdirectories");

            while (running && propertiesWatcherThread != null && !propertiesWatcherThread.isInterrupted()) {
               try {
                  WatchKey key = propertiesWatchService.poll(500L, TimeUnit.MILLISECONDS);
                  if (key != null) {
                     Path dir = propertiesWatchKeys.get(key);
                     if (dir == null) {
                        debugLog("WatchKey not in map, skipping");
                        key.reset();
                     } else {
                        boolean shouldMerge = false;

                        for (WatchEvent<?> event : key.pollEvents()) {
                           Kind<?> kind = event.kind();
                           if (kind != StandardWatchEventKinds.OVERFLOW) {
                              WatchEvent<Path> ev = (WatchEvent<Path>)event;
                              Path filename = ev.context();
                              Path fullPath = dir.resolve(filename);
                              debugLog("Detected " + kind.name() + " for: " + fullPath);
                              if (kind == StandardWatchEventKinds.ENTRY_CREATE && Files.isDirectory(fullPath)) {
                                 debugLog("New directory created, registering: " + fullPath);
                                 registerDirectoryTree(fullPath);
                              }

                              if (fullPath.toString().endsWith(".properties") || Files.isDirectory(fullPath)) {
                                 long currentTime = System.currentTimeMillis();
                                 Long lastModTime = lastModificationTimes.get(fullPath);
                                 if (lastModTime != null && currentTime - lastModTime <= 1000L) {
                                    debugLog("Change detected but within debounce period, skipping");
                                 } else {
                                    lastModificationTimes.put(fullPath, currentTime);
                                    shouldMerge = true;
                                    debugLog("Change detected in properties structure, will trigger merge");
                                 }
                              }
                           }
                        }

                        boolean valid = key.reset();
                        if (!valid) {
                           debugLog("WatchKey no longer valid, removing");
                           propertiesWatchKeys.remove(key);
                        }

                        if (shouldMerge) {
                           long currentTime = System.currentTimeMillis();
                           if (currentTime - lastMergeTime > 2000L) {
                              try {
                                 Thread.sleep(500L);
                              } catch (InterruptedException var14) {
                              }

                              debugLog("Triggering properties merge");
                              performMerge(shaderpackPath);
                              lastMergeTime = currentTime;
                           } else {
                              debugLog("Merge request within cooldown period, skipping");
                           }
                        }
                     }
                  }
               } catch (InterruptedException e) {
                  debugLog("Properties watcher interrupted");
                  break;
               } catch (Exception e) {
                  debugLog("Error processing properties watch events: " + e.getMessage());
                  debugLog(EuphoriaLogger.getStackTrace(e));
               }
            }
         } catch (IOException e) {
            debugLog("Failed to create properties WatchService: " + e.getMessage());
            debugLog(EuphoriaLogger.getStackTrace(e));
         }
      } else {
         debugLog("Properties directory does not exist, cannot monitor");
      }
   }

   private static void registerDirectoryTree(Path directory) throws IOException {
      registerDirectory(directory);
      Stream<Path> paths = Files.walk(directory);

      try {
         paths.filter(x$0 -> Files.isDirectory(x$0)).filter(path -> !path.equals(directory)).forEach(path -> {
            try {
               registerDirectory(path);
            } catch (IOException e) {
               debugLog("Failed to register directory: " + path + " - " + e.getMessage());
            }
         });
      } catch (Throwable var5) {
         if (paths != null) {
            try {
               paths.close();
            } catch (Throwable var4) {
               var5.addSuppressed(var4);
            }
         }

         throw var5;
      }

      if (paths != null) {
         paths.close();
      }
   }

   private static void registerDirectory(Path directory) throws IOException {
      WatchKey key = directory.register(
         propertiesWatchService, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_DELETE, StandardWatchEventKinds.ENTRY_MODIFY
      );
      propertiesWatchKeys.put(key, directory);
      debugLog("Registered directory: " + directory);
   }

   private static void performMerge(Path shaderpackPath) {
      try {
         Path propertiesDir = shaderpackPath.resolve("shaders/blockProperties");
         Path targetFile = shaderpackPath.resolve("shaders/block.properties");
         debugLog("Initiating merge: " + propertiesDir + " -> " + targetFile);
         boolean success = PropertiesMerger.mergeProperties(propertiesDir, targetFile);
         if (success) {
            debugLog("Properties merge completed successfully");
            EuphoriaPatcher.log(0, "Auto-merged properties files into block.properties");
         } else {
            debugLog("Properties merge failed");
         }
      } catch (Exception e) {
         debugLog("Error during merge: " + e.getMessage());
         debugLog(EuphoriaLogger.getStackTrace(e));
      }
   }

   public static Path getCurrentMonitoredShaderpackPath() {
      return currentShaderpackPath != null ? Paths.get(currentShaderpackPath) : null;
   }

   public static boolean isMonitoring() {
      return running;
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[PropertiesWatcher] " + message);
   }
}
