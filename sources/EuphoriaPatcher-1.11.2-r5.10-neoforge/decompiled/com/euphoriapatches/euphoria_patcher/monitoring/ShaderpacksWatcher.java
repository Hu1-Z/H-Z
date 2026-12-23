package com.euphoriapatches.euphoria_patcher.monitoring;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.services.PatchLibrary;
import com.euphoriapatches.euphoria_patcher.services.ShaderDetector;
import com.euphoriapatches.euphoria_patcher.services.ShaderNamingService;
import com.euphoriapatches.euphoria_patcher.services.ShaderValidator;
import com.euphoriapatches.euphoria_patcher.util.UserInstallErrorMessages;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.WatchEvent.Kind;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ShaderpacksWatcher {
   private final Path shaderpacks;
   private final WatchService watchService;
   private final ScheduledExecutorService executor;
   private final ShaderpacksWatcherUtils utilsInstance;
   private boolean isRunning = false;
   private final Set<String> processedFiles = new HashSet<>();
   private final Set<String> invalidByteSizeFiles = new HashSet<>();
   private final Map<String, ShaderpacksWatcher.FileMetadata> fileMetadata = new HashMap<>();
   private final Map<String, Boolean> byteSizeVerificationCache = new HashMap<>();
   private long lastByteSizeVerificationTime = 0L;
   private static final long BYTE_SIZE_VERIFICATION_COOLDOWN = 5000L;

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ShaderpacksWatcher] " + message);
   }

   private ShaderDetector getShaderDetector() {
      EuphoriaPatcher euphoriaPatcher = EuphoriaPatcher.getInstance();
      return euphoriaPatcher != null ? euphoriaPatcher.getShaderDetector() : null;
   }

   private ShaderNamingService getNamingService() {
      EuphoriaPatcher euphoriaPatcher = EuphoriaPatcher.getInstance();
      return euphoriaPatcher != null ? euphoriaPatcher.getNamingService() : null;
   }

   public ShaderpacksWatcher(ShaderpacksWatcherUtils patcher) throws IOException {
      this(patcher, false);
   }

   public ShaderpacksWatcher(ShaderpacksWatcherUtils utilsInstance, boolean skipInitialScan) throws IOException {
      debugLog("Initializing ShaderpacksWatcher" + (skipInitialScan ? " (skipping initial scan)" : ""));
      this.utilsInstance = utilsInstance;
      this.shaderpacks = EuphoriaPatcher.shaderpacks;
      this.watchService = FileSystems.getDefault().newWatchService();
      this.executor = Executors.newSingleThreadScheduledExecutor(r -> {
         Thread thread = new Thread(r, "EuphoriaPatches-FileWatcher");
         thread.setDaemon(true);
         return thread;
      });
      debugLog("Registering watch events for directory: " + this.shaderpacks);
      this.shaderpacks
         .register(
            this.watchService,
            StandardWatchEventKinds.ENTRY_CREATE,
            StandardWatchEventKinds.ENTRY_MODIFY,
            StandardWatchEventKinds.ENTRY_DELETE,
            StandardWatchEventKinds.OVERFLOW
         );
      if (!skipInitialScan) {
         debugLog("Performing initial directory scan");
         this.initialScan();
      } else {
         debugLog("Skipping initial scan as requested");
      }
   }

   private void initialScan() {
      debugLog("Starting initial scan of shaderpacks directory");
      int fileCount = 0;

      try {
         DirectoryStream<Path> stream = Files.newDirectoryStream(this.shaderpacks);

         try {
            for (Path path : stream) {
               String fileName = path.getFileName().toString();
               debugLog("Checking file: " + fileName);
               if (this.isPotentialShaderPack(path)) {
                  this.processedFiles.add(fileName);
                  fileCount++;
                  debugLog("Added to processed files: " + fileName);

                  try {
                     BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
                     this.fileMetadata.put(fileName, new ShaderpacksWatcher.FileMetadata(attrs.size(), attrs.lastModifiedTime().toMillis()));
                     debugLog("Saved file metadata for: " + fileName + " (size: " + attrs.size() + ", modified: " + attrs.lastModifiedTime().toMillis() + ")");
                  } catch (IOException e) {
                     debugLog("Error reading file attributes for " + fileName + ": " + e.getMessage());
                     EuphoriaPatcher.log(2, 0, "Error reading file attributes: " + e.getMessage());
                  }
               } else {
                  debugLog("Not a potential shader pack: " + fileName);
               }
            }

            debugLog("Initial scan complete. Found " + fileCount + " potential shader packs");
         } catch (Throwable var9) {
            if (stream != null) {
               try {
                  stream.close();
               } catch (Throwable var7) {
                  var9.addSuppressed(var7);
               }
            }

            throw var9;
         }

         if (stream != null) {
            stream.close();
         }
      } catch (IOException e) {
         debugLog("Error during initial directory scan: " + e.getMessage());
         EuphoriaPatcher.log(2, 0, "Error during initial directory scan: " + e.getMessage());
      }
   }

   public void startWatching() {
      if (this.isRunning) {
         debugLog("Watcher already running, ignoring start request");
      } else {
         debugLog("Starting to watch shaderpacks folder");
         this.isRunning = true;
         EuphoriaPatcher.log(0, "Watching shaderpacks folder for ComplementaryShaders_r5.10...");
         this.executor
            .scheduleWithFixedDelay(
               () -> {
                  try {
                     debugLog("Polling for file system events");
                     WatchKey key = this.watchService.poll();
                     if (key != null) {
                        debugLog("Processing watch events");

                        for (WatchEvent<?> event : key.pollEvents()) {
                           Kind<?> kind = event.kind();
                           WatchEvent<Path> ev = (WatchEvent<Path>)event;
                           Path fileName = ev.context();
                           String fileNameStr = fileName.toString();
                           debugLog("Event: " + kind.name() + " for file: " + fileNameStr);
                           if (kind == StandardWatchEventKinds.OVERFLOW) {
                              debugLog("OVERFLOW detected, performing full directory rescan");
                              EuphoriaPatcher.log(0, "Detected filesystem overflow, rescanning directory");
                              this.scanDirectory();
                           } else if (kind == StandardWatchEventKinds.ENTRY_DELETE) {
                              debugLog("DELETE event: removing " + fileNameStr + " from tracking");
                              this.processedFiles.remove(fileNameStr);
                              this.invalidByteSizeFiles.remove(fileNameStr);
                              this.fileMetadata.remove(fileNameStr);
                              this.byteSizeVerificationCache.remove(fileNameStr);
                           } else if (kind == StandardWatchEventKinds.ENTRY_CREATE || kind == StandardWatchEventKinds.ENTRY_MODIFY) {
                              Path fullPath = this.shaderpacks.resolve(fileName);
                              debugLog((kind == StandardWatchEventKinds.ENTRY_CREATE ? "CREATE" : "MODIFY") + " event: Processing " + fileNameStr);

                              try {
                                 debugLog("Waiting for file system to settle");
                                 Thread.sleep(1000L);
                                 if (!this.isRunning) {
                                    debugLog("Watcher stopped during event processing");
                                    return;
                                 }

                                 if (!Files.exists(fullPath)) {
                                    debugLog("File no longer exists: " + fileNameStr);
                                 } else {
                                    ShaderDetector detector = this.getShaderDetector();
                                    if (detector != null && detector.isNewerDevVersion(fullPath)) {
                                       debugLog("Dev version detected, processing and shutting down watcher: " + fileNameStr);
                                       EuphoriaPatcher.log(0, "Detected newer dev version: " + fileNameStr);
                                       this.utilsInstance.processNewShaderpack(fullPath);
                                       return;
                                    }

                                    if (!this.isPotentialShaderPack(fullPath)) {
                                       debugLog("Not a potential shader pack: " + fileNameStr);
                                    } else {
                                       try {
                                          debugLog("Reading file attributes: " + fileNameStr);
                                          BasicFileAttributes attrs = Files.readAttributes(fullPath, BasicFileAttributes.class);
                                          ShaderpacksWatcher.FileMetadata newMetadata = new ShaderpacksWatcher.FileMetadata(
                                             attrs.size(), attrs.lastModifiedTime().toMillis()
                                          );
                                          ShaderpacksWatcher.FileMetadata oldMetadata = this.fileMetadata.get(fileNameStr);
                                          boolean isNewFile = !this.processedFiles.contains(fileNameStr);
                                          boolean isInvalidByteSize = this.invalidByteSizeFiles.contains(fileNameStr);
                                          boolean hasChanged = oldMetadata != null && oldMetadata.hasChanged(newMetadata);
                                          debugLog("File status - new: " + isNewFile + ", invalid byte size: " + isInvalidByteSize + ", changed: " + hasChanged);
                                          boolean shouldProcess = isNewFile || isInvalidByteSize || hasChanged;
                                          this.fileMetadata.put(fileNameStr, newMetadata);
                                          debugLog("Updated file metadata for: " + fileNameStr);
                                          if (shouldProcess) {
                                             if (isNewFile) {
                                                debugLog("Processing new shader pack: " + fileNameStr);
                                                EuphoriaPatcher.log(0, "Detected new shader pack: " + fileNameStr);
                                             } else if (hasChanged) {
                                                debugLog("Processing changed shader pack: " + fileNameStr);
                                                EuphoriaPatcher.log(0, "Detected changed shader pack: " + fileNameStr);
                                             } else {
                                                debugLog("Re-checking previously invalid shader pack: " + fileNameStr);
                                                EuphoriaPatcher.log(0, "Re-checking previously invalid shader pack: " + fileNameStr);
                                             }

                                             debugLog("Starting shader pack processing for: " + fileNameStr);
                                             boolean wasSuccessful = this.utilsInstance.processNewShaderpack(fullPath);
                                             debugLog("Shader pack processing " + (wasSuccessful ? "successful" : "failed") + " for: " + fileNameStr);
                                             if (wasSuccessful) {
                                                this.processedFiles.add(fileNameStr);
                                                this.invalidByteSizeFiles.remove(fileNameStr);
                                                debugLog("Added to processed files: " + fileNameStr);
                                             } else {
                                                this.invalidByteSizeFiles.add(fileNameStr);
                                                debugLog("Added to invalid byte size files: " + fileNameStr);
                                             }
                                          } else {
                                             debugLog("Skipping already processed file: " + fileNameStr);
                                          }
                                       } catch (IOException e) {
                                          debugLog("Error reading file attributes: " + e.getMessage());
                                          EuphoriaPatcher.log(2, 0, "Error reading file attributes: " + e.getMessage());
                                       }
                                    }
                                 }
                              } catch (InterruptedException ie) {
                                 debugLog("Thread interrupted, likely during shutdown");
                                 Thread.currentThread().interrupt();
                                 return;
                              } catch (Exception e) {
                                 debugLog("Error in shader pack watcher: " + e.getMessage());
                                 EuphoriaPatcher.log(3, 0, "Error in shader pack watcher: " + e.getMessage());
                              }
                           }
                        }

                        key.reset();
                        debugLog("Watch key reset, waiting for next events");
                     } else {
                        debugLog("No events to process");
                     }
                  } catch (Exception e) {
                     debugLog("Error in shader pack watcher main loop: " + e.getMessage());
                     EuphoriaPatcher.log(3, 0, "Error in shader pack watcher: " + e.getMessage());
                  }
               },
               0L,
               2L,
               TimeUnit.SECONDS
            );
         debugLog("Watcher scheduled and running");
      }
   }

   private void scanDirectory() {
      debugLog("Starting full directory scan");
      int scannedCount = 0;
      int processedCount = 0;

      try {
         DirectoryStream<Path> stream = Files.newDirectoryStream(this.shaderpacks);

         label129: {
            try {
               for (Path path : stream) {
                  String fileName = path.getFileName().toString();
                  scannedCount++;
                  debugLog("Scanning file: " + fileName);
                  ShaderDetector detector = this.getShaderDetector();
                  if (detector != null && detector.isNewerDevVersion(path)) {
                     debugLog("Dev version detected during scan, processing and shutting down watcher: " + fileName);
                     EuphoriaPatcher.log(0, "Detected newer dev version during scan: " + fileName);
                     this.utilsInstance.processNewShaderpack(path);
                     break label129;
                  }

                  if (!this.isPotentialShaderPack(path)) {
                     debugLog("Not a potential shader pack: " + fileName);
                  } else {
                     try {
                        BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
                        ShaderpacksWatcher.FileMetadata newMetadata = new ShaderpacksWatcher.FileMetadata(attrs.size(), attrs.lastModifiedTime().toMillis());
                        ShaderpacksWatcher.FileMetadata oldMetadata = this.fileMetadata.get(fileName);
                        boolean isNewFile = !this.processedFiles.contains(fileName);
                        boolean isInvalidByteSize = this.invalidByteSizeFiles.contains(fileName);
                        boolean hasChanged = oldMetadata != null && oldMetadata.hasChanged(newMetadata);
                        debugLog("File status - new: " + isNewFile + ", invalid byte size: " + isInvalidByteSize + ", changed: " + hasChanged);
                        boolean shouldProcess = isNewFile || isInvalidByteSize || hasChanged;
                        this.fileMetadata.put(fileName, newMetadata);
                        debugLog("Updated file metadata for: " + fileName);
                        if (shouldProcess) {
                           if (isNewFile) {
                              debugLog("Processing new shader pack: " + fileName);
                              EuphoriaPatcher.log(0, "Found new shader pack during scan: " + fileName);
                           } else if (hasChanged) {
                              debugLog("Processing changed shader pack: " + fileName);
                              EuphoriaPatcher.log(0, "Found changed shader pack during scan: " + fileName);
                           } else {
                              debugLog("Re-checking previously invalid shader pack: " + fileName);
                              EuphoriaPatcher.log(0, "Re-checking previously invalid shader pack during scan: " + fileName);
                           }

                           debugLog("Starting shader pack processing for: " + fileName);
                           boolean wasSuccessful = this.utilsInstance.processNewShaderpack(path);
                           debugLog("Shader pack processing " + (wasSuccessful ? "successful" : "failed") + " for: " + fileName);
                           processedCount++;
                           if (wasSuccessful) {
                              this.processedFiles.add(fileName);
                              this.invalidByteSizeFiles.remove(fileName);
                              debugLog("Added to processed files: " + fileName);
                           } else {
                              this.invalidByteSizeFiles.add(fileName);
                              debugLog("Added to invalid byte size files: " + fileName);
                           }
                        } else {
                           debugLog("Skipping already processed file: " + fileName);
                        }
                     } catch (IOException e) {
                        debugLog("Error reading file attributes during scan for " + fileName + ": " + e.getMessage());
                        EuphoriaPatcher.log(2, 0, "Error reading file attributes during scan: " + e.getMessage());
                     }
                  }
               }

               debugLog("Directory scan complete. Scanned: " + scannedCount + " files, Processed: " + processedCount + " files");
            } catch (Throwable var18) {
               if (stream != null) {
                  try {
                     stream.close();
                  } catch (Throwable var16) {
                     var18.addSuppressed(var16);
                  }
               }

               throw var18;
            }

            if (stream != null) {
               stream.close();
            }

            return;
         }

         if (stream != null) {
            stream.close();
         }
      } catch (IOException e) {
         debugLog("Error scanning directory: " + e.getMessage());
         EuphoriaPatcher.log(2, 0, "Error scanning directory: " + e.getMessage());
      }
   }

   public void stopWatching() {
      if (!this.isRunning) {
         debugLog("Watcher not running, ignoring stop request");
      } else {
         debugLog("Stopping shader packs watcher");
         this.isRunning = false;
         EuphoriaPatcher.log(0, "Stopping shaderpacks folder watcher");
         this.executor.shutdownNow();
         debugLog("Executor service shutdown requested");

         try {
            this.watchService.close();
            debugLog("Watch service closed");
         } catch (IOException e) {
            debugLog("Error closing watch service: " + e.getMessage());
            EuphoriaPatcher.log(3, "Error closing watch service: " + e.getMessage());
         }
      }
   }

   public void resetProcessedFiles() {
      debugLog("Resetting processed files tracking");
      this.processedFiles.clear();
      this.invalidByteSizeFiles.clear();
      this.fileMetadata.clear();
      EuphoriaPatcher.log(0, "Resetting file watcher to detect replacements");
      debugLog("File tracking reset complete");
   }

   public void resetAfterByeSizeFailure() {
      debugLog("Resetting after byte size failure");
      this.processedFiles.clear();
      this.fileMetadata.clear();
      debugLog("Processed files and metadata cleared, invalid byte size tracking maintained");
      if (!this.isRunning) {
         debugLog("Watcher stopped, attempting to restart");

         try {
            this.startWatching();
            debugLog("Watcher successfully restarted");
         } catch (Exception e) {
            debugLog("Failed to restart watcher: " + e.getMessage());
            EuphoriaPatcher.log(3, 0, "Failed to restart watcher after byte size failure: " + e.getMessage());
         }
      }
   }

   public void trackInvalidByteSizeFile(String fileName) {
      if (fileName != null && !fileName.isEmpty()) {
         debugLog("Tracking invalid byte size file: " + fileName);
         this.invalidByteSizeFiles.add(fileName);
      } else {
         debugLog("Attempted to track null or empty filename as invalid");
      }
   }

   public boolean isRunning() {
      return this.isRunning;
   }

   public static ShaderpacksWatcher createAndStart(ShaderpacksWatcherUtils utilsInstance) {
      return createAndStart(utilsInstance, false);
   }

   public static ShaderpacksWatcher createAndStart(ShaderpacksWatcherUtils utilsInstance, boolean skipInitialScan) {
      debugLog("Creating and starting new ShaderpacksWatcher" + (skipInitialScan ? " (skipping initial scan)" : ""));

      try {
         ShaderpacksWatcher watcher = new ShaderpacksWatcher(utilsInstance, skipInitialScan);
         watcher.startWatching();
         debugLog("ShaderpacksWatcher successfully created and started");
         return watcher;
      } catch (IOException e) {
         debugLog("Failed to create shaderpacks watcher: " + e.getMessage());
         EuphoriaPatcher.log(3, 0, "Failed to create shaderpacks watcher: " + e.getMessage());
         return null;
      }
   }

   private boolean isPotentialShaderPack(Path path) {
      String fileName = path.getFileName().toString();
      if (fileName.contains("_0EuphoriaPatches_ErrorShader")) {
         debugLog("Skipping error shader from processing: " + fileName);
         return false;
      }

      try {
         debugLog("Evaluating potential shader pack: " + fileName);
         boolean nameMatches = fileName.matches("Complementary.*_r5.10.*") && !fileName.contains("EuphoriaPatches");
         if (nameMatches) {
            debugLog("File name matches shader pack pattern: " + fileName);
            if (!fileName.endsWith(".zip")) {
               boolean isDir = Files.isDirectory(path);
               debugLog("Directory validation: " + (isDir ? "valid" : "invalid") + " - " + fileName);
               return isDir;
            } else {
               boolean validZip = Files.exists(path) && Files.size(path) > 0L;
               debugLog("ZIP file validation: " + (validZip ? "valid" : "invalid") + " - " + fileName);
               return validZip;
            }
         } else {
            if (PatchLibrary.getFailure() != null) {
               debugLog("Bundled patch is unusable, skipping byte size verification: " + fileName);
               return false;
            }

            if (this.byteSizeVerificationCache.containsKey(fileName)) {
               boolean cached = this.byteSizeVerificationCache.get(fileName);
               debugLog("Using cached verification result for " + fileName + ": " + cached);
               return cached;
            }

            long currentTime = System.currentTimeMillis();
            if (currentTime - this.lastByteSizeVerificationTime < 5000L) {
               debugLog("Skipping byte size verification due to cooldown: " + fileName);
               return false;
            }

            this.lastByteSizeVerificationTime = currentTime;
            debugLog("Updated verification time, proceeding with byte size check: " + fileName);
            if ((!fileName.endsWith(".zip") || !Files.exists(path) || Files.size(path) <= 100000L) && !Files.isDirectory(path)) {
               debugLog("File too small or invalid for byte size verification: " + fileName);
               debugLog("File is not a potential shader pack: " + fileName);
               return false;
            }

            debugLog("Starting byte size verification for: " + fileName);
            EuphoriaPatcher.log(0, "Checking if file matches by byte size (watcher): " + fileName);
            boolean isValidByByteSize = false;
            ShaderDetector detector = this.getShaderDetector();
            if (detector != null) {
               ShaderValidator validator = new ShaderValidator();
               isValidByByteSize = validator.validateByByteSize(path, 1, 1);
               debugLog("Byte size verification result: " + (isValidByByteSize ? "valid" : "invalid") + " - " + fileName);
               if (isValidByByteSize) {
                  EuphoriaPatcher.log(0, "File passed byte size verification: " + fileName);
               } else {
                  EuphoriaPatcher.log(
                     3,
                     "The "
                        + fileName
                        + " shaderpack which just got added did not pass the byte size verification for "
                        + "Complementary"
                        + "Shaders"
                        + "_r5.10"
                        + ". It may be an incorrect version or modified."
                  );
                  EuphoriaPatcher.log(3, "Please download the correct and official version from https://www.complementary.dev/manual-download/");
                  UserInstallErrorMessages.copyLinkMessage();
               }

               if (isValidByByteSize) {
                  debugLog("Found valid shader by byte size, renaming: " + fileName);
                  EuphoriaPatcher.log(0, "Found valid shader by byte size in watcher: " + fileName);
                  ShaderNamingService namingService = this.getNamingService();
                  Path renamedPath = namingService != null ? namingService.renameToCorrectShaderName(path) : path;
                  String newFileName = renamedPath.getFileName().toString();
                  debugLog("Renamed from " + fileName + " to " + newFileName);
                  this.byteSizeVerificationCache.put(fileName, true);
                  debugLog("Added to byte size cache: " + fileName);
                  if (!fileName.equals(newFileName)) {
                     this.byteSizeVerificationCache.put(newFileName, true);
                     debugLog("Added new name to byte size cache: " + newFileName);
                     this.processedFiles.remove(fileName);
                     this.invalidByteSizeFiles.remove(fileName);
                     this.fileMetadata.remove(fileName);
                     debugLog("Updated tracking for renamed file");
                  }
               }
            } else {
               debugLog("Patcher is null, cannot verify by byte size: " + fileName);
            }

            this.byteSizeVerificationCache.put(fileName, isValidByByteSize);
            debugLog("Cached byte size verification result: " + fileName + " = " + isValidByByteSize);
            return isValidByByteSize;
         }
      } catch (IOException e) {
         debugLog("Error checking shader pack name: " + fileName + " - " + e.getMessage());
         EuphoriaPatcher.log(2, 0, "Error checking shader pack name: " + e.getMessage());
         return false;
      }
   }

   private static class FileMetadata {
      final long size;
      final long lastModified;

      FileMetadata(long size, long lastModified) {
         this.size = size;
         this.lastModified = lastModified;
      }

      boolean hasChanged(ShaderpacksWatcher.FileMetadata other) {
         return this.size != other.size || this.lastModified != other.lastModified;
      }
   }
}
