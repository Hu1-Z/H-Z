package org.admany.quantified.core.common.async.cpu;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.admany.quantified.api.model.ParallelTaskSpec;
import org.admany.quantified.core.common.async.core.PriorityScheduler;
import org.admany.quantified.core.common.async.task.PriorityTask;
import org.admany.quantified.core.common.async.task.PriorityTaskType;
import org.admany.quantified.core.common.async.task.TaskMetadata;
import org.admany.quantified.core.common.config.MultithreadingConfig;
import org.admany.quantified.core.common.parallel.ParallelTaskManager;
import org.admany.quantified.core.common.parallel.config.ParallelConfig;
import org.admany.quantified.core.common.parallel.policy.ParallelFailurePolicy;
import org.admany.quantified.core.common.telemetry.TaskKindTelemetry;

public final class CpuTaskDispatcher {
   private static final long MAX_BATCH_AGE_NANOS = TimeUnit.MILLISECONDS.toNanos(6L);
   private static final long MIN_FLUSH_DELAY_MILLIS = 2L;
   private static final long MAX_FLUSH_DELAY_MILLIS = 12L;
   private static final long BURST_WINDOW_NANOS = TimeUnit.MILLISECONDS.toNanos(20L);
   private static final AtomicLong BATCH_SEQUENCE = new AtomicLong(Long.MIN_VALUE);
   private final PriorityScheduler scheduler;
   private final ScheduledExecutorService flushExecutor;
   private final ConcurrentHashMap<String, CpuTaskDispatcher.BatchBucket> buckets = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, Long> recentArrivals = new ConcurrentHashMap<>();

   public CpuTaskDispatcher(PriorityScheduler scheduler, ScheduledExecutorService flushExecutor) {
      this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
      this.flushExecutor = Objects.requireNonNull(flushExecutor, "flushExecutor");
   }

   public boolean trySchedule(PriorityTask task) {
      TaskMetadata metadata = task.metadata();
      if (this.eligible(metadata) && !this.flushExecutor.isShutdown()) {
         String key = this.bucketKey(task, metadata);
         CpuTaskDispatcher.BatchBucket existing = this.buckets.get(key);
         long now = System.nanoTime();
         Long lastSeen = this.recentArrivals.put(key, now);
         boolean burst = lastSeen != null && now - lastSeen <= BURST_WINDOW_NANOS;
         if (existing == null && !this.shouldBatchNow() && !burst) {
            return false;
         }

         CpuTaskDispatcher.BatchBucket bucket = this.buckets.computeIfAbsent(key, CpuTaskDispatcher.BatchBucket::new);
         boolean flushNow;
         synchronized (bucket) {
            bucket.type = task.type();
            bucket.modId = task.modId();
            bucket.metadata = TaskMetadata.merge(bucket.metadata, metadata);
            bucket.tasks.addLast(task);
            bucket.size++;
            bucket.maxScore = Math.max(bucket.maxScore, task.score());
            if (bucket.size == 1) {
               bucket.firstEnqueueNanos = System.nanoTime();
            }

            flushNow = this.shouldFlush(bucket);
            if (!flushNow) {
               this.scheduleFlush(bucket);
            }
         }

         if (flushNow) {
            this.flush(bucket);
         }

         return true;
      } else {
         return false;
      }
   }

   public void shutdown() {
      for (CpuTaskDispatcher.BatchBucket bucket : new ArrayList<>(this.buckets.values())) {
         this.flush(bucket);
      }
   }

   private boolean eligible(TaskMetadata metadata) {
      if (metadata == null) {
         return false;
      } else if (!metadata.batchable()) {
         return false;
      } else {
         return !metadata.gpuPreferred() && !metadata.gpuRequired() ? !metadata.affinityKey().isEmpty() : false;
      }
   }

   private boolean shouldBatchNow() {
      PriorityScheduler.SchedulerSnapshot snapshot = this.scheduler.snapshot();
      int queued = snapshot.foregroundQueue() + snapshot.backgroundQueue();
      int threshold = Math.max(64, this.resolveQueueThreshold());
      return queued >= threshold;
   }

   private int resolveQueueThreshold() {
      if (MultithreadingConfig.CONFIG == null) {
         return 256;
      }

      int configured = Math.max(1, MultithreadingConfig.CONFIG.taskQueueSize);
      return Math.max(128, (int)Math.ceil(configured * 0.6));
   }

   private String bucketKey(PriorityTask task, TaskMetadata metadata) {
      String affinity = metadata.affinityKey().isEmpty() ? "__default" : metadata.affinityKey();
      return task.modId() + "|" + task.type().name() + "|" + affinity;
   }

   private boolean shouldFlush(CpuTaskDispatcher.BatchBucket bucket) {
      TaskMetadata metadata = bucket.metadata;
      if (metadata == null) {
         return true;
      }

      if (!metadata.batchable()) {
         return true;
      }

      if (bucket.size >= metadata.maximumBatchSize()) {
         return true;
      }

      if (bucket.size >= metadata.preferredBatchSize()) {
         return true;
      }

      long age = bucket.firstEnqueueNanos == 0L ? 0L : System.nanoTime() - bucket.firstEnqueueNanos;
      return age >= MAX_BATCH_AGE_NANOS;
   }

   private void scheduleFlush(CpuTaskDispatcher.BatchBucket bucket) {
      if (bucket.flushFuture == null) {
         long delay = this.computeDelayMillis(bucket.metadata);
         bucket.flushFuture = this.flushExecutor.schedule(() -> this.flush(bucket), delay, TimeUnit.MILLISECONDS);
      }
   }

   private long computeDelayMillis(TaskMetadata metadata) {
      if (metadata == null) {
         return 2L;
      }

      double cost = Math.max(0.5, metadata.estimatedCost());
      long delay = (long)Math.ceil(cost);
      if (delay < 2L) {
         delay = 2L;
      }

      if (delay > 12L) {
         delay = 12L;
      }

      return delay;
   }

   private void flush(CpuTaskDispatcher.BatchBucket bucket) {
      List<PriorityTask> drained;
      TaskMetadata metadataSnapshot;
      PriorityTaskType type;
      String modId;
      double scoreSnapshot;
      synchronized (bucket) {
         if (bucket.tasks.isEmpty()) {
            this.cancelFlush(bucket);
            this.buckets.remove(bucket.key, bucket);
            return;
         }

         drained = new ArrayList<>(bucket.tasks);
         bucket.tasks.clear();
         metadataSnapshot = bucket.metadata;
         type = bucket.type;
         modId = bucket.modId;
         scoreSnapshot = bucket.maxScore;
         bucket.size = 0;
         bucket.maxScore = 0.0;
         bucket.metadata = TaskMetadata.DEFAULT;
         bucket.firstEnqueueNanos = 0L;
         this.cancelFlush(bucket);
      }

      this.buckets.remove(bucket.key, bucket);
      if (!drained.isEmpty()) {
         TaskMetadata finalMetadata = metadataSnapshot;
         long batchKey = BATCH_SEQUENCE.getAndIncrement();
         List<PriorityTask> batchTasks = List.copyOf(drained);
         String batchModId = modId;
         TaskMetadata effectiveMetadata = finalMetadata == null ? TaskMetadata.DEFAULT : finalMetadata;
         String affinity = effectiveMetadata.affinityKey();
         TaskKindTelemetry.recordBatch(batchModId, affinity, batchTasks.size());
         String internalAffinity = "__cpu_batch__:" + (affinity.isEmpty() ? "tasks" : affinity);
         TaskMetadata batchMetadata = effectiveMetadata.toBuilder().batchable(false).affinityKey(internalAffinity).build();
         Runnable payload = () -> this.executeBatch(batchModId, batchTasks, batchMetadata, batchKey);
         PriorityTask batchTask = new PriorityTask(batchKey, type, scoreSnapshot, payload, batchMetadata, modId);
         this.scheduler.submit(batchTask);
      }
   }

   private void cancelFlush(CpuTaskDispatcher.BatchBucket bucket) {
      ScheduledFuture<?> future = bucket.flushFuture;
      if (future != null) {
         future.cancel(false);
         bucket.flushFuture = null;
      }
   }

   private void executeBatch(String modId, List<PriorityTask> tasks, TaskMetadata metadata, long batchKey) {
      String affinity = metadata != null ? metadata.affinityKey() : "";
      String taskName = "__cpu_batch__:" + (affinity.isEmpty() ? "tasks" : affinity);
      ParallelTaskSpec<PriorityTask, Void, Void> spec = new ParallelTaskSpec<>(modId, taskName, batchKey, () -> tasks, task -> {
         TaskKindTelemetry.recordParallel(task.modId(), this.describeTaskName(task));

         try {
            task.payload().run();
            return CompletableFuture.completedFuture(null);
         } catch (Throwable t) {
            CompletableFuture<Void> failed = new CompletableFuture<>();
            failed.completeExceptionally(t);
            return failed;
         }
      }, results -> null, null, ParallelFailurePolicy.BEST_EFFORT, Math.min(tasks.size(), ParallelConfig.maxThreads()), null);
      ParallelTaskManager.submit(spec).whenComplete((ignored, throwable) -> {});
   }

   private String describeTaskName(PriorityTask task) {
      TaskMetadata metadata = task.metadata();
      String name = metadata != null ? metadata.affinityKey() : "";
      if (name == null || name.isBlank()) {
         return "unknown-task";
      } else {
         return TaskKindTelemetry.isInternalBatchName(name) ? "batched-cpu" : name;
      }
   }

   private static final class BatchBucket {
      final String key;
      final ArrayDeque<PriorityTask> tasks = new ArrayDeque<>();
      TaskMetadata metadata = TaskMetadata.DEFAULT;
      PriorityTaskType type = PriorityTaskType.BACKGROUND;
      String modId = "";
      int size;
      double maxScore;
      long firstEnqueueNanos;
      ScheduledFuture<?> flushFuture;

      BatchBucket(String key) {
         this.key = key;
      }
   }
}
