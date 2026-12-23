package org.admany.quantified.core.common.threading.scaling;

import java.util.concurrent.atomic.AtomicInteger;

public final class DynamicThreadScaler {
   private final int maxForeground;
   private final int maxBackground;
   private final AtomicInteger smoothedForeground = new AtomicInteger();
   private final AtomicInteger smoothedBackground = new AtomicInteger();
   private volatile double foregroundThrottlePenalty = 0.3;
   private volatile double backgroundThrottlePenalty = 0.45;
   private volatile double healthyLoadBoost = 1.1;

   public DynamicThreadScaler(int maxForeground, int maxBackground, boolean smt) {
      this.maxForeground = Math.max(1, maxForeground);
      this.maxBackground = Math.max(1, maxBackground);
      this.smoothedForeground.set(1);
      this.smoothedBackground.set(1);
   }

   public DynamicThreadScaler.ScalingProfile scale(int foregroundQueue, int backgroundQueue, double throttleLevel, double systemLoad) {
      int minForeground = 1;
      int minBackground = 1;
      int desiredForeground = this.scaleWorkers(this.maxForeground, minForeground, foregroundQueue, throttleLevel, systemLoad, true);
      int desiredBackground = this.scaleWorkers(this.maxBackground, minBackground, backgroundQueue, throttleLevel, systemLoad, false);
      int smoothForeground = this.smooth(this.smoothedForeground, desiredForeground);
      int smoothBackground = this.smooth(this.smoothedBackground, desiredBackground);
      return new DynamicThreadScaler.ScalingProfile(smoothForeground, smoothBackground);
   }

   private int smooth(AtomicInteger target, int desired) {
      return target.updateAndGet(previous -> (int)Math.round((previous * 3 + desired) / 4.0));
   }

   private int scaleWorkers(int max, int min, int queueDepth, double throttleLevel, double systemLoad, boolean foreground) {
      double demand = queueDepth <= 0 ? 0.0 : Math.min(1.0, (double)queueDepth / (max * 2));
      double scaled = min + (max - min) * demand;
      double throttle = Math.max(0.0, Math.min(1.0, throttleLevel));
      double throttlePenalty = foreground ? this.foregroundThrottlePenalty : this.backgroundThrottlePenalty;
      scaled *= 1.0 - throttle * throttlePenalty;
      double cap = SystemLoadMonitor.maxCpuLoad();
      if (systemLoad > cap) {
         double reduction = Math.max(0.0, (systemLoad - cap) * 2.0);
         scaled *= 1.0 - reduction;
      } else if (systemLoad < cap * 0.75 && queueDepth > max) {
         scaled *= this.healthyLoadBoost;
      }

      return (int)Math.round(Math.max(min, Math.min(max, scaled)));
   }

   public void applyRuntimeTuning(double foregroundThrottlePenalty, double backgroundThrottlePenalty, double healthyLoadBoost) {
      this.foregroundThrottlePenalty = clamp(foregroundThrottlePenalty, 0.1, 0.6);
      this.backgroundThrottlePenalty = clamp(backgroundThrottlePenalty, 0.15, 0.75);
      this.healthyLoadBoost = clamp(healthyLoadBoost, 0.9, 1.35);
   }

   private static double clamp(double value, double min, double max) {
      if (value < min) {
         return min;
      } else {
         return value > max ? max : value;
      }
   }

   public record ScalingProfile(int foregroundWorkers, int backgroundWorkers) {
   }
}
