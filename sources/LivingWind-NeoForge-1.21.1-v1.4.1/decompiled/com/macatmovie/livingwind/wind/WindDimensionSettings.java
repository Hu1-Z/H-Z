package com.macatmovie.livingwind.wind;

import com.macatmovie.livingwind.config.WindConfig;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public final class WindDimensionSettings {
   public static final Map<String, WindDimensionSettings.Mode> BUILTIN_MOD_MODES = Map.of(
      "aether:the_aether",
      WindDimensionSettings.Mode.NORMAL,
      "aether_ii:aether_highlands",
      WindDimensionSettings.Mode.NORMAL,
      "twilightforest:twilight_forest",
      WindDimensionSettings.Mode.NORMAL
   );
   private static volatile List<? extends String> lastEntries;
   private static volatile Map<String, WindDimensionSettings.Mode> lastModes = Map.of();

   private WindDimensionSettings() {
   }

   public static boolean validEntry(Object candidate) {
      if (candidate instanceof String s) {
         int separator = s.lastIndexOf(61);
         if (separator <= 0 || separator == s.length() - 1) {
            return false;
         }

         if (!WindDimensionBlacklist.validId(s.substring(0, separator))) {
            return false;
         }

         try {
            WindDimensionSettings.Mode.valueOf(s.substring(separator + 1).trim().toUpperCase(Locale.ROOT));
            return true;
         } catch (IllegalArgumentException ex) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static Map<String, WindDimensionSettings.Mode> overrides() {
      List<? extends String> entries = (List<? extends String>)WindConfig.DIMENSION_MODES.get();
      if (entries == lastEntries) {
         return lastModes;
      }

      synchronized (WindDimensionSettings.class) {
         if (entries != lastEntries) {
            Map<String, WindDimensionSettings.Mode> parsed = new HashMap<>();

            for (String entry : entries) {
               if (validEntry(entry)) {
                  int split = entry.lastIndexOf(61);
                  parsed.put(
                     entry.substring(0, split).trim().toLowerCase(Locale.ROOT),
                     WindDimensionSettings.Mode.valueOf(entry.substring(split + 1).trim().toUpperCase(Locale.ROOT))
                  );
               }
            }

            lastModes = Map.copyOf(parsed);
            lastEntries = entries;
         }

         return lastModes;
      }
   }

   public static boolean hasExplicitEndRule() {
      if (overrides().containsKey("minecraft:the_end")) {
         return true;
      }

      for (String entry : (List)WindConfig.DIMENSION_BLACKLIST.get()) {
         if ("minecraft:the_end".equalsIgnoreCase(entry.trim())) {
            return true;
         }
      }

      return false;
   }

   public static WindDimensionSettings.Mode mode(ServerLevel level) {
      String id = level.dimension().location().toString();
      WindDimensionSettings.Mode defined = overrides().get(id);
      if (defined != null) {
         return defined;
      }

      for (String ignored : (List)WindConfig.DIMENSION_BLACKLIST.get()) {
         if (id.equals(ignored.trim().toLowerCase(Locale.ROOT))) {
            return WindDimensionSettings.Mode.DISABLED;
         }
      }

      if (level.dimension() == Level.NETHER) {
         return switch ((WindConfig.NetherWindMode)WindConfig.NETHER_WIND_MODE.get()) {
            case DISABLED -> WindDimensionSettings.Mode.DISABLED;
            case REDUCED_GUSTY -> WindDimensionSettings.Mode.REDUCED_GUSTY;
            case NORMAL -> WindDimensionSettings.Mode.NORMAL;
         };
      } else {
         if (level.dimension() != Level.END) {
            return BUILTIN_MOD_MODES.getOrDefault(id, (WindDimensionSettings.Mode)WindConfig.DEFAULT_DIMENSION_MODE.get());
         }

         if (BeyondEndWindCompat.scopedEnd(level)) {
            return WindDimensionSettings.Mode.NORMAL;
         }

         return switch ((WindConfig.EndWindMode)WindConfig.END_WIND_MODE.get()) {
            case DISABLED -> WindDimensionSettings.Mode.DISABLED;
            case VERY_WEAK -> WindDimensionSettings.Mode.VERY_WEAK;
            case NORMAL -> WindDimensionSettings.Mode.NORMAL;
         };
      }
   }

   public static WindDimensionSettings.Mode legacyNetherMode() {
      return switch ((WindConfig.NetherWindMode)WindConfig.NETHER_WIND_MODE.get()) {
         case DISABLED -> WindDimensionSettings.Mode.DISABLED;
         case REDUCED_GUSTY -> WindDimensionSettings.Mode.REDUCED_GUSTY;
         case NORMAL -> WindDimensionSettings.Mode.NORMAL;
      };
   }

   public static WindDimensionSettings.Mode legacyEndMode() {
      return switch ((WindConfig.EndWindMode)WindConfig.END_WIND_MODE.get()) {
         case DISABLED -> WindDimensionSettings.Mode.DISABLED;
         case VERY_WEAK -> WindDimensionSettings.Mode.VERY_WEAK;
         case NORMAL -> WindDimensionSettings.Mode.NORMAL;
      };
   }

   public enum Mode {
      NORMAL,
      REDUCED_GUSTY,
      VERY_WEAK,
      DISABLED;
   }
}
