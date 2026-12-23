package org.admany.quantified.core.common.async.control;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

public final class AdaptiveLoadController {
   private static final long MIN_DELAY_MILLIS = 5L;
   private static final long MAX_DELAY_MILLIS = 150L;
   private final LongAdder samples = new LongAdder();
   private final AtomicLong lastDecisionNanos = new AtomicLong();
   private volatile double throttleLevel = 0.0;
   private volatile long lastDelayMillis = 0L;

   public AdaptiveLoadController.Decision evaluate(AdaptiveLoadController.LoadSnapshot snapshot) {
      this.samples.increment();
      double load = clamp01(snapshot.cpuLoad());
      double pendingScore = clamp01((double)snapshot.pendingTasks() / snapshot.capacityHint());
      double queueScore = clamp01((double)snapshot.uniqueQueue() / Math.max(1, snapshot.capacityHint()));
      double desired = Math.max(load, Math.max(pendingScore, queueScore));
      this.throttleLevel = smooth(this.throttleLevel, desired);
      long delay = computeDelay(this.throttleLevel);
      this.lastDelayMillis = delay;
      this.lastDecisionNanos.set(System.nanoTime());
      return new AdaptiveLoadController.Decision(delay, this.throttleLevel);
   }

   private static double smooth(double previous, double next) {
      double alpha = 0.35;
      return 0.35 * next + 0.65 * previous;
   }

   private static long computeDelay(double throttle) {
      if (throttle <= 0.05) {
         return 0L;
      }

      double scaled = 5.0 + 145.0 * clamp01(throttle);
      return Math.round(scaled);
   }

   private static double clamp01(double value) {
      if (value < 0.0) {
         return 0.0;
      } else {
         return value > 1.0 ? 1.0 : value;
      }
   }

   public double throttleLevel() {
      return this.throttleLevel;
   }

   public long lastDelayMillis() {
      return this.lastDelayMillis;
   }

   public long nanosSinceLastDecision() {
      long last = this.lastDecisionNanos.get();
      return last == 0L ? Long.MAX_VALUE : System.nanoTime() - last;
   }

   public long sampleCount() {
      return this.samples.sum();
   }

   public record Decision(long delayMillis, double throttleLevel) {
      public Duration delay() {
         return Duration.ofMillis(this.delayMillis);
      }
   }

   public record LoadSnapshot(int pendingTasks, int uniqueQueue, int capacityHint, double cpuLoad) {
   }
}
