package com.euphoriapatches.euphoria_patcher.integration.seasons;

import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.ReflectionUtils;
import com.euphoriapatches.euphoria_patcher.util.mod.ModChecker;
import com.euphoriapatches.euphoria_patcher.util.mod.ModLoaderSpecifics;
import java.lang.reflect.Method;

public final class EclipticSeasonsHelper {
   private static final int TICKS_PER_DAY = 24000;
   private static boolean initialized = false;
   private static boolean modPresent = false;
   private static boolean methodsBound = false;
   private static boolean available = false;
   private static Class<?> apiClass;
   private static Object api;
   private static Method IS_SEASON_ENABLED;
   private static Method GET_SEASON;
   private static Method GET_SUB_SEASON;
   private static Method GET_SOLAR_TERM;
   private static Method GET_DAY_IN_TERM;
   private static Method GET_LASTING_DAYS_OF_EACH_TERM;
   private static Method GET_DAY_LENGTH;
   private static Method GET_CLOCK_TIME;
   private static final long STATE_CACHE_NANOS = 50000000L;
   private static long cachedAtNanos = Long.MIN_VALUE;
   private static int cachedSeasonOrdinal;
   private static int cachedSubSeasonOrdinal;
   private static int cachedSeasonCycleTicks;
   private static int cachedSeasonDuration;
   private static int cachedTotalSeasonDuration;

   private EclipticSeasonsHelper() {
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[EclipticSeasonsHelper] " + message);
   }

   private static void init() {
      if (!initialized) {
         initialized = true;
         if (ModChecker.isModPresent(ModChecker.ModNames.ECLIPTIC_SEASONS)) {
            try {
               apiClass = Class.forName("com.teamtea.eclipticseasons.api.EclipticSeasonsApi");
               api = apiClass.getMethod("getInstance").invoke(null);
               modPresent = true;
            } catch (Exception e) {
               debugLog("Failed to bind to Ecliptic Seasons' API: " + e.getMessage());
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
         IS_SEASON_ENABLED = ReflectionUtils.findMethodForInstance(apiClass, "isSeasonEnabled", level);
         GET_SEASON = ReflectionUtils.findMethodForInstance(apiClass, "getSeason", level);
         GET_SUB_SEASON = ReflectionUtils.findMethodForInstance(apiClass, "getSubSeason", level);
         GET_SOLAR_TERM = ReflectionUtils.findMethodForInstance(apiClass, "getSolarTerm", level);
         GET_DAY_IN_TERM = ReflectionUtils.findMethodForInstance(apiClass, "getDayInTerm", level);
         GET_LASTING_DAYS_OF_EACH_TERM = ReflectionUtils.findMethodForInstance(apiClass, "getLastingDaysOfEachTerm", level);
         available = true;
         debugLog("Bound to Ecliptic Seasons' API");
         bindSmoothTimeSource(level);
      } catch (Exception e) {
         available = false;
         debugLog("Failed to bind to Ecliptic Seasons: " + e.getMessage());
      }

      return available;
   }

   private static void bindSmoothTimeSource(Object level) {
      try {
         Class<?> eclipticUtilClass = Class.forName("com.teamtea.eclipticseasons.api.util.EclipticUtil");
         GET_DAY_LENGTH = ReflectionUtils.findMethodForInstance(eclipticUtilClass, "getDayLengthInMinecraft", level);
      } catch (Exception e) {
         GET_DAY_LENGTH = null;
         debugLog("No variable day-length source, using fixed 24000 ticks/day: " + e.getMessage());
      }

      try {
         GET_CLOCK_TIME = ReflectionUtils.tryMethods(level.getClass(), "getDefaultClockTime", "getDayTime", "m_46468_", "method_8532");
      } catch (Exception e) {
         GET_CLOCK_TIME = null;
         debugLog("No clock-time source found, falling back to once-per-day updates: " + e.getMessage());
      }
   }

   private static void refresh() {
      long now = System.nanoTime();
      if (cachedAtNanos == Long.MIN_VALUE || now - cachedAtNanos >= 50000000L) {
         cachedAtNanos = now;
         init();
         cachedSeasonOrdinal = 0;
         cachedSubSeasonOrdinal = 0;
         cachedSeasonCycleTicks = 0;
         cachedSeasonDuration = 0;
         cachedTotalSeasonDuration = 0;
         if (modPresent) {
            Object level = ModLoaderSpecifics.getLevelStatic();
            if (level != null) {
               if (bindMethods(level)) {
                  try {
                     boolean enabled = (Boolean)IS_SEASON_ENABLED.invoke(api, level);
                     if (!enabled) {
                        return;
                     }

                     int lastingDays = (Integer)GET_LASTING_DAYS_OF_EACH_TERM.invoke(api, level);
                     if (lastingDays <= 0) {
                        return;
                     }

                     Object solarTerm = GET_SOLAR_TERM.invoke(api, level);
                     int termOrdinal = ((Enum)solarTerm).ordinal();
                     if (termOrdinal >= 24) {
                        return;
                     }

                     int dayInTerm = (Integer)GET_DAY_IN_TERM.invoke(api, level);
                     int dayOfYear = termOrdinal * lastingDays + dayInTerm;
                     Object season = GET_SEASON.invoke(api, level);
                     Object subSeason = GET_SUB_SEASON.invoke(api, level);
                     int ticksPerDay = resolveTicksPerDay(level);
                     int ticksIntoToday = resolveTicksIntoToday(level, ticksPerDay);
                     cachedSeasonOrdinal = ((Enum)season).ordinal();
                     cachedSubSeasonOrdinal = ((Enum)subSeason).ordinal();
                     cachedSeasonCycleTicks = dayOfYear * ticksPerDay + ticksIntoToday;
                     cachedSeasonDuration = lastingDays * 6 * ticksPerDay;
                     cachedTotalSeasonDuration = lastingDays * 24 * ticksPerDay;
                  } catch (Exception e) {
                     debugLog("Failed to read season state: " + e.getMessage());
                  }
               }
            }
         }
      }
   }

   private static int resolveTicksPerDay(Object level) {
      if (GET_DAY_LENGTH == null) {
         return 24000;
      }

      try {
         long dayLength = numberOf(GET_DAY_LENGTH.invoke(null, level));
         return dayLength > 0L ? (int)dayLength : 24000;
      } catch (Exception e) {
         return 24000;
      }
   }

   private static int resolveTicksIntoToday(Object level, int ticksPerDay) {
      if (GET_CLOCK_TIME == null) {
         return 0;
      }

      try {
         long clockTime = numberOf(GET_CLOCK_TIME.invoke(level));
         return (int)((clockTime % ticksPerDay + ticksPerDay) % ticksPerDay);
      } catch (Exception e) {
         return 0;
      }
   }

   private static long numberOf(Object result) {
      if (result instanceof Number) {
         return ((Number)result).longValue();
      } else {
         throw new ClassCastException("Expected a Number, got " + (result == null ? "null" : result.getClass().getName()));
      }
   }

   public static int getSeasonOrdinal() {
      refresh();
      return cachedSeasonOrdinal;
   }

   public static int getSubSeasonOrdinal() {
      refresh();
      return cachedSubSeasonOrdinal;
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
