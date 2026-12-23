package com.tacz.guns.util.time;

import com.github.mcmodderanchor.simplebedrockmodel.v1.common.time.AnimationClock;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.time.AnimationClocks;

public final class GunTime {
   private static final long EPOCH_OFFSET_NANOS = 100000000000L;
   private static final AnimationClock CLOCK = AnimationClocks.client();
   private static volatile long originNanos = CLOCK.nowNanos();
   private static volatile long epoch;

   private GunTime() {
   }

   public static long nowNanos() {
      long raw = CLOCK.nowNanos();
      long origin = originNanos;
      if (raw < origin) {
         synchronized (GunTime.class) {
            if (raw < originNanos) {
               originNanos = raw;
               epoch++;
            }

            origin = originNanos;
         }
      }

      return 100000000000L + Math.max(0L, raw - origin);
   }

   public static long nowMillis() {
      return nowNanos() / 1000000L;
   }

   public static boolean shouldTick() {
      return CLOCK.shouldTick();
   }

   public static long epoch() {
      nowNanos();
      return epoch;
   }

   public static synchronized void resetEpoch() {
      originNanos = CLOCK.nowNanos();
      epoch++;
   }

   public static boolean isWithin(long timestamp, long durationMillis) {
      if (timestamp >= 0L && durationMillis > 0L) {
         long elapsed = nowMillis() - timestamp;
         return elapsed >= 0L && elapsed < durationMillis;
      } else {
         return false;
      }
   }

   public static boolean hasElapsed(long timestamp, long durationMillis) {
      if (timestamp < 0L) {
         return false;
      }

      long elapsed = nowMillis() - timestamp;
      return elapsed >= durationMillis;
   }
}
