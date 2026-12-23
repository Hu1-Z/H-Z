package com.euphoriapatches.euphoria_patcher.services;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.shader.ShaderVersionComparator;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.exception.ShaderPatcherException;
import java.io.File;
import java.net.URL;
import java.nio.file.Path;
import java.security.CodeSource;
import java.security.ProtectionDomain;
import java.util.List;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.jetbrains.annotations.NotNull;

public class ShaderValidator {
   private static Boolean oshiAvailableCache = null;

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ShaderValidator] " + message);
   }

   private static boolean isOshiAvailable() {
      if (oshiAvailableCache != null) {
         return oshiAvailableCache;
      }

      try {
         Class<?> systemInfoClass = Class.forName("oshi.SystemInfo");
         ProtectionDomain protectionDomain = systemInfoClass.getProtectionDomain();
         CodeSource codeSource = protectionDomain.getCodeSource();
         if (codeSource != null) {
            URL location = codeSource.getLocation();
            debugLog("OSHI library found!");
            debugLog("  Location: " + location);
            debugLog("  Protocol: " + location.getProtocol());
            debugLog("  Path: " + location.getPath());

            try {
               File file = new File(location.toURI());
               debugLog("  File: " + file.getAbsolutePath());
               debugLog("  File size: " + file.length() + " bytes");
               debugLog("  Exists: " + file.exists());
               debugLog("  Is file: " + file.isFile());
            } catch (Exception e) {
               debugLog("  Could not resolve to file: " + e.getMessage());
            }
         } else {
            debugLog("OSHI library found, but code source is null (might be loaded from system classloader)");
         }

         ClassLoader classLoader = systemInfoClass.getClassLoader();
         if (classLoader != null) {
            debugLog("  ClassLoader: " + classLoader.getClass().getName());
            debugLog("  ClassLoader toString: " + classLoader);
         } else {
            debugLog("  ClassLoader: Bootstrap ClassLoader (null)");
         }

         Package pkg = systemInfoClass.getPackage();
         if (pkg != null) {
            debugLog("  Package: " + pkg.getName());
            if (pkg.getImplementationTitle() != null) {
               debugLog("  Implementation Title: " + pkg.getImplementationTitle());
            }

            if (pkg.getImplementationVersion() != null) {
               debugLog("  Implementation Version: " + pkg.getImplementationVersion());
            }

            if (pkg.getImplementationVendor() != null) {
               debugLog("  Implementation Vendor: " + pkg.getImplementationVendor());
            }
         }

         oshiAvailableCache = true;
         return true;
      } catch (ClassNotFoundException e) {
         debugLog("OSHI library not found: " + e.getMessage());
         oshiAvailableCache = false;
         return false;
      }
   }

   private static int determineOptimalThreadCountWithOshi() {
      try {
         Class<?> systemInfoClass = Class.forName("oshi.SystemInfo");
         Object systemInfo = systemInfoClass.newInstance();
         Object hardware = systemInfoClass.getMethod("getHardware").invoke(systemInfo);
         Object processor = hardware.getClass().getMethod("getProcessor").invoke(hardware);
         long[] prevTicks = (long[])processor.getClass().getMethod("getSystemCpuLoadTicks").invoke(processor);
         Thread.sleep(1000L);
         double cpuLoad = (Double)processor.getClass().getMethod("getSystemCpuLoadBetweenTicks", long[].class).invoke(processor, prevTicks);
         int availableProcessors = getAvailableProcessors();
         debugLog("CPU usage: " + String.format("%.1f%%", cpuLoad * 100.0) + ", Available processors: " + availableProcessors);
         int threadCount;
         if (cpuLoad < 0.5) {
            threadCount = Math.max(4, availableProcessors);
         } else if (cpuLoad < 0.8) {
            threadCount = Math.max(2, availableProcessors / 2);
         } else {
            threadCount = Math.max(1, availableProcessors / 4);
         }

         threadCount = Math.min(threadCount, availableProcessors);
         debugLog("OSHI determined optimal thread count: " + threadCount);
         return threadCount;
      } catch (Exception e) {
         debugLog("Error using OSHI: " + e.getMessage());
         return -1;
      }
   }

   private static int getAvailableProcessors() {
      return Math.max(1, Runtime.getRuntime().availableProcessors());
   }

   private static int determineOptimalThreadCount() {
      if (isOshiAvailable()) {
         int threadCount = determineOptimalThreadCountWithOshi();
         if (threadCount > 0) {
            return threadCount;
         }
      }

      debugLog("OSHI not available, using fallback thread count calculation");
      int availableProcessors = getAvailableProcessors();
      debugLog("Available processors: " + availableProcessors);
      return Math.min(4, Math.max(1, availableProcessors));
   }

   public Path validateByByteSizeParallel(List<Path> paths, ShaderValidator.ProgressCallback progressCallback) {
      if (paths != null && !paths.isEmpty()) {
         int totalFiles = paths.size();
         AtomicInteger filesScanned = new AtomicInteger(0);
         int threadCount = determineOptimalThreadCount();
         EuphoriaPatcher.log(0, "Using " + threadCount + " threads for parallel validation of " + totalFiles + " files");
         ThreadFactory threadFactory = new ThreadFactory() {
            private final AtomicInteger threadNumber = new AtomicInteger(1);

            @Override
            public Thread newThread(@NotNull Runnable r) {
               Thread t = new Thread(r, String.format("ShaderByteSizeFinder-%03d", this.threadNumber.getAndIncrement()));
               t.setDaemon(true);
               return t;
            }
         };
         ExecutorService executor = Executors.newFixedThreadPool(threadCount, threadFactory);
         CompletionService<Path> completionService = new ExecutorCompletionService<>(executor);

         try {
            for (Path path : paths) {
               completionService.submit(() -> {
                  int currentCount = filesScanned.incrementAndGet();
                  if (currentCount % 5 == 0 && progressCallback != null) {
                     progressCallback.onProgress(currentCount, totalFiles);
                  }

                  return this.validateByByteSize(path, currentCount, totalFiles) ? path : null;
               });
            }

            for (int i = 0; i < totalFiles; i++) {
               try {
                  Future<Path> future = completionService.poll(30L, TimeUnit.SECONDS);
                  if (future != null) {
                     Path result = future.get();
                     if (result != null) {
                        debugLog("Found valid shader: " + result.getFileName());
                        executor.shutdownNow();
                        return result;
                     }
                  }
               } catch (InterruptedException | ExecutionException e) {
                  debugLog("Error during parallel validation: " + e.getMessage());
               }
            }

            debugLog("No valid shader found after checking all " + totalFiles + " files");
            return null;
         } finally {
            executor.shutdownNow();

            try {
               if (!executor.awaitTermination(5L, TimeUnit.SECONDS)) {
                  debugLog("Executor did not terminate cleanly");
               }
            } catch (InterruptedException e) {
               Thread.currentThread().interrupt();
            }
         }
      } else {
         return null;
      }
   }

   public boolean validateByByteSize(Path path, int filesScanned, int totalFiles) {
      try {
         debugLog("Validating shader by byte size (" + filesScanned + "/" + totalFiles + "): " + path.getFileName());
         String baseName = path.getFileName().toString().replace(".zip", "");
         if (ShaderVersionComparator.isTestOrDevVersion(baseName + ".tar")) {
            debugLog("Test/fix version detected in quiet check: " + baseName);
            return false;
         } else {
            boolean result = PatchLibrary.get().matchesBase(path, false);
            debugLog("Byte size verification result for " + path.getFileName() + ": " + result);
            return result;
         }
      } catch (ShaderPatcherException e) {
         debugLog("Cannot validate by byte size: " + e.getMessage());
         return false;
      } catch (Exception e) {
         debugLog("Exception during byte size validation: " + e.getMessage());
         return false;
      }
   }

   public interface ProgressCallback {
      void onProgress(int var1, int var2);
   }
}
