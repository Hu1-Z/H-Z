package com.macatmovie.livingwind.compat;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class SeasonalWindCompat {
   private static final SeasonalWindCompat.Snapshot NONE = new SeasonalWindCompat.Snapshot(SeasonalWindCompat.Season.NONE, 0.0F, false);
   private static final Map<Level, SeasonalWindCompat.Cached> CACHE = Collections.synchronizedMap(new WeakHashMap<>());
   private static final int REFRESH_TICKS = 40;
   private static boolean discovered;
   private static Method esInstance;
   private static Method esEnabled;
   private static Method esSolarTerm;
   private static Method esTermDays;
   private static Method esDayInTerm;
   private static Method esSnowy;
   private static Method ssGetState;
   private static Method ssGetCycleTicks;
   private static Method ssGetCycleDuration;

   private SeasonalWindCompat() {
   }

   private static synchronized void discover() {
      if (!discovered) {
         discovered = true;

         try {
            Class<?> es = Class.forName("com.teamtea.eclipticseasons.api.EclipticSeasonsApi");
            esInstance = es.getMethod("getInstance");
            esEnabled = es.getMethod("isSeasonEnabled", Level.class);
            esSolarTerm = es.getMethod("getSolarTerm", Level.class);
            esTermDays = es.getMethod("getLastingDaysOfEachTerm", Level.class);
            esDayInTerm = es.getMethod("getDayInTerm", Level.class);
            esSnowy = es.getMethod("isSnowyBlock", Level.class, BlockState.class, BlockPos.class);
         } catch (ReflectiveOperationException | LinkageError ignored) {
            esInstance = null;
         }

         try {
            Class<?> ss = Class.forName("sereneseasons.api.season.SeasonHelper");
            Class<?> state = Class.forName("sereneseasons.api.season.ISeasonState");
            ssGetState = ss.getMethod("getSeasonState", Level.class);
            ssGetCycleTicks = state.getMethod("getSeasonCycleTicks");
            ssGetCycleDuration = state.getMethod("getCycleDuration");
         } catch (ReflectiveOperationException | LinkageError ignored) {
            ssGetState = null;
         }
      }
   }

   public static SeasonalWindCompat.Snapshot snapshot(Level level) {
      if (level == null) {
         return NONE;
      }

      long time = level.getGameTime();
      SeasonalWindCompat.Cached cached = CACHE.get(level);
      if (cached != null && time >= cached.tick() && time - cached.tick() < 40L) {
         return cached.value();
      }

      if (!discovered) {
         discover();
      }

      SeasonalWindCompat.Snapshot read = read(level);
      CACHE.put(level, new SeasonalWindCompat.Cached(time, read));
      return read;
   }

   private static SeasonalWindCompat.Snapshot read(Level level) {
      if (esInstance != null) {
         try {
            Object api = esInstance.invoke(null);
            if (api != null
               && Boolean.TRUE.equals(esEnabled.invoke(api, level))
               && esSolarTerm.invoke(api, level) instanceof Enum<?> term
               && term.ordinal() < 24) {
               int days = Math.max(1, ((Number)esTermDays.invoke(api, level)).intValue());
               int day = Mth.clamp(((Number)esDayInTerm.invoke(api, level)).intValue(), 0, days - 1);
               float year = (term.ordinal() + (day + 0.5F) / days) / 24.0F;
               return new SeasonalWindCompat.Snapshot(SeasonalWindCompat.Season.values()[term.ordinal() / 6], year, true);
            }
         } catch (ReflectiveOperationException | RuntimeException | LinkageError var8) {
         }
      }

      if (ssGetState != null && level.dimension() == Level.OVERWORLD) {
         try {
            Object state = ssGetState.invoke(null, level);
            if (state != null) {
               int duration = ((Number)ssGetCycleDuration.invoke(state)).intValue();
               int ticks = ((Number)ssGetCycleTicks.invoke(state)).intValue();
               if (duration > 0) {
                  float year = (float)Math.floorMod(ticks, duration) / duration;
                  return new SeasonalWindCompat.Snapshot(SeasonalWindCompat.Season.values()[Math.min(3, (int)(year * 4.0F))], year, false);
               }
            }
         } catch (ReflectiveOperationException | RuntimeException | LinkageError var7) {
         }
      }

      return NONE;
   }

   public static boolean snowCoveredAt(Level level, BlockState state, BlockPos pos) {
      if (esSnowy == null) {
         return false;
      }

      try {
         Object api = esInstance.invoke(null);
         return api != null && Boolean.TRUE.equals(esSnowy.invoke(api, level, state, pos));
      } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
         return false;
      }
   }

   private static float seasonalValue(SeasonalWindCompat.Snapshot state, float spring, float summer, float autumn, float winter) {
      if (!state.active()) {
         return 1.0F;
      }

      float phase = state.progress() * 4.0F - 0.5F;
      int i = Mth.floor(phase);
      float t = phase - i;
      t = t * t * (3.0F - 2.0F * t);

      float before = switch (Math.floorMod(i, 4)) {
         case 0 -> spring;
         case 1 -> summer;
         case 2 -> autumn;
         default -> winter;
      };

      float after = switch (Math.floorMod(i + 1, 4)) {
         case 0 -> spring;
         case 1 -> summer;
         case 2 -> autumn;
         default -> winter;
      };
      return Mth.lerp(t, before, after);
   }

   private static float intensity(float natural, double userIntensity) {
      return Mth.clamp((float)(1.0 + (natural - 1.0F) * userIntensity), 0.2F, 3.0F);
   }

   public static float backgroundMultiplier(SeasonalWindCompat.Snapshot s, double intensity) {
      return intensity(seasonalValue(s, 1.12F, 0.8F, 1.38F, 1.1F), intensity);
   }

   public static float gustFrequencyMultiplier(SeasonalWindCompat.Snapshot s, double intensity) {
      return intensity(seasonalValue(s, 1.27F, 0.78F, 1.6F, 1.27F), intensity);
   }

   public static float gustIntensityMultiplier(SeasonalWindCompat.Snapshot s, double intensity) {
      return intensity(seasonalValue(s, 1.12F, 0.88F, 1.25F, 1.23F), intensity);
   }

   public static float particleMultiplier(SeasonalWindCompat.Snapshot s, String kind, double userIntensity) {
      if (!s.active()) {
         return 1.0F;
      }

      float natural = switch (kind) {
         case "canopy" -> seasonalValue(s, 0.85F, 0.6F, 2.0F, 0.27F);
         case "petal" -> seasonalValue(s, 1.85F, 1.1F, 0.54F, 0.18F);
         case "grass" -> seasonalValue(s, 1.35F, 1.45F, 0.9F, 0.26F);
         case "snow" -> seasonalValue(s, 0.55F, 0.2F, 0.75F, 2.65F);
         default -> 1.0F;
      };
      if (s.ecliptic() && "canopy".equals(kind) && natural > 1.0F) {
         natural = 1.0F + (natural - 1.0F) * 0.68F;
      }

      return intensity(natural, userIntensity);
   }

   private record Cached(long tick, SeasonalWindCompat.Snapshot value) {
   }

   public enum Season {
      SPRING,
      SUMMER,
      AUTUMN,
      WINTER,
      NONE;
   }

   public record Snapshot(SeasonalWindCompat.Season season, float progress, boolean ecliptic) {
      public boolean active() {
         return this.season != SeasonalWindCompat.Season.NONE;
      }
   }
}
