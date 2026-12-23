package com.euphoriapatches.euphoria_patcher.integration;

import com.euphoriapatches.euphoria_patcher.util.mod.ModLoaderSpecifics;

public final class FrozenTimeTracker {
   private static final double MAX_STEP_SECONDS = 0.25;
   private static long lastNanos = 0L;
   private static double offsetSeconds = 0.0;

   private FrozenTimeTracker() {
   }

   public static synchronized double getOffsetSeconds() {
      long now = System.nanoTime();
      if (lastNanos != 0L && !ModLoaderSpecifics.isTimeAdvancingStatic()) {
         offsetSeconds = offsetSeconds + Math.min((now - lastNanos) * 1.0E-9, 0.25);
      }

      lastNanos = now;
      return offsetSeconds;
   }
}
