package com.euphoriapatches.euphoria_patcher.integration.seasons;

import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.ReflectionUtils;
import com.euphoriapatches.euphoria_patcher.util.mod.ModChecker;
import com.euphoriapatches.euphoria_patcher.util.mod.ModLoaderSpecifics;
import java.lang.reflect.Method;

public final class FabricSeasonsHelper {
   private static boolean initialized = false;
   private static boolean modPresent = false;
   private static boolean methodsBound = false;
   private static boolean available = false;
   private static Class<?> fabricSeasonsClass;
   private static Object config;
   private static Method GET_CURRENT_SEASON;
   private static Method GET_TIME_TO_NEXT_SEASON;
   private static Method GET_SPRING_LENGTH;
   private static Method GET_SUMMER_LENGTH;
   private static Method GET_FALL_LENGTH;
   private static Method GET_WINTER_LENGTH;
   private static final long STATE_CACHE_NANOS = 50000000L;
   private static long cachedAtNanos = Long.MIN_VALUE;
   private static int cachedSeasonOrdinal;
   private static int cachedSeasonCycleTicks;
   private static int cachedSeasonDuration;
   private static int cachedTotalSeasonDuration;

   private FabricSeasonsHelper() {
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[FabricSeasonsHelper] " + message);
   }

   private static void init() {
      if (!initialized) {
         initialized = true;
         if (ModChecker.isModPresent(ModChecker.ModNames.FABRIC_SEASONS)) {
            try {
               fabricSeasonsClass = Class.forName("io.github.lucaargolo.seasons.FabricSeasons");
               config = fabricSeasonsClass.getField("CONFIG").get(null);
               Class<?> configClass = config.getClass();
               GET_SPRING_LENGTH = configClass.getMethod("getSpringLength");
               GET_SUMMER_LENGTH = configClass.getMethod("getSummerLength");
               GET_FALL_LENGTH = configClass.getMethod("getFallLength");
               GET_WINTER_LENGTH = configClass.getMethod("getWinterLength");
               modPresent = true;
            } catch (Exception e) {
               debugLog("Failed to bind to Fabric Seasons' config: " + e.getMessage());
            }
         }
      }
   }

   private static boolean bindLevelMethods(Object level) {
      if (methodsBound) {
         return available;
      }

      methodsBound = true;

      try {
         GET_CURRENT_SEASON = ReflectionUtils.findMethodForInstance(fabricSeasonsClass, "getCurrentSeason", level);
         GET_TIME_TO_NEXT_SEASON = ReflectionUtils.findMethodForInstance(fabricSeasonsClass, "getTimeToNextSeason", level);
         available = true;
         debugLog("Bound to Fabric Seasons' API");
      } catch (Exception e) {
         available = false;
         debugLog("Failed to bind to Fabric Seasons: " + e.getMessage());
      }

      return available;
   }

   private static void refresh() {
      long now = System.nanoTime();
      if (cachedAtNanos == Long.MIN_VALUE || now - cachedAtNanos >= 50000000L) {
         cachedAtNanos = now;
         init();
         cachedSeasonOrdinal = 0;
         cachedSeasonCycleTicks = 0;
         cachedSeasonDuration = 0;
         cachedTotalSeasonDuration = 0;
         if (modPresent) {
            Object level = ModLoaderSpecifics.getLevelStatic();
            if (level != null) {
               if (bindLevelMethods(level)) {
                  try {
                     long[] lengths = new long[]{
                        invokeAsLong(GET_SPRING_LENGTH, config),
                        invokeAsLong(GET_SUMMER_LENGTH, config),
                        invokeAsLong(GET_FALL_LENGTH, config),
                        invokeAsLong(GET_WINTER_LENGTH, config)
                     };
                     Object season = GET_CURRENT_SEASON.invoke(null, level);
                     int ordinal = ((Enum)season).ordinal();
                     long currentLength = lengths[ordinal];
                     long timeToNext = invokeAsLong(GET_TIME_TO_NEXT_SEASON, null, level);
                     long elapsedInCurrent;
                     if (timeToNext != Long.MAX_VALUE && currentLength > 0L) {
                        elapsedInCurrent = currentLength - timeToNext;
                     } else {
                        elapsedInCurrent = currentLength > 0L ? currentLength / 2L : 0L;
                     }

                     long ticksBeforeCurrentSeason = 0L;

                     for (int i = 0; i < ordinal; i++) {
                        ticksBeforeCurrentSeason += lengths[i];
                     }

                     cachedSeasonOrdinal = ordinal;
                     cachedSeasonCycleTicks = (int)(ticksBeforeCurrentSeason + elapsedInCurrent);
                     cachedSeasonDuration = (int)currentLength;
                     cachedTotalSeasonDuration = (int)(lengths[0] + lengths[1] + lengths[2] + lengths[3]);
                  } catch (Exception e) {
                     debugLog("Failed to read season state: " + e.getMessage());
                  }
               }
            }
         }
      }
   }

   private static long invokeAsLong(Method method, Object receiver, Object... args) throws Exception {
      Object result = method.invoke(receiver, args);
      if (result instanceof Number) {
         return ((Number)result).longValue();
      } else {
         throw new ClassCastException("Unexpected return type from " + method.getName() + ": " + (result == null ? "null" : result.getClass().getName()));
      }
   }

   public static int getSeasonOrdinal() {
      refresh();
      return cachedSeasonOrdinal;
   }

   public static int getSeasonCycleTicks() {
      refresh();
      return cachedSeasonCycleTicks;
   }

   public static int getSeasonDuration() {
      refresh();
      return cachedSeasonDuration;
   }

   public static int getTotalSeasonDuration() {
      refresh();
      return cachedTotalSeasonDuration;
   }
}
