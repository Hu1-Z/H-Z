package org.admany.quantified.core.common.resilience;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.admany.quantified.core.common.util.TaskScheduler;

public class IntelligentScheduler {
   private static final Logger LOGGER = Logger.getLogger(IntelligentScheduler.class.getName());
   private static final IntelligentScheduler INSTANCE = new IntelligentScheduler();
   private final Map<String, IntelligentScheduler.ModExecutionStats> modStats = new ConcurrentHashMap<>();
   private final PriorityBlockingQueue<IntelligentScheduler.ScheduledTask<?>> taskQueue = new PriorityBlockingQueue<>(
      100, new IntelligentScheduler.TaskComparator()
   );
   private final AtomicLong totalTasksScheduled = new AtomicLong(0L);

   private IntelligentScheduler() {
      this.startFairnessMonitor();
   }

   public static IntelligentScheduler getInstance() {
      return INSTANCE;
   }

   public <T> CompletableFuture<T> submitTask(
      String modId, String taskName, Supplier<T> task, IntelligentScheduler.TaskPriority priority, IntelligentScheduler.ResourceRequirements requirements
   ) {
      IntelligentScheduler.ScheduledTask<T> scheduledTask = new IntelligentScheduler.ScheduledTask<>(
         modId, taskName, task, priority, requirements, this.totalTasksScheduled.incrementAndGet()
      );
      this.modStats.computeIfAbsent(modId, IntelligentScheduler.ModExecutionStats::new).recordTaskSubmitted(priority);
      if (!this.taskQueue.offer(scheduledTask)) {
         CompletableFuture<T> failed = new CompletableFuture<>();
         failed.completeExceptionally(new RuntimeException("Task queue is full"));
         return failed;
      } else {
         return this.processNextTask();
      }
   }

   private <T> CompletableFuture<T> processNextTask() {
      IntelligentScheduler.ScheduledTask<T> polledTask = (IntelligentScheduler.ScheduledTask<T>)this.taskQueue.poll();
      if (polledTask == null) {
         ErrorHandler.QuantifiedException exception = ErrorHandler.getInstance()
            .createException(ErrorHandler.ErrorType.SCHEDULER_OVERLOADED, "Task queue processing", Map.of("queueSize", this.taskQueue.size()));
         throw exception;
      }

      String modId = polledTask.modId;
      if (this.shouldThrottleMod(modId)) {
         IntelligentScheduler.ScheduledTask<T> throttledTask = new IntelligentScheduler.ScheduledTask<>(
            polledTask.modId, polledTask.taskName, polledTask.task, IntelligentScheduler.TaskPriority.LOW, polledTask.requirements, polledTask.sequenceNumber
         );
         this.taskQueue.offer(throttledTask);
         return this.processNextTask();
      }

      if (!this.isSystemHealthy() && polledTask.priority != IntelligentScheduler.TaskPriority.CRITICAL) {
         this.taskQueue.offer(polledTask);
         CompletableFuture<T> deferred = new CompletableFuture<>();
         IntelligentScheduler.ScheduledTask<T> taskToRetry = polledTask;
         CompletableFuture.delayedExecutor(5000L, TimeUnit.MILLISECONDS)
            .execute(
               () -> this.submitTask(taskToRetry.modId, taskToRetry.taskName, taskToRetry.task, taskToRetry.priority, taskToRetry.requirements)
                  .whenComplete((result, error) -> {
                     if (error != null) {
                        deferred.completeExceptionally(error);
                     } else {
                        deferred.complete((T)result);
                     }
                  })
            );
         return deferred;
      }

      IntelligentScheduler.ScheduledTask<T> taskToExecute = polledTask;
      IntelligentScheduler.ModExecutionStats stats = this.modStats.get(modId);
      stats.recordTaskStarted();

      try {
         CompletableFuture<T> result = TaskScheduler.submitCpuTask(
            modId, taskToExecute.taskName, taskToExecute.sequenceNumber, taskToExecute.task, Duration.ofSeconds(30L)
         );
         return result.whenComplete((res, error) -> {
            if (error != null) {
               stats.recordTaskFailed();
            } else {
               stats.recordTaskCompleted();
            }
         });
      } catch (Exception e) {
         stats.recordTaskFailed();
         CompletableFuture<T> failed = new CompletableFuture<>();
         failed.completeExceptionally(e);
         return failed;
      }
   }

   private boolean shouldThrottleMod(String modId) {
      IntelligentScheduler.ModExecutionStats stats = this.modStats.get(modId);
      if (stats == null) {
         return false;
      }

      double averageTasksPerMod = (double)this.totalTasksScheduled.get() / this.modStats.size();
      double modTaskRatio = stats.getTotalTasks() / averageTasksPerMod;
      return modTaskRatio > 2.0 && stats.hasActiveTasks();
   }

   private boolean isSystemHealthy() {
      return AutoHealthChecker.getInstance().isHealthy();
   }

   private void startFairnessMonitor() {
      CompletableFuture.delayedExecutor(10000L, TimeUnit.MILLISECONDS).execute(() -> {
         try {
            this.adjustFairness();
         } finally {
            this.startFairnessMonitor();
         }
      });
   }

   private void adjustFairness() {
      List<Entry<String, IntelligentScheduler.ModExecutionStats>> sortedMods = this.modStats
         .entrySet()
         .stream()
         .sorted(Comparator.comparingDouble(e -> e.getValue().getFairnessScore()))
         .collect(Collectors.toList());
      if (!sortedMods.isEmpty()) {
         LOGGER.fine(
            "Fairness adjustment - Mod execution ratios: "
               + sortedMods.stream().map(e -> e.getKey() + "=" + String.format("%.2f", e.getValue().getFairnessScore())).collect(Collectors.joining(", "))
         );
      }
   }

   public IntelligentScheduler.SchedulingReport getSchedulingReport() {
      Map<String, IntelligentScheduler.ModStats> modReports = this.modStats
         .entrySet()
         .stream()
         .collect(
            Collectors.toMap(
               Entry::getKey,
               e -> new IntelligentScheduler.ModStats(
                  e.getValue().getTotalTasks(), e.getValue().getActiveTasks(), e.getValue().getFailedTasks(), e.getValue().getFairnessScore()
               )
            )
         );
      AutoHealthChecker.HealthReport healthReport = AutoHealthChecker.getInstance().getHealthReport();
      return new IntelligentScheduler.SchedulingReport(
         this.totalTasksScheduled.get(), this.taskQueue.size(), modReports, healthReport.status(), healthReport.lastCheck(), healthReport.timeSinceLastCheck()
      );
   }

   public void submitTask(String taskName, Runnable task, String modId, IntelligentScheduler.TaskPriority priority) {
      this.submitTask(modId, taskName, () -> {
         task.run();
         return null;
      }, priority, new IntelligentScheduler.ResourceRequirements(1048576L, 1, false));
   }

   public void submitTask(String taskName, Runnable task, String modId) {
      this.submitTask(taskName, task, modId, IntelligentScheduler.TaskPriority.NORMAL);
   }

   public Map<String, Object> getSchedulerStats() {
      IntelligentScheduler.SchedulingReport report = this.getSchedulingReport();
      return Map.of(
         "totalTasksScheduled",
         report.totalTasksScheduled(),
         "queueSize",
         report.queueSize(),
         "healthStatus",
         report.healthStatus().toString(),
         "modCount",
         report.modStats().size()
      );
   }

   public boolean isHealthy() {
      return this.isSystemHealthy();
   }

   private static class ModExecutionStats {
      private final AtomicLong totalTasks = new AtomicLong(0L);
      private final AtomicLong activeTasks = new AtomicLong(0L);
      private final AtomicLong failedTasks = new AtomicLong(0L);
      private volatile Instant lastExecution = Instant.now();

      ModExecutionStats(String modId) {
      }

      void recordTaskSubmitted(IntelligentScheduler.TaskPriority priority) {
         this.totalTasks.incrementAndGet();
      }

      void recordTaskStarted() {
         this.activeTasks.incrementAndGet();
         this.lastExecution = Instant.now();
      }

      void recordTaskCompleted() {
         this.activeTasks.decrementAndGet();
      }

      void recordTaskFailed() {
         this.activeTasks.decrementAndGet();
         this.failedTasks.incrementAndGet();
      }

      long getTotalTasks() {
         return this.totalTasks.get();
      }

      long getActiveTasks() {
         return this.activeTasks.get();
      }

      long getFailedTasks() {
         return this.failedTasks.get();
      }

      boolean hasActiveTasks() {
         return this.activeTasks.get() > 0L;
      }

      double getFairnessScore() {
         long total = this.totalTasks.get();
         if (total == 0L) {
            return 1.0;
         }

         double failureRate = (double)this.failedTasks.get() / total;
         double recencyBonus = Math.max(0.0, 1.0 - Duration.between(this.lastExecution, Instant.now()).toMillis() / 60000.0);
         return 1.0 / (total + recencyBonus - failureRate);
      }
   }

   public record ModStats(long totalTasks, long activeTasks, long failedTasks, double fairnessScore) {
   }

   public record ResourceRequirements(long estimatedMemoryBytes, int estimatedCpuUnits, boolean requiresGpu) {
   }

   private static class ScheduledTask<T> {
      final String modId;
      final String taskName;
      final Supplier<T> task;
      final IntelligentScheduler.TaskPriority priority;
      final IntelligentScheduler.ResourceRequirements requirements;
      final long sequenceNumber;

      ScheduledTask(
         String modId,
         String taskName,
         Supplier<T> task,
         IntelligentScheduler.TaskPriority priority,
         IntelligentScheduler.ResourceRequirements requirements,
         long sequenceNumber
      ) {
         this.modId = modId;
         this.taskName = taskName;
         this.task = task;
         this.priority = priority;
         this.requirements = requirements;
         this.sequenceNumber = sequenceNumber;
      }
   }

   public record SchedulingReport(
      long totalTasksScheduled,
      int queueSize,
      Map<String, IntelligentScheduler.ModStats> modStats,
      AutoHealthChecker.HealthStatus healthStatus,
      Instant lastHealthCheck,
      Duration timeSinceLastHealthCheck
   ) {
   }

   private static class TaskComparator implements Comparator<IntelligentScheduler.ScheduledTask<?>> {
      public int compare(IntelligentScheduler.ScheduledTask<?> t1, IntelligentScheduler.ScheduledTask<?> t2) {
         int priorityCompare = Integer.compare(t2.priority.getValue(), t1.priority.getValue());
         if (priorityCompare != 0) {
            return priorityCompare;
         }

         IntelligentScheduler.ModExecutionStats stats1 = IntelligentScheduler.INSTANCE.modStats.get(t1.modId);
         IntelligentScheduler.ModExecutionStats stats2 = IntelligentScheduler.INSTANCE.modStats.get(t2.modId);
         if (stats1 != null && stats2 != null) {
            double fairness1 = stats1.getFairnessScore();
            double fairness2 = stats2.getFairnessScore();
            int fairnessCompare = Double.compare(fairness1, fairness2);
            if (fairnessCompare != 0) {
               return fairnessCompare;
            }
         }

         return Long.compare(t1.sequenceNumber, t2.sequenceNumber);
      }
   }

   public enum TaskPriority {
      CRITICAL(4),
      HIGH(3),
      NORMAL(2),
      LOW(1);

      private final int value;

      TaskPriority(int value) {
         this.value = value;
      }

      public int getValue() {
         return this.value;
      }
   }
}
