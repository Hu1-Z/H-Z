package com.euphoriapatches.euphoria_patcher.integration.seasons;

import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.ReflectionUtils;
import com.euphoriapatches.euphoria_patcher.util.mod.ModChecker;
import com.euphoriapatches.euphoria_patcher.util.mod.ModLoaderSpecifics;
import java.lang.reflect.Method;

public final class SereneSeasonsHelper {
   private static boolean initialized = false;
   private static boolean modPresent = false;
   private static boolean methodsBound = false;
   private static boolean available = false;
   private static Class<?> seasonHelperClass;
   private static Method GET_SEASON_STATE;
   private static Method GET_SEASON;
   private static Method GET_SUB_SEASON;
   private static Method GET_SEASON_CYCLE_TICKS;
   private static Method GET_SEASON_DURATION;
   private static final long STATE_CACHE_NANOS = 50000000L;
   private static Object cachedState;
   private static long cachedAtNanos = Long.MIN_VALUE;

   private SereneSeasonsHelper() {
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[SereneSeasonsHelper] " + message);
   }

   private static void init() {
      if (!initialized) {
         initialized = true;
         if (ModChecker.isModPresent(ModChecker.ModNames.SERENE_SEASONS)) {
            try {
               seasonHelperClass = Class.forName("sereneseasons.api.season.SeasonHelper");
               modPresent = true;
            } catch (Exception e) {
               debugLog("Failed to load Serene Seasons' SeasonHelper class: " + e.getMessage());
            }
         }
      }
   }

   private static boolean bindMethods(Object level) {
      if (methodsBound) {
         return available;
      }

      methodsBound = true;

      try {
         GET_SEASON_STATE = ReflectionUtils.findMethodForInstance(seasonHelperClass, "getSeasonState", level);
         Class<?> seasonStateClass = GET_SEASON_STATE.getReturnType();
         GET_SEASON = seasonStateClass.getMethod("getSeason");
         GET_SUB_SEASON = seasonStateClass.getMethod("getSubSeason");
         GET_SEASON_CYCLE_TICKS = seasonStateClass.getMethod("getSeasonCycleTicks");
         GET_SEASON_DURATION = seasonStateClass.getMethod("getSeasonDuration");
         available = true;
         debugLog("Bound to Serene Seasons' SeasonHelper API");
      } catch (Exception e) {
         available = false;
         debugLog("Failed to bind to Serene Seasons: " + e.getMessage());
      }

      return available;
   }

   private static Object getSeasonState() {
      long now = System.nanoTime();
      if (cachedAtNanos != Long.MIN_VALUE && now - cachedAtNanos < 50000000L) {
         return cachedState;
      }

      init();
      Object state = null;
      if (modPresent) {
         Object level = ModLoaderSpecifics.getLevelStatic();
         if (level != null && bindMethods(level)) {
            try {
               state = GET_SEASON_STATE.invoke(null, level);
            } catch (Exception e) {
               debugLog("Failed to get season state: " + e.getMessage());
            }
         }
      }

      cachedState = state;
      cachedAtNanos = now;
      return state;
   }

   private static int ordinalOf(Method method, Object state) {
      try {
         return ((Enum)method.invoke(state)).ordinal();
      } catch (Exception e) {
         debugLog("Failed to invoke " + method.getName() + ": " + e.getMessage());
         return 0;
      }
   }

   private static int intOf(Method method, Object state) {
      try {
         return (Integer)method.invoke(state);
      } catch (Exception e) {
         debugLog("Failed to invoke " + method.getName() + ": " + e.getMessage());
         return 0;
      }
   }

   public static int getSeasonOrdinal() {
      Object state = getSeasonState();
      return state == null ? 0 : ordinalOf(GET_SEASON, state);
   }

   public static int getSubSeasonOrdinal() {
      Object state = getSeasonState();
      return state == null ? 0 : ordinalOf(GET_SUB_SEASON, state);
   }

   public static int getSeasonCycleTicks() {
      Object state = getSeasonState();
      return state == null ? 0 : intOf(GET_SEASON_CYCLE_TICKS, state);
   }

   public static int getSeasonDuration() {
      Object state = getSeasonState();
      return state == null ? 0 : intOf(GET_SEASON_DURATION, state);
   }

   public static int getTotalSeasonDuration() {
      return getSeasonDuration() * 4;
   }
}
