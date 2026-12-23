package org.admany.quantified.core.common.telemetry;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class TaskKindTelemetry {
   public static final String INTERNAL_CPU_BATCH_PREFIX = "__cpu_batch__:";
   private static final long DEFAULT_WINDOW_MS = 300000L;
   private static final int MAX_EVENTS = 5000;
   private static final int MAX_BATCH_EVENTS = 2000;
   private static final int MAX_ENTRIES = 16;
   private static final Object LOCK = new Object();
   private static final Deque<TaskKindTelemetry.Event> EVENTS = new ArrayDeque<>();
   private static final Deque<TaskKindTelemetry.BatchEvent> BATCH_EVENTS = new ArrayDeque<>();

   private TaskKindTelemetry() {
   }

   public static void recordMultithreading(String modId, String taskName) {
      record(modId, taskName, TaskKindTelemetry.Route.MULTITHREADING);
   }

   public static void recordParallel(String modId, String taskName) {
      record(modId, taskName, TaskKindTelemetry.Route.PARALLEL);
   }

   public static void recordGpu(String modId, String taskName) {
      record(modId, taskName, TaskKindTelemetry.Route.GPU_ACCEL);
   }

   public static void recordBatch(String modId, String taskName, int batchSize) {
      if (batchSize > 1) {
         String safeMod = normalize(modId, "unknown-mod");
         String safeTask = normalize(taskName, "unknown-task");
         long now = System.currentTimeMillis();
         int safeSize = Math.max(1, batchSize);
         synchronized (LOCK) {
            BATCH_EVENTS.addLast(new TaskKindTelemetry.BatchEvent(now, safeMod, safeTask, TaskKindTelemetry.Route.PARALLEL, safeSize));

            while (BATCH_EVENTS.size() > 2000) {
               BATCH_EVENTS.removeFirst();
            }
         }
      }
   }

   public static TaskKindTelemetry.Snapshot snapshot() {
      return snapshot(300000L, 16);
   }

   public static TaskKindTelemetry.Snapshot snapshot(long windowMs, int maxEntries) {
      long now = System.currentTimeMillis();
      long cutoff = now - Math.max(1L, windowMs);
      Map<String, TaskKindTelemetry.KindStats> aggregate = new HashMap<>();
      synchronized (LOCK) {
         while (!EVENTS.isEmpty() && EVENTS.peekFirst().timestampMs < cutoff) {
            EVENTS.removeFirst();
         }

         while (!BATCH_EVENTS.isEmpty() && BATCH_EVENTS.peekFirst().timestampMs < cutoff) {
            BATCH_EVENTS.removeFirst();
         }

         for (TaskKindTelemetry.Event event : EVENTS) {
            String key = event.modId + "::" + event.taskName + "::" + event.route.name();
            TaskKindTelemetry.KindStats stats = aggregate.computeIfAbsent(
               key, ignored -> new TaskKindTelemetry.KindStats(event.modId, event.taskName, event.route.label, 0L, 0L, 0L, 0L, 0)
            );
            stats.count++;
            stats.lastSeenMs = Math.max(stats.lastSeenMs, event.timestampMs);
         }

         for (TaskKindTelemetry.BatchEvent event : BATCH_EVENTS) {
            String key = event.modId + "::" + event.taskName + "::" + event.route.name();
            TaskKindTelemetry.KindStats stats = aggregate.computeIfAbsent(
               key, ignored -> new TaskKindTelemetry.KindStats(event.modId, event.taskName, event.route.label, 0L, 0L, 0L, 0L, 0)
            );
            stats.batchCount++;
            stats.batchTotal = stats.batchTotal + event.batchSize;
            stats.batchMax = Math.max(stats.batchMax, event.batchSize);
            stats.lastSeenMs = Math.max(stats.lastSeenMs, event.timestampMs);
         }
      }

      List<TaskKindTelemetry.KindStats> stats = new ArrayList<>(aggregate.values());
      stats.sort(
         Comparator.<TaskKindTelemetry.KindStats>comparingLong(entry -> entry.count)
            .reversed()
            .thenComparing(entry -> entry.taskName, String.CASE_INSENSITIVE_ORDER)
      );
      if (stats.size() > maxEntries) {
         stats = stats.subList(0, maxEntries);
      }

      return new TaskKindTelemetry.Snapshot(windowMs, stats);
   }

   public static boolean isInternalBatchName(String taskName) {
      return taskName == null ? false : taskName.startsWith("__cpu_batch__:");
   }

   private static void record(String modId, String taskName, TaskKindTelemetry.Route route) {
      String safeMod = normalize(modId, "unknown-mod");
      String safeTask = normalize(taskName, "unknown-task");
      long now = System.currentTimeMillis();
      synchronized (LOCK) {
         EVENTS.addLast(new TaskKindTelemetry.Event(now, safeMod, safeTask, route));

         while (EVENTS.size() > 5000) {
            EVENTS.removeFirst();
         }
      }
   }

   private static String normalize(String value, String fallback) {
      if (value == null) {
         return fallback;
      }

      String trimmed = value.trim();
      return trimmed.isEmpty() ? fallback : trimmed;
   }

   private record BatchEvent(long timestampMs, String modId, String taskName, TaskKindTelemetry.Route route, int batchSize) {
   }

   private record Event(long timestampMs, String modId, String taskName, TaskKindTelemetry.Route route) {
   }

   public static final class KindStats {
      public final String modId;
      public final String taskName;
      public final String route;
      public long count;
      public long lastSeenMs;
      public long batchCount;
      public long batchTotal;
      public int batchMax;

      private KindStats(String modId, String taskName, String route, long count, long lastSeenMs, long batchCount, long batchTotal, int batchMax) {
         this.modId = modId;
         this.taskName = taskName;
         this.route = route;
         this.count = count;
         this.lastSeenMs = lastSeenMs;
         this.batchCount = batchCount;
         this.batchTotal = batchTotal;
         this.batchMax = batchMax;
      }
   }

   public enum Route {
      MULTITHREADING("Multithreading"),
      PARALLEL("Parallel"),
      GPU_ACCEL("GPU Accel");

      public final String label;

      Route(String label) {
         this.label = label;
      }
   }

   public record Snapshot(long windowMs, List<TaskKindTelemetry.KindStats> entries) {
   }
}
