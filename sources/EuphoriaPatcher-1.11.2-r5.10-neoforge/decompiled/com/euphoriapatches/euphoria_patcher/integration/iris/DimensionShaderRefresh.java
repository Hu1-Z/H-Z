package com.euphoriapatches.euphoria_patcher.integration.iris;

import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.mod.ModLoaderSpecifics;

public final class DimensionShaderRefresh {
   private static final long FAST_PATH_ALIVE_MS = 3000L;
   private static final Object LOCK = new Object();
   private static volatile String lastHandledDim = null;
   private static volatile Object lastLevel = null;
   private static volatile long fastPathHeartbeat = 0L;
   private static volatile String pendingSetLevelDim = null;
   private static volatile boolean fallbackScheduled = false;

   private DimensionShaderRefresh() {
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[DimensionShaderRefresh] " + message);
   }

   public static void beforePreparePipeline() {
      fastPathHeartbeat = System.currentTimeMillis();

      try {
         Object level = ModLoaderSpecifics.getLevelStatic();
         if (level == lastLevel) {
            return;
         }

         lastLevel = level;
         if (level == null) {
            return;
         }

         String dim = safeDimension();
         if (dim == null) {
            return;
         }

         if (dim.equals(lastHandledDim)) {
            return;
         }

         applySwap(dim, true);
      } catch (Throwable t) {
         debugLog("beforePreparePipeline error: " + t);
      }
   }

   public static void processPending() {
      String pending = pendingSetLevelDim;
      if (pending != null) {
         boolean fastPathAlive = System.currentTimeMillis() - fastPathHeartbeat < 3000L;
         if (fastPathAlive && pending.equals(lastHandledDim)) {
            pendingSetLevelDim = null;
            fallbackScheduled = false;
         } else {
            pendingSetLevelDim = null;
            String dim = safeDimension();
            if (dim != null && !dim.equals(lastHandledDim)) {
               debugLog("Fast path did not cover dimension change; handling on tick");
               applySwap(dim, false);
            }
         }
      }
   }

   public static void onSetLevelReturn() {
      try {
         String dim = safeDimension();
         if (dim == null) {
            return;
         }

         if (lastHandledDim == null) {
            lastHandledDim = dim;
            return;
         }

         if (!dim.equals(lastHandledDim)) {
            pendingSetLevelDim = dim;
         }
      } catch (Throwable t) {
         debugLog("onSetLevelReturn error: " + t);
      }
   }

   public static void onGenuineReload(String dimensionAtReload) {
      lastHandledDim = dimensionAtReload;
      lastLevel = null;
      pendingSetLevelDim = null;
      fallbackScheduled = false;
      debugLog("Observed genuine reload; baseline dimension = " + dimensionAtReload);
   }

   private static void applySwap(String dim, boolean fastPath) {
      synchronized (LOCK) {
         if (!dim.equals(lastHandledDim)) {
            EuphoriaShaderPackCache.SwapResult result = EuphoriaShaderPackCache.swapToDimension(dim);
            switch (result) {
               case DONE:
                  if (fastPath) {
                     EuphoriaShaderPackCache.destroyPipeline();
                  } else {
                     EuphoriaShaderPackCache.forcePipelineRebuild();
                  }

                  lastHandledDim = dim;
                  fallbackScheduled = false;
                  debugLog("Refreshed dimension define -> " + dim + (fastPath ? " (fast path)" : " (tick)"));
                  break;
               case SKIPPED:
                  lastHandledDim = dim;
                  break;
               case FALLBACK:
               default:
                  lastHandledDim = dim;
                  if (!fallbackScheduled) {
                     fallbackScheduled = true;
                     debugLog("Lean dimension swap unavailable - falling back to full Iris reload");
                     IrisReloadManager.findAndScheduleReload();
                  }
            }
         }
      }
   }

   private static String safeDimension() {
      try {
         return ModLoaderSpecifics.getCurrentDimensionStatic();
      } catch (Throwable t) {
         return null;
      }
   }
}
