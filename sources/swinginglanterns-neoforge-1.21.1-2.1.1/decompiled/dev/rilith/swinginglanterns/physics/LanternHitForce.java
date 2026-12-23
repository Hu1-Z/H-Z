package dev.rilith.swinginglanterns.physics;

public final class LanternHitForce {
   public static final int MAX_KNOCKBACK_LEVEL = 5;

   private LanternHitForce() {
   }

   public static float knockbackScale(int level, float perLevel) {
      if (Float.isFinite(perLevel) && !(perLevel <= 0.0F) && level > 0) {
         int effective = Math.min(level, 5);
         return 1.0F + perLevel * effective;
      } else {
         return 1.0F;
      }
   }
}
