package com.raiiiden.packengine.compat.legendarysurvivaloverhaul;

import java.util.Locale;

enum LsoBodyPart {
   HEAD,
   CHEST,
   LEFT_ARM,
   RIGHT_ARM,
   LEFT_LEG,
   RIGHT_LEG,
   LEFT_FOOT,
   RIGHT_FOOT;

   static LsoBodyPart fromJsonName(String name) {
      try {
         return valueOf(name.toUpperCase(Locale.ROOT));
      } catch (IllegalArgumentException e) {
         throw new IllegalArgumentException(
            "unknown body part \"" + name + "\"; valid values: head, chest, left_arm, right_arm, left_leg, right_leg, left_foot, right_foot, all"
         );
      }
   }
}
