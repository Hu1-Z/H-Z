package com.euphoriapatches.euphoria_patcher.integration.iris;

import com.euphoriapatches.euphoria_patcher.config.ConfigHandler;
import com.euphoriapatches.euphoria_patcher.integration.DefineHelper;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.ReflectionUtils;
import com.euphoriapatches.euphoria_patcher.util.mod.ModChecker;
import com.euphoriapatches.euphoria_patcher.util.mod.ModLoaderSpecifics;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

public final class EuphoriaShaderPackCache {
   private static final Object LOCK = new Object();
   private static final int MAX_CACHE_LIMIT = 10;
   private static volatile boolean initialised = false;
   private static volatile boolean currentPackIsEuphoria = false;
   private static Object capturedRoot;
   private static Object capturedChangedConfigs;
   private static boolean capturedIsZip;
   private static Class<?> capturedPackClass;
   private static int generation = 0;
   private static final Map<String, Object> packsByDimension = new LinkedHashMap<String, Object>(8, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<String, Object> eldest) {
         return this.size() > EuphoriaShaderPackCache.cacheLimit();
      }
   };
   private static volatile boolean rebuildInProgress = false;

   private EuphoriaShaderPackCache() {
   }

   private static int cacheLimit() {
      return Math.max(1, Math.min(10, ConfigHandler.extraDimensionShaderCacheSize + 1));
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[EuphoriaShaderPackCache] " + message);
   }

   public static void onGenuineShaderPackBuilt(Object root, Object changedConfigs, boolean isZip, Object builtPack) {
      if (!rebuildInProgress) {
         if (builtPack != null) {
            boolean isEuphoria = DefineHelper.currentShaderpackIsEuphoria;
            String dimension = safeCurrentDimension();
            synchronized (LOCK) {
               generation++;
               packsByDimension.clear();
               currentPackIsEuphoria = isEuphoria;
               capturedRoot = root;
               capturedChangedConfigs = copyMap(changedConfigs);
               capturedIsZip = isZip;
               capturedPackClass = builtPack.getClass();
               if (isEuphoria && dimension != null) {
                  cachePut(dimension, builtPack);
               }

               initialised = capturedRoot != null;
            }

            debugLog(
               "Captured genuine ShaderPack build (gen "
                  + generation
                  + ", dimension "
                  + dimension
                  + ", zip "
                  + isZip
                  + ", pack "
                  + capturedPackClass.getName()
                  + ", euphoria "
                  + isEuphoria
                  + ")"
            );
            DimensionShaderRefresh.onGenuineReload(dimension);
         }
      }
   }

   public static boolean isInitialised() {
      return initialised;
   }

   public static EuphoriaShaderPackCache.SwapResult swapToDimension(String dimension) {
      if (dimension == null) {
         return EuphoriaShaderPackCache.SwapResult.SKIPPED;
      }

      synchronized (LOCK) {
         if (!currentPackIsEuphoria) {
            return EuphoriaShaderPackCache.SwapResult.SKIPPED;
         }

         if (irisMainClass() == null) {
            return EuphoriaShaderPackCache.SwapResult.FALLBACK;
         }

         Object currentPack = getCurrentPack();
         if (currentPack == null) {
            return EuphoriaShaderPackCache.SwapResult.SKIPPED;
         }

         if (!initialised) {
            return EuphoriaShaderPackCache.SwapResult.FALLBACK;
         }

         Object cached = cacheGet(dimension);
         if (cached != null) {
            if (cached == currentPack) {
               return EuphoriaShaderPackCache.SwapResult.DONE;
            }

            if (!setCurrentPack(cached)) {
               return EuphoriaShaderPackCache.SwapResult.FALLBACK;
            }

            debugLog(
               "Swapped to cached ShaderPack for '" + dimension + "' (gen " + generation + ", cache " + packsByDimension.size() + "/" + cacheLimit() + ")"
            );
            logCachedDimensions();
            return EuphoriaShaderPackCache.SwapResult.DONE;
         } else {
            Object built = buildPack();
            if (built == null) {
               return EuphoriaShaderPackCache.SwapResult.FALLBACK;
            }

            cachePut(dimension, built);
            if (!setCurrentPack(built)) {
               return EuphoriaShaderPackCache.SwapResult.FALLBACK;
            }

            debugLog("Built + swapped ShaderPack for '" + dimension + "' (gen " + generation + ", cache " + packsByDimension.size() + "/" + cacheLimit() + ")");
            logCachedDimensions();
            return EuphoriaShaderPackCache.SwapResult.DONE;
         }
      }
   }

   private static void logCachedDimensions() {
      debugLog("Cached dimensions: " + (packsByDimension.isEmpty() ? "none" : String.join(", ", packsByDimension.keySet())));
   }

   private static Object cacheGet(String dimension) {
      return packsByDimension.get(dimension);
   }

   private static void cachePut(String dimension, Object pack) {
      if (DefineHelper.currentShaderpackFirstLoaded) {
         debugLog("Not caching '" + dimension + "' - built during the first-load window");
      } else {
         packsByDimension.put(dimension, pack);
      }
   }

   private static Object buildPack() {
      try {
         Constructor<?> ctor = packConstructor();
         if (ctor == null) {
            return null;
         }

         Object defines = standardEnvironmentDefines();
         if (defines == null) {
            return null;
         }

         Object configs = copyMap(capturedChangedConfigs);
         rebuildInProgress = true;
         long startNanos = System.nanoTime();

         try {
            Object pack = ctor.getParameterCount() == 4
               ? ctor.newInstance(capturedRoot, configs, defines, capturedIsZip)
               : ctor.newInstance(capturedRoot, configs, defines);
            debugLog("Rebuilt ShaderPack in " + (System.nanoTime() - startNanos) / 1000000L + " ms");
            return pack;
         } finally {
            rebuildInProgress = false;
         }
      } catch (Throwable t) {
         debugLog("ShaderPack rebuild failed: " + t);
         return null;
      }
   }

   public static void destroyPipeline() {
      ReflectionUtils.invokeMethod(pipelineManager(), "destroyPipeline");
   }

   public static boolean forcePipelineRebuild() {
      Object pm = pipelineManager();
      Object dimension = ReflectionUtils.invokeMethod(irisMainClass(), "getCurrentDimension");
      if (pm != null && dimension != null) {
         ReflectionUtils.invokeMethod(pm, "destroyPipeline");
         ReflectionUtils.invokeMethod(pm, "preparePipeline", new Class[]{dimension.getClass()}, dimension);
         return true;
      } else {
         return false;
      }
   }

   private static Class<?> irisMainClass() {
      return ModChecker.findIrisClass();
   }

   private static Object pipelineManager() {
      return ReflectionUtils.invokeMethod(irisMainClass(), "getPipelineManager");
   }

   private static Object getCurrentPack() {
      return ReflectionUtils.getFieldValue(irisMainClass(), "currentPack");
   }

   private static boolean setCurrentPack(Object pack) {
      return ReflectionUtils.setFieldValue(irisMainClass(), "currentPack", pack);
   }

   private static Object standardEnvironmentDefines() {
      Class<?> macros = ReflectionUtils.firstClass("net.irisshaders.iris.gl.shader.StandardMacros", "net.coderbot.iris.gl.shader.StandardMacros");
      return ReflectionUtils.invokeMethod(macros, "createStandardEnvironmentDefines");
   }

   private static Constructor<?> packConstructor() {
      if (capturedPackClass == null) {
         return null;
      }

      for (Constructor<?> ctor : capturedPackClass.getDeclaredConstructors()) {
         Class<?>[] params = ctor.getParameterTypes();
         if (params.length >= 3 && Map.class.isAssignableFrom(params[1])) {
            ctor.setAccessible(true);
            return ctor;
         }
      }

      debugLog("No (Path, Map, ImmutableList[, boolean]) constructor on " + capturedPackClass.getName());
      return null;
   }

   private static Object copyMap(Object map) {
      return map instanceof Map ? new HashMap((Map)map) : new HashMap();
   }

   private static String safeCurrentDimension() {
      try {
         return ModLoaderSpecifics.getCurrentDimensionStatic();
      } catch (Throwable t) {
         return null;
      }
   }

   public enum SwapResult {
      DONE,
      SKIPPED,
      FALLBACK;
   }
}
