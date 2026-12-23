package com.railwayteam.railways.neoforge.datagen;

import java.util.Map;

public class CompatLootTableProvider {
   private static final Map<String, String> COMPAT_MODS = Map.ofEntries(
      Map.entry("biomesoplenty", "biomesoplenty"),
      Map.entry("blue_skies", "blue_skies"),
      Map.entry("byg", "byg"),
      Map.entry("create_dd", "create_dd"),
      Map.entry("hexcasting", "hexcasting"),
      Map.entry("natures_spirit", "natures_spirit"),
      Map.entry("quark", "quark"),
      Map.entry("tfc", "tfc"),
      Map.entry("twilightforest", "twilightforest")
   );

   public static String getCompatModForTrackName(String trackName) {
      for (String modPrefix : COMPAT_MODS.keySet()) {
         if (trackName.startsWith(modPrefix + "_")) {
            return COMPAT_MODS.get(modPrefix);
         }
      }

      return null;
   }
}
