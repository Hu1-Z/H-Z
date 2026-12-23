package org.admany.quantified.core.common.async.task;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

public final class ModPriorityManager {
   private static final double FAIRNESS_WEIGHT = 0.3;
   private static final double AGE_WEIGHT = 0.3;
   private static final long MOD_RESET_INTERVAL_NANOS = 60000000000L;
   private static final long DEFAULT_MAX_TASKS = Long.getLong("quantified.maxTasksPerMod", 1024L);
   private static final ConcurrentHashMap<String, Long> MAX_TASKS_BY_MOD = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, ModPriorityManager.ModStats> modStats = new ConcurrentHashMap<>();
   private final LongAdder totalTasks = new LongAdder();
   private volatile long lastResetNanos = System.nanoTime();

   public double computeModPriority(String modId, PriorityTaskType baseType, long taskAgeNanos) {
      ModPriorityManager.ModStats stats = this.modStats.computeIfAbsent(modId, id -> new ModPriorityManager.ModStats());
      long now = System.nanoTime();
      if (now - this.lastResetNanos > 60000000000L) {
         this.resetAllStats();
         this.lastResetNanos = now;
      }

      double baseScore = baseType.defaultScore();
      double fairnessMultiplier = this.computeFairnessMultiplier(stats);
      double activityPenalty = this.computeActivityPenalty(stats);
      double ageBonus = this.computeAgeBonus(taskAgeNanos);
      double boost = stats.priorityBoost;
      double finalScore = (baseScore * fairnessMultiplier * (1.0 - activityPenalty) + ageBonus) * (1.0 + boost);
      return Math.max(0.0, Math.min(10.0, finalScore));
   }

   public boolean canAcceptTask(String modId) {
      return this.getInFlight(modId) < resolveMaxTasks(modId);
   }

   public void recordTaskStart(String modId) {
      this.modStats.computeIfAbsent(modId, id -> new ModPriorityManager.ModStats()).activeTasks.incrementAndGet();
      this.totalTasks.increment();
   }

   public void recordTaskComplete(String modId) {
      ModPriorityManager.ModStats stats = this.modStats.get(modId);
      if (stats != null) {
         stats.activeTasks.updateAndGet(current -> current > 0L ? current - 1L : 0L);
         stats.inFlightTasks.updateAndGet(current -> current > 0L ? current - 1L : 0L);
         stats.completedTasks.increment();
      }

      this.totalTasks.decrement();
   }

   public void releaseReservation(String modId) {
      ModPriorityManager.ModStats stats = this.modStats.get(modId);
      if (stats != null) {
         stats.inFlightTasks.updateAndGet(current -> current > 0L ? current - 1L : 0L);
      }
   }

   private double computeFairnessMultiplier(ModPriorityManager.ModStats stats) {
      long total = this.totalTasks.sum();
      if (total == 0L) {
         return 1.0;
      }

      double modShare = (double)stats.activeTasks.get() / total;
      double targetShare = 1.0 / this.modStats.size();
      return modShare < targetShare ? 1.0 + 0.3 * (targetShare - modShare) / targetShare : Math.max(0.5, 1.0 - 0.3 * (modShare - targetShare) / targetShare);
   }

   private double computeActivityPenalty(ModPriorityManager.ModStats stats) {
      return 0.0;
   }

   private double computeAgeBonus(long taskAgeNanos) {
      double ageSeconds = taskAgeNanos / 1.0E9;
      return Math.min(0.3, ageSeconds / 60.0 * 0.3);
   }

   private void resetAllStats() {
      for (ModPriorityManager.ModStats stats : this.modStats.values()) {
         stats.completedTasks.reset();
      }
   }

   public void escalatePriority(String modId, String reason) {
      ModPriorityManager.ModStats stats = this.modStats.computeIfAbsent(modId, id -> new ModPriorityManager.ModStats());
      stats.priorityBoost = Math.min(2.0, stats.priorityBoost + 0.5);
   }

   public double getPriorityBoost(String modId) {
      ModPriorityManager.ModStats stats = this.modStats.get(modId);
      return stats != null ? stats.priorityBoost : 0.0;
   }

   public static void setMaxTasksForMod(String modId, long maxTasks) {
      if (modId != null && !modId.isBlank()) {
         if (maxTasks <= 0L) {
            MAX_TASKS_BY_MOD.remove(modId);
         } else {
            MAX_TASKS_BY_MOD.put(modId, maxTasks);
         }
      }
   }

   public boolean tryReserveTask(String modId) {
      ModPriorityManager.ModStats stats = this.modStats.computeIfAbsent(modId, id -> new ModPriorityManager.ModStats());
      long limit = resolveMaxTasks(modId);
      long inFlight = stats.inFlightTasks.incrementAndGet();
      if (inFlight > limit) {
         stats.inFlightTasks.decrementAndGet();
         return false;
      } else {
         return true;
      }
   }

   private static long resolveMaxTasks(String modId) {
      return modId != null && !modId.isBlank() ? MAX_TASKS_BY_MOD.getOrDefault(modId, DEFAULT_MAX_TASKS) : DEFAULT_MAX_TASKS;
   }

   private long getInFlight(String modId) {
      ModPriorityManager.ModStats stats = this.modStats.get(modId);
      return stats == null ? 0L : stats.inFlightTasks.get();
   }

   public record ModPrioritySnapshot(long activeTasks, long completedTasks, double fairnessMultiplier, double activityPenalty) {
   }

   private static final class ModStats {
      final AtomicLong activeTasks = new AtomicLong();
      final AtomicLong inFlightTasks = new AtomicLong();
      final LongAdder completedTasks = new LongAdder();
      volatile double priorityBoost = 0.0;

      ModStats() {
      }
   }
}
