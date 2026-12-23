package dev.rilith.swinginglanterns.util;

import java.util.Set;

public final class BuiltInLanternIds {
   private static final Set<String> LANTERNS = Set.of(
      "hardcore_torches:lit_lantern", "hardcore_torches:unlit_lantern", "hardcore_torches:lit_soul_lantern", "hardcore_torches:unlit_soul_lantern"
   );

   private BuiltInLanternIds() {
   }

   public static boolean isLantern(String id) {
      return id != null && LANTERNS.contains(id);
   }
}
