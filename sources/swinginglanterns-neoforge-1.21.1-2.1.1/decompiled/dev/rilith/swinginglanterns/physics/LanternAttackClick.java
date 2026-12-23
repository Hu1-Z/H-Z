package dev.rilith.swinginglanterns.physics;

public final class LanternAttackClick {
   private static final long CLAIM_WINDOW_MS = 300L;
   public static final double MAX_REACH = 5.0;
   private static long clickMs = Long.MIN_VALUE;
   private static int knockbackLevel = 0;
   private static boolean claimed = false;

   private LanternAttackClick() {
   }

   private static long now() {
      return System.nanoTime() / 1000000L;
   }

   public static synchronized void record(int attackerKnockbackLevel) {
      clickMs = now();
      knockbackLevel = Math.max(0, attackerKnockbackLevel);
      claimed = false;
   }

   public static synchronized boolean pending() {
      return !claimed && clickMs != Long.MIN_VALUE && now() - clickMs <= 300L;
   }

   public static synchronized int knockbackLevel() {
      return knockbackLevel;
   }

   public static synchronized boolean claim() {
      if (!pending()) {
         return false;
      }

      claimed = true;
      return true;
   }

   public static synchronized void reset() {
      clickMs = Long.MIN_VALUE;
      knockbackLevel = 0;
      claimed = false;
   }
}
