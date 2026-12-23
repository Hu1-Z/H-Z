package com.corosus.zombieawareness;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

public enum EnumSenseType {
   SCENT_BLOOD,
   SOUND,
   WAYPOINT;

   private static final Map<Integer, EnumSenseType> lookup = new HashMap<>();

   public static EnumSenseType get(int intValue) {
      return lookup.get(intValue);
   }

   static {
      for (EnumSenseType e : EnumSet.allOf(EnumSenseType.class)) {
         lookup.put(e.ordinal(), e);
      }
   }
}
