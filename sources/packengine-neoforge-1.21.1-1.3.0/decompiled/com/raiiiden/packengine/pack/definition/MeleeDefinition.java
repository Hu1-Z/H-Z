package com.raiiiden.packengine.pack.definition;

import java.util.List;

public record MeleeDefinition(List<String> combo, int comboWindow, int maxTargets, int durability, int durabilityPerHit, MeleeDefinition.Charge charge) {
   public static final String CHARGE = "attack_charge";
   public static final String HEAVY = "attack_heavy";

   public static boolean isReservedName(String name) {
      return name.equals("attack") || name.equals("attack_charge") || name.equals("attack_heavy") || name.matches("attack_[0-9]+");
   }

   public static String stepName(int index) {
      return index == 0 ? "attack" : "attack_" + (index + 1);
   }

   public record Charge(int minTicks, int maxTicks, float maxMultiplier) {
      public float multiplier(int held) {
         if (this.maxTicks <= this.minTicks) {
            return this.maxMultiplier;
         }

         float progress = Math.min(1.0F, Math.max(0.0F, (float)(held - this.minTicks) / (this.maxTicks - this.minTicks)));
         return 1.0F + (this.maxMultiplier - 1.0F) * progress;
      }
   }
}
