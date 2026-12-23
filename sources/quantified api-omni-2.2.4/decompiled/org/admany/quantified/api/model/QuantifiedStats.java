package org.admany.quantified.api.model;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import org.admany.quantified.api.QuantifiedAPI;
import org.admany.quantified.api.interfaces.ModStatistics;
import org.admany.quantified.core.common.telemetry.TelemetryService;

public final class QuantifiedStats {
   private QuantifiedStats() {
   }

   public static QuantifiedStats.ModStats getModStats(String modId) {
      Objects.requireNonNull(modId, "modId");
      ModStatistics stats = QuantifiedAPI.getModStatistics(modId);
      return stats != null ? convertToLegacyStats(modId, stats) : null;
   }

   public static QuantifiedStats.GlobalStats getGlobalStats() {
      Map<String, QuantifiedStats.ModStats> perMod = new LinkedHashMap<>();
      long submitted = 0L;
      long success = 0L;
      long failed = 0L;
      long hits = 0L;
      long misses = 0L;
      Map<String, ModStatistics> allStats = QuantifiedAPI.getAllModStatistics();

      for (Entry<String, ModStatistics> entry : allStats.entrySet()) {
         QuantifiedStats.ModStats stats = convertToLegacyStats(entry.getKey(), entry.getValue());
         perMod.put(stats.modId, stats);
         submitted += stats.tasksSubmitted;
         success += stats.tasksSucceeded;
         failed += stats.tasksFailed;
         hits += stats.cacheHits;
         misses += stats.cacheMisses;
      }

      TelemetryService.SchedulerSnapshot snapshot = TelemetryService.getLatest();
      double execRate = snapshot != null ? snapshot.execRate : 0.0;
      return new QuantifiedStats.GlobalStats(perMod, submitted, success, failed, hits, misses, execRate);
   }

   private static QuantifiedStats.ModStats convertToLegacyStats(String modId, ModStatistics stats) {
      return new QuantifiedStats.ModStats(
         modId,
         stats.getModVersion(),
         stats.getTotalTasksSubmitted(),
         stats.getTasksCompleted(),
         stats.getTasksFailed(),
         (long)(stats.getCacheHitRate() * (stats.getCacheSize() + 1L)),
         (long)((1.0 - stats.getCacheHitRate()) * (stats.getCacheSize() + 1L)),
         stats.getLastActivity().toEpochMilli()
      );
   }

   public static final class GlobalStats {
      public final Map<String, QuantifiedStats.ModStats> modStats;
      public final long totalTasksSubmitted;
      public final long totalTasksSucceeded;
      public final long totalTasksFailed;
      public final long totalCacheHits;
      public final long totalCacheMisses;
      public final double schedulerExecRate;

      GlobalStats(
         Map<String, QuantifiedStats.ModStats> modStats,
         long totalTasksSubmitted,
         long totalTasksSucceeded,
         long totalTasksFailed,
         long totalCacheHits,
         long totalCacheMisses,
         double schedulerExecRate
      ) {
         this.modStats = modStats;
         this.totalTasksSubmitted = totalTasksSubmitted;
         this.totalTasksSucceeded = totalTasksSucceeded;
         this.totalTasksFailed = totalTasksFailed;
         this.totalCacheHits = totalCacheHits;
         this.totalCacheMisses = totalCacheMisses;
         this.schedulerExecRate = schedulerExecRate;
      }

      public int registeredModCount() {
         return this.modStats.size();
      }

      public double aggregateCacheHitRate() {
         long total = this.totalCacheHits + this.totalCacheMisses;
         return total > 0L ? (double)this.totalCacheHits / total : 0.0;
      }
   }

   public static final class ModStats {
      public final String modId;
      public final String version;
      public final long tasksSubmitted;
      public final long tasksSucceeded;
      public final long tasksFailed;
      public final long cacheHits;
      public final long cacheMisses;
      public final long lastActivityEpochMs;

      public ModStats(
         String modId, String version, long tasksSubmitted, long tasksSucceeded, long tasksFailed, long cacheHits, long cacheMisses, long lastActivityEpochMs
      ) {
         this.modId = modId;
         this.version = version;
         this.tasksSubmitted = tasksSubmitted;
         this.tasksSucceeded = tasksSucceeded;
         this.tasksFailed = tasksFailed;
         this.cacheHits = cacheHits;
         this.cacheMisses = cacheMisses;
         this.lastActivityEpochMs = lastActivityEpochMs;
      }

      public long tasksInFlight() {
         return Math.max(0L, this.tasksSubmitted - (this.tasksSucceeded + this.tasksFailed));
      }

      public double cacheHitRate() {
         long total = this.cacheHits + this.cacheMisses;
         return total > 0L ? (double)this.cacheHits / total : 0.0;
      }
   }
}
