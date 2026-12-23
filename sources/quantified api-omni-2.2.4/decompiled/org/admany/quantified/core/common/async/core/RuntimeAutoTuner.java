package org.admany.quantified.core.common.async.core;

import java.util.concurrent.TimeUnit;

final class RuntimeAutoTuner {
   private static final long TUNE_INTERVAL_NANOS = TimeUnit.SECONDS.toNanos(2L);
   private static final long GUARDRAIL_LOCK_NANOS = TimeUnit.SECONDS.toNanos(20L);
   private static final long DEFAULT_STALE_BASE_NANOS = TimeUnit.MILLISECONDS.toNanos(3000L);
   private static final long DEFAULT_STALE_OVERLOAD_NANOS = TimeUnit.MILLISECONDS.toNanos(1500L);
   private static final long DEFAULT_GPU_BATCH_TARGET_NANOS = 2000000L;
   private static final double DEFAULT_GPU_UTIL_LIMIT = 0.7;
   private long nextTuneNanos = 0L;
   private long guardrailUntilNanos = 0L;
   private long lastDroppedCount = 0L;
   private long lastCrashCount = 0L;
   private int level = 0;
   private int lastLevel = 0;
   private int unstableCycles = 0;

   RuntimeAutoTuner.RuntimeTuning maybeTune(
      int foregroundQueue, int backgroundQueue, int queueBound, long droppedCount, long crashCount, double systemLoad, double systemLoadCap
   ) {
      long now = System.nanoTime();
      if (now < this.nextTuneNanos) {
         return null;
      }

      this.nextTuneNanos = now + TUNE_INTERVAL_NANOS;
      long droppedDelta = Math.max(0L, droppedCount - this.lastDroppedCount);
      long crashDelta = Math.max(0L, crashCount - this.lastCrashCount);
      this.lastDroppedCount = droppedCount;
      this.lastCrashCount = crashCount;
      int totalQueue = Math.max(0, foregroundQueue + backgroundQueue);
      double pressure = queueBound <= 0 ? 0.0 : Math.min(1.0, (double)totalQueue / queueBound);
      int change = 0;
      if (pressure > 0.82 && systemLoad < systemLoadCap * 0.98) {
         change++;
      }

      if (pressure > 1.0 && systemLoad < systemLoadCap * 0.95) {
         change++;
      }

      if (systemLoad > systemLoadCap || droppedDelta > 40L || crashDelta > 0L) {
         change -= 2;
      } else if (systemLoad > systemLoadCap * 0.92 || droppedDelta > 12L) {
         change--;
      }

      boolean immediateGuardrail = crashDelta > 0L || droppedDelta > 120L || systemLoad > systemLoadCap * 1.08;
      if (immediateGuardrail) {
         this.guardrailUntilNanos = now + GUARDRAIL_LOCK_NANOS;
         this.level = -3;
         this.lastLevel = this.level;
         this.unstableCycles = 0;
         return this.buildTuning(this.level);
      }

      this.level = Math.max(-3, Math.min(3, this.level + change));
      if (Math.abs(this.level - this.lastLevel) >= 2) {
         this.unstableCycles++;
      } else if (this.unstableCycles > 0) {
         this.unstableCycles--;
      }

      this.lastLevel = this.level;
      if (this.unstableCycles >= 3) {
         this.guardrailUntilNanos = now + GUARDRAIL_LOCK_NANOS;
         this.level = -2;
         this.unstableCycles = 0;
         this.lastLevel = this.level;
         return this.buildTuning(this.level);
      }

      if (now < this.guardrailUntilNanos) {
         if (this.level > -2) {
            this.level = -2;
         }

         return this.buildTuning(this.level);
      } else {
         return this.buildTuning(this.level);
      }
   }

   private RuntimeAutoTuner.RuntimeTuning buildTuning(int aggressivenessLevel) {
      int lvl = Math.max(-3, Math.min(3, aggressivenessLevel));
      int shift = lvl + 3;
      int fgBatchAdditional = 8 + shift * 2;
      int bgBatchAdditional = 4 + shift;
      long fgTargetNanos = TimeUnit.MICROSECONDS.toNanos(700L + shift * 80L);
      long bgTargetNanos = TimeUnit.MICROSECONDS.toNanos(1300L + shift * 120L);
      long staleBase = DEFAULT_STALE_BASE_NANOS - TimeUnit.MILLISECONDS.toNanos(lvl * 250L);
      long staleOverload = DEFAULT_STALE_OVERLOAD_NANOS - TimeUnit.MILLISECONDS.toNanos(lvl * 160L);
      double fgThrottlePenalty = clamp(0.22 + (3 - shift) * 0.03, 0.15, 0.42);
      double bgThrottlePenalty = clamp(0.36 + (3 - shift) * 0.03, 0.24, 0.56);
      double healthyBoost = clamp(1.03 + shift * 0.03, 0.95, 1.24);
      double gpuUtilLimit = clamp(0.7 + (shift - 3) * 0.03, 0.56, 0.84);
      long gpuBatchTarget = clampLong(2000000L + (shift - 3) * 250000L, 1000000L, 4000000L);
      return new RuntimeAutoTuner.RuntimeTuning(
         fgTargetNanos,
         bgTargetNanos,
         fgBatchAdditional,
         bgBatchAdditional,
         clampLong(staleBase, TimeUnit.MILLISECONDS.toNanos(1200L), TimeUnit.MILLISECONDS.toNanos(6000L)),
         clampLong(staleOverload, TimeUnit.MILLISECONDS.toNanos(700L), TimeUnit.MILLISECONDS.toNanos(3500L)),
         fgThrottlePenalty,
         bgThrottlePenalty,
         healthyBoost,
         gpuUtilLimit,
         gpuBatchTarget
      );
   }

   private static double clamp(double value, double min, double max) {
      if (value < min) {
         return min;
      } else {
         return value > max ? max : value;
      }
   }

   private static long clampLong(long value, long min, long max) {
      if (value < min) {
         return min;
      } else {
         return value > max ? max : value;
      }
   }

   boolean isGuardrailActive() {
      return System.nanoTime() < this.guardrailUntilNanos;
   }

   int currentLevelForTesting() {
      return this.level;
   }

   record RuntimeTuning(
      long foregroundTargetNanos,
      long backgroundTargetNanos,
      int foregroundMaxAdditional,
      int backgroundMaxAdditional,
      long staleBaseNanos,
      long staleOverloadNanos,
      double foregroundThrottlePenalty,
      double backgroundThrottlePenalty,
      double healthyLoadBoost,
      double gpuUtilLimit,
      long gpuBatchTargetNanos
   ) {
   }
}
