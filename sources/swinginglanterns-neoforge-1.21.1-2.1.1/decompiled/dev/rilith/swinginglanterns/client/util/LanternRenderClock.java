package dev.rilith.swinginglanterns.client.util;

public final class LanternRenderClock {
   private static final Object LOCK = new Object();
   private static long lastSampleMs = Long.MIN_VALUE;
   private static long pausedMs = 0L;

   private LanternRenderClock() {
   }

   public static double ticks(boolean paused, long nowMs) {
      synchronized (LOCK) {
         if (lastSampleMs == Long.MIN_VALUE) {
            lastSampleMs = nowMs;
         }

         long elapsed = nowMs - lastSampleMs;
         if (elapsed < 0L) {
            elapsed = 0L;
         }

         if (paused) {
            pausedMs += elapsed;
         }

         lastSampleMs = nowMs;
         return (nowMs - pausedMs) / 50.0;
      }
   }

   public static long frameStamp() {
      synchronized (LOCK) {
         return lastSampleMs;
      }
   }

   public static void reset() {
      synchronized (LOCK) {
         lastSampleMs = Long.MIN_VALUE;
         pausedMs = 0L;
      }
   }
}
