package org.admany.quantified.core.common.async.core;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.DelayQueue;
import java.util.concurrent.Delayed;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.locks.LockSupport;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.admany.quantified.api.QuantifiedAPI;
import org.admany.quantified.core.common.async.task.PriorityTask;
import org.admany.quantified.core.common.async.task.PriorityTaskType;
import org.admany.quantified.core.common.async.task.TaskMetadata;
import org.admany.quantified.core.common.telemetry.TaskKindTelemetry;
import org.admany.quantified.core.common.threading.core.ThreadRole;
import org.admany.quantified.core.common.threading.core.WorkerClassLoaderContext;
import org.admany.quantified.core.common.threading.health.ThreadHealthMonitor;
import org.admany.quantified.core.common.threading.pool.ThreadPoolErrorHandler;
import org.admany.quantified.core.common.threading.pool.ThreadPoolStats;
import org.admany.quantified.core.common.threading.scaling.DynamicThreadScaler;
import org.admany.quantified.core.common.threading.scaling.SystemLoadMonitor;
import org.admany.quantified.core.common.util.TaskScheduler;

public final class PriorityScheduler {
   private static final Logger LOGGER = Logger.getLogger(PriorityScheduler.class.getName());
   private static final long DEFAULT_BACKGROUND_STALE_BASE_NANOS = TimeUnit.MILLISECONDS.toNanos(3000L);
   private static final long DEFAULT_BACKGROUND_STALE_OVERLOAD_NANOS = TimeUnit.MILLISECONDS.toNanos(1500L);
   private static final int AFFINITY_STEAL_THRESHOLD = Math.max(4, Integer.getInteger("quantified.scheduler.affinityStealThreshold", 8));
   private static final long FOREGROUND_IDLE_PARK_NANOS = TimeUnit.MILLISECONDS
      .toNanos(Math.max(10L, Long.getLong("quantified.scheduler.foregroundIdlePollMs", 50L)));
   private static final long BACKGROUND_IDLE_PARK_NANOS = TimeUnit.MILLISECONDS
      .toNanos(Math.max(20L, Long.getLong("quantified.scheduler.backgroundIdlePollMs", 100L)));
   private final PriorityScheduler.BucketedQueue foregroundBucket;
   private final PriorityScheduler.BucketedQueue backgroundBucket;
   private final PriorityScheduler.AffinityLane[] foregroundAffinityLanes;
   private final PriorityScheduler.AffinityLane[] backgroundAffinityLanes;
   private final ConcurrentHashMap<Long, PriorityTask> coalesceMap = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<Long, Boolean> promotedKeys = new ConcurrentHashMap<>();
   private final DelayQueue<PriorityScheduler.PromotionCandidate> promotionQueue = new DelayQueue<>();
   private final ExecutorService foregroundPool;
   private final ExecutorService backgroundPool;
   private final ScheduledExecutorService housekeeper;
   private final Duration promotionDelay;
   private final int queueBound;
   private final int initialForegroundWorkers;
   private final int initialBackgroundWorkers;
   private final int maxForegroundWorkers;
   private final int maxBackgroundWorkers;
   private final ThreadPoolErrorHandler errorHandler;
   private final DynamicThreadScaler scaler;
   private final AutoBatchController autoBatchController = new AutoBatchController();
   private final RuntimeAutoTuner runtimeAutoTuner = new RuntimeAutoTuner();
   private final AtomicInteger desiredForegroundWorkers = new AtomicInteger();
   private final AtomicInteger desiredBackgroundWorkers = new AtomicInteger();
   private final AtomicBoolean[] foregroundWorkerActive;
   private final AtomicBoolean[] backgroundWorkerActive;
   private final AtomicReference<Thread>[] foregroundWorkerThreads;
   private final AtomicReference<Thread>[] backgroundWorkerThreads;
   private volatile long runtimeBackgroundStaleBaseNanos = DEFAULT_BACKGROUND_STALE_BASE_NANOS;
   private volatile long runtimeBackgroundStaleOverloadNanos = DEFAULT_BACKGROUND_STALE_OVERLOAD_NANOS;
   private final AtomicBoolean running = new AtomicBoolean(false);
   private final AtomicLong tasksSubmitted = new AtomicLong();
   private final AtomicLong tasksExecuted = new AtomicLong();
   private final AtomicLong foregroundExecuted = new AtomicLong();
   private final AtomicLong backgroundExecuted = new AtomicLong();
   private final AtomicInteger droppedTasks = new AtomicInteger();
   private final LongAdder foregroundAffinityQueued = new LongAdder();
   private final LongAdder backgroundAffinityQueued = new LongAdder();
   private final AtomicLong duplicatesSuppressed = new AtomicLong();
   private final AtomicLong workerCrashes = new AtomicLong();

   public PriorityScheduler(int foregroundThreads, int backgroundThreads, Duration promotionDelay, int queueBound) {
      this(foregroundThreads, backgroundThreads, foregroundThreads, backgroundThreads, promotionDelay, queueBound, ThreadPoolErrorHandler.logging(LOGGER));
   }

   public PriorityScheduler(
      int foregroundThreads, int backgroundThreads, int maxForegroundThreads, int maxBackgroundThreads, Duration promotionDelay, int queueBound
   ) {
      this(foregroundThreads, backgroundThreads, maxForegroundThreads, maxBackgroundThreads, promotionDelay, queueBound, ThreadPoolErrorHandler.logging(LOGGER));
   }

   public PriorityScheduler(
      int foregroundThreads,
      int backgroundThreads,
      int maxForegroundThreads,
      int maxBackgroundThreads,
      Duration promotionDelay,
      int queueBound,
      ThreadPoolErrorHandler errorHandler
   ) {
      this.foregroundBucket = new PriorityScheduler.BucketedQueue();
      this.backgroundBucket = new PriorityScheduler.BucketedQueue();
      this.initialForegroundWorkers = Math.max(1, foregroundThreads);
      this.initialBackgroundWorkers = Math.max(1, backgroundThreads);
      this.maxForegroundWorkers = Math.max(this.initialForegroundWorkers, maxForegroundThreads);
      this.maxBackgroundWorkers = Math.max(this.initialBackgroundWorkers, maxBackgroundThreads);
      this.foregroundAffinityLanes = createAffinityLanes(this.maxForegroundWorkers);
      this.backgroundAffinityLanes = createAffinityLanes(this.maxBackgroundWorkers);
      this.foregroundWorkerActive = createWorkerSlots(this.maxForegroundWorkers);
      this.backgroundWorkerActive = createWorkerSlots(this.maxBackgroundWorkers);
      this.foregroundWorkerThreads = createWorkerThreadSlots(this.maxForegroundWorkers);
      this.backgroundWorkerThreads = createWorkerThreadSlots(this.maxBackgroundWorkers);
      this.errorHandler = Objects.requireNonNull(errorHandler, "errorHandler");
      this.scaler = new DynamicThreadScaler(this.maxForegroundWorkers, this.maxBackgroundWorkers, SystemLoadMonitor.isSmtCapable());
      this.desiredForegroundWorkers
         .set(resolveStartupWorkers("quantified.scheduler.startupForegroundWorkers", this.initialForegroundWorkers, this.maxForegroundWorkers));
      this.desiredBackgroundWorkers
         .set(resolveStartupWorkers("quantified.scheduler.startupBackgroundWorkers", this.initialBackgroundWorkers, this.maxBackgroundWorkers));
      AtomicInteger fgThreadCounter = new AtomicInteger(0);
      AtomicInteger bgThreadCounter = new AtomicInteger(0);
      this.foregroundPool = new ThreadPoolExecutor(
         0, this.maxForegroundWorkers, 15L, TimeUnit.SECONDS, new SynchronousQueue<>(), WorkerClassLoaderContext.wrap(r -> {
            Thread t = new Thread(r, "quantified-fg-" + fgThreadCounter.incrementAndGet());
            t.setDaemon(true);
            return t;
         })
      );
      this.backgroundPool = new ThreadPoolExecutor(
         0, this.maxBackgroundWorkers, 20L, TimeUnit.SECONDS, new SynchronousQueue<>(), WorkerClassLoaderContext.wrap(r -> {
            Thread t = new Thread(r, "quantified-bg-" + bgThreadCounter.incrementAndGet());
            t.setDaemon(true);
            return t;
         })
      );
      this.housekeeper = Executors.newSingleThreadScheduledExecutor(WorkerClassLoaderContext.wrap(r -> {
         Thread t = new Thread(r, "quantified-hk");
         t.setDaemon(true);
         return t;
      }));
      this.promotionDelay = Objects.requireNonNullElse(promotionDelay, Duration.ofMillis(250L));
      this.queueBound = Math.max(256, queueBound);
   }

   public void start() {
      if (this.running.compareAndSet(false, true)) {
         this.ensureWorkerCapacity();
         this.housekeeper.scheduleAtFixedRate(this::housekeeping, 200L, 200L, TimeUnit.MILLISECONDS);
      }
   }

   public void stop() {
      if (this.running.compareAndSet(true, false)) {
         this.foregroundPool.shutdownNow();
         this.backgroundPool.shutdownNow();
         this.housekeeper.shutdownNow();
         this.wakeAllWorkers();
      }
   }

   public void submit(PriorityTask task) {
      if (!this.running.get()) {
         LOGGER.log(Level.FINEST, "Scheduler not running, dropping task {0}", task);
         task.notifyDrop();
      } else {
         this.tasksSubmitted.incrementAndGet();
         if (QuantifiedAPI.isPrintDebugLogs()) {
            LOGGER.fine("[DEBUG] PriorityScheduler: Submitting task " + task.taskKey() + " to queue");
         }

         PriorityTask stored = this.coalesceMap
            .merge(task.taskKey(), task, (oldTask, newTask) -> (PriorityTask)(newTask.score() >= oldTask.score() ? newTask : oldTask));
         if (stored != task) {
            task.markSuperseded();
            this.duplicatesSuppressed.incrementAndGet();
            task.notifyDrop();
         } else {
            int queued = this.totalForegroundQueued() + this.totalBackgroundQueued();
            int uniquePending = this.coalesceMap.size();
            boolean critical = task.type() == PriorityTaskType.FOREGROUND || task.metadata() != null && task.metadata().gpuRequired() || task.score() >= 0.9;
            boolean routedForeground = this.shouldRouteForeground(task);
            if (this.shouldTrackPromotion(task, critical, routedForeground)) {
               this.promotedKeys.remove(task.taskKey());
               long promotionDelayNanos = this.promotionDelay.toNanos();
               this.promotionQueue.offer(new PriorityScheduler.PromotionCandidate(task.taskKey(), System.nanoTime() + promotionDelayNanos * 4L));
            } else {
               this.promotedKeys.remove(task.taskKey());
            }

            if (queued < this.queueBound && uniquePending <= this.queueBound || critical && queued < this.queueBound * 2) {
               if (routedForeground) {
                  if (this.totalForegroundQueued() >= this.queueBound && !critical) {
                     this.droppedTasks.incrementAndGet();
                     this.coalesceMap.remove(task.taskKey(), task);
                     task.notifyDrop();
                     return;
                  }

                  if (!this.routeToAffinityLane(task, true)) {
                     this.foregroundBucket.offer(task);
                  }

                  if (QuantifiedAPI.isPrintDebugLogs()) {
                     LOGGER.fine("[DEBUG] PriorityScheduler: Task " + task.taskKey() + " routed to foreground queue");
                  }
               } else {
                  if (this.totalBackgroundQueued() >= this.queueBound && !critical) {
                     this.droppedTasks.incrementAndGet();
                     this.coalesceMap.remove(task.taskKey(), task);
                     task.notifyDrop();
                     return;
                  }

                  if (!this.routeToAffinityLane(task, false)) {
                     this.backgroundBucket.offer(task);
                  }

                  if (QuantifiedAPI.isPrintDebugLogs()) {
                     LOGGER.fine("[DEBUG] PriorityScheduler: Task " + task.taskKey() + " routed to background queue");
                  }
               }

               this.wakeOneWorker(routedForeground);
               this.ensureWorkerCapacity();
            } else {
               this.droppedTasks.incrementAndGet();
               this.coalesceMap.remove(task.taskKey(), task);
               task.notifyDrop();
            }
         }
      }
   }

   private void foregroundLoop(int index) {
      this.foregroundWorkerThreads[index].set(Thread.currentThread());
      ThreadHealthMonitor.register(Thread.currentThread(), ThreadRole.FOREGROUND_WORKER);
      if (QuantifiedAPI.isPrintDebugLogs()) {
         LOGGER.fine("[DEBUG] PriorityScheduler: Foreground worker " + index + " started");
      }

      try {
         while (this.running.get()) {
            try {
               ThreadHealthMonitor.heartbeat(ThreadRole.FOREGROUND_WORKER);
               if (index >= this.desiredForegroundWorkers.get()) {
                  if (this.shouldRetireForegroundWorker(index)) {
                     break;
                  }

                  LockSupport.parkNanos(this, TimeUnit.MILLISECONDS.toNanos(50L));
               } else {
                  PriorityTask task = this.pollForegroundTask(index);
                  if (task == null) {
                     if (this.shouldRetireForegroundWorker(index)) {
                        break;
                     }

                     if (SystemLoadMonitor.currentSystemLoad() >= SystemLoadMonitor.maxCpuLoad()) {
                        Thread.yield();
                     }

                     LockSupport.parkNanos(this, FOREGROUND_IDLE_PARK_NANOS);
                  } else {
                     if (QuantifiedAPI.isPrintDebugLogs()) {
                        LOGGER.fine("[DEBUG] PriorityScheduler: Foreground worker " + index + " picked up task " + task.taskKey());
                     }

                     if (!task.isSuperseded()) {
                        PriorityTask current = this.coalesceMap.remove(task.taskKey());
                        if (current != null && current == task) {
                           this.promotedKeys.remove(task.taskKey());
                           int queueDepth = this.totalForegroundQueued() + this.totalBackgroundQueued();
                           if (this.shouldDropStale(current, true, queueDepth)) {
                              this.droppedTasks.incrementAndGet();
                              current.notifyDrop();
                           } else {
                              this.executeTask(current, this.foregroundExecuted, true);
                              int additional = this.autoBatchController
                                 .recommendedAdditional(
                                    true, this.totalForegroundQueued(), SystemLoadMonitor.currentSystemLoad(), SystemLoadMonitor.maxCpuLoad()
                                 );
                              int consumed = this.executeBatchFromAffinityLane(
                                 this.foregroundAffinityLanes[index], this.foregroundAffinityQueued, this.foregroundExecuted, additional, true
                              );
                              this.executeBatchFromBucket(this.foregroundBucket, this.foregroundExecuted, Math.max(0, additional - consumed), true);
                           }
                        }
                     }
                  }
               }
            } catch (Throwable t) {
               if (t instanceof InterruptedException) {
                  if (!this.running.get()) {
                     Thread.currentThread().interrupt();
                     break;
                  }
               } else {
                  LOGGER.log(Level.WARNING, "Foreground worker crash", t);
                  this.workerCrashes.incrementAndGet();
                  this.errorHandler.handle(ThreadRole.FOREGROUND_WORKER, t);
                  ThreadHealthMonitor.recordCrash(ThreadRole.FOREGROUND_WORKER, t);
               }
            }
         }
      } finally {
         this.foregroundWorkerThreads[index].set(null);
         this.foregroundWorkerActive[index].set(false);
         if (QuantifiedAPI.isPrintDebugLogs()) {
            LOGGER.fine("[DEBUG] PriorityScheduler: Foreground worker " + index + " stopped");
         }

         ThreadHealthMonitor.unregister(Thread.currentThread());
         if (this.running.get() && this.totalForegroundQueued() > 0) {
            this.ensureWorkerCapacity();
         }
      }
   }

   private void backgroundLoop(int index) {
      this.backgroundWorkerThreads[index].set(Thread.currentThread());
      ThreadHealthMonitor.register(Thread.currentThread(), ThreadRole.BACKGROUND_WORKER);
      if (QuantifiedAPI.isPrintDebugLogs()) {
         LOGGER.fine("[DEBUG] PriorityScheduler: Background worker " + index + " started");
      }

      try {
         while (this.running.get()) {
            try {
               ThreadHealthMonitor.heartbeat(ThreadRole.BACKGROUND_WORKER);
               if (index >= this.desiredBackgroundWorkers.get()) {
                  if (this.shouldRetireBackgroundWorker(index)) {
                     break;
                  }

                  LockSupport.parkNanos(this, TimeUnit.MILLISECONDS.toNanos(75L));
               } else {
                  PriorityTask task = this.pollBackgroundTask(index);
                  if (task == null) {
                     if (this.shouldRetireBackgroundWorker(index)) {
                        break;
                     }

                     if (SystemLoadMonitor.currentSystemLoad() >= SystemLoadMonitor.maxCpuLoad()) {
                        Thread.yield();
                     }

                     LockSupport.parkNanos(this, BACKGROUND_IDLE_PARK_NANOS);
                  } else {
                     if (QuantifiedAPI.isPrintDebugLogs()) {
                        LOGGER.fine("[DEBUG] PriorityScheduler: Background worker " + index + " picked up task " + task.taskKey());
                     }

                     if (!task.isSuperseded()) {
                        PriorityTask current = this.coalesceMap.remove(task.taskKey());
                        if (current != null && current == task) {
                           this.promotedKeys.remove(task.taskKey());
                           int queueDepth = this.totalForegroundQueued() + this.totalBackgroundQueued();
                           if (this.shouldDropStale(current, false, queueDepth)) {
                              this.droppedTasks.incrementAndGet();
                              current.notifyDrop();
                           } else {
                              this.executeTask(current, this.backgroundExecuted, false);
                              int additional = this.autoBatchController
                                 .recommendedAdditional(
                                    false, this.totalBackgroundQueued(), SystemLoadMonitor.currentSystemLoad(), SystemLoadMonitor.maxCpuLoad()
                                 );
                              int consumed = this.executeBatchFromAffinityLane(
                                 this.backgroundAffinityLanes[index], this.backgroundAffinityQueued, this.backgroundExecuted, additional, false
                              );
                              this.executeBatchFromBucket(this.backgroundBucket, this.backgroundExecuted, Math.max(0, additional - consumed), false);
                           }
                        }
                     }
                  }
               }
            } catch (Throwable t) {
               if (t instanceof InterruptedException) {
                  if (!this.running.get()) {
                     Thread.currentThread().interrupt();
                     break;
                  }
               } else {
                  LOGGER.log(Level.WARNING, "Background worker crash", t);
                  this.workerCrashes.incrementAndGet();
                  this.errorHandler.handle(ThreadRole.BACKGROUND_WORKER, t);
                  ThreadHealthMonitor.recordCrash(ThreadRole.BACKGROUND_WORKER, t);
               }
            }
         }
      } finally {
         this.backgroundWorkerThreads[index].set(null);
         this.backgroundWorkerActive[index].set(false);
         if (QuantifiedAPI.isPrintDebugLogs()) {
            LOGGER.fine("[DEBUG] PriorityScheduler: Background worker " + index + " stopped");
         }

         ThreadHealthMonitor.unregister(Thread.currentThread());
         if (this.running.get() && this.totalBackgroundQueued() > 0) {
            this.ensureWorkerCapacity();
         }
      }
   }

   private void executeTask(PriorityTask task, AtomicLong counter, boolean foregroundWorker) {
      long startNanos = System.nanoTime();

      try {
         if (QuantifiedAPI.isPrintDebugLogs()) {
            LOGGER.fine("[DEBUG] PriorityScheduler: Executing task " + task.taskKey());
         }

         TaskMetadata metadata = task.metadata();
         if (metadata != null && !metadata.gpuPreferred() && !metadata.gpuRequired()) {
            String affinity = metadata.affinityKey();
            if (affinity != null && !affinity.isBlank() && !TaskKindTelemetry.isInternalBatchName(affinity)) {
               TaskKindTelemetry.recordMultithreading(task.modId(), affinity);
            }
         }

         task.payload().run();
         counter.incrementAndGet();
         this.tasksExecuted.incrementAndGet();
         if (QuantifiedAPI.isPrintDebugLogs()) {
            LOGGER.fine("[DEBUG] PriorityScheduler: Task " + task.taskKey() + " completed successfully");
         }
      } catch (Throwable t) {
         LOGGER.log(Level.SEVERE, "Scheduled task failure", t);
      } finally {
         long duration = Math.max(0L, System.nanoTime() - startNanos);
         this.autoBatchController.recordExecution(foregroundWorker, duration);
      }
   }

   private boolean shouldRouteForeground(PriorityTask task) {
      double score = task.score();
      boolean prefersForeground = score >= 0.5 || task.type() == PriorityTaskType.FOREGROUND;
      TaskMetadata metadata = task.metadata();
      if (metadata != null) {
         String affinity = metadata.affinityKey();
         if (affinity != null && !affinity.isBlank()) {
            return prefersForeground;
         }
      }

      int fgSize = this.totalForegroundQueued();
      int bgSize = this.totalBackgroundQueued();
      if (prefersForeground && bgSize < fgSize) {
         return false;
      } else {
         return !prefersForeground && fgSize < bgSize ? true : prefersForeground;
      }
   }

   private void ensureWorkerCapacity() {
      if (this.running.get()) {
         this.ensureWorkers(this.foregroundWorkerActive, this.desiredForegroundWorkers.get(), this.foregroundPool, this::foregroundLoop, "foreground");
         this.ensureWorkers(this.backgroundWorkerActive, this.desiredBackgroundWorkers.get(), this.backgroundPool, this::backgroundLoop, "background");
      }
   }

   private void ensureWorkers(AtomicBoolean[] slots, int desired, ExecutorService pool, PriorityScheduler.WorkerLoop workerLoop, String role) {
      int target = Math.max(1, Math.min(desired, slots.length));

      for (int i = 0; i < target; i++) {
         AtomicBoolean active = slots[i];
         if (active.compareAndSet(false, true)) {
            int index = i;

            try {
               pool.submit(() -> workerLoop.run(index));
            } catch (RuntimeException e) {
               active.set(false);
               if (this.running.get()) {
                  LOGGER.log(Level.WARNING, "Failed to start " + role + " worker " + index, e);
                  this.workerCrashes.incrementAndGet();
               }
            }
         }
      }
   }

   private boolean shouldRetireForegroundWorker(int index) {
      return index >= this.desiredForegroundWorkers.get() && this.totalForegroundQueued() == 0;
   }

   private boolean shouldRetireBackgroundWorker(int index) {
      return index >= this.desiredBackgroundWorkers.get() && this.totalBackgroundQueued() == 0;
   }

   private void housekeeping() {
      ThreadHealthMonitor.heartbeat(ThreadRole.HOUSEKEEPER);

      PriorityScheduler.PromotionCandidate candidate;
      while ((candidate = this.promotionQueue.poll()) != null) {
         long key = candidate.taskKey;
         PriorityTask task = this.coalesceMap.get(key);
         if (task != null
            && !this.promotedKeys.containsKey(key)
            && !task.isSuperseded()
            && task.type() == PriorityTaskType.BACKGROUND
            && this.totalForegroundQueued() < Math.max(1, (int)(this.queueBound * 0.75))
            && this.promotedKeys.putIfAbsent(key, Boolean.TRUE) == null) {
            task.adjustScore(0.05);
            if (!this.routeToAffinityLane(task, true)) {
               this.foregroundBucket.offer(task);
            }

            this.wakeOneWorker(true);
         }
      }

      this.adjustScaling();
      this.ensureWorkerCapacity();
      this.applyRuntimeTuning();
   }

   private void executeBatchFromBucket(PriorityScheduler.BucketedQueue bucket, AtomicLong counter, int maxAdditional, boolean foregroundWorker) {
      if (maxAdditional > 0) {
         for (int i = 0; i < maxAdditional; i++) {
            PriorityTask next = bucket.poll();
            if (next == null) {
               return;
            }

            if (!next.isSuperseded()) {
               PriorityTask current = this.coalesceMap.remove(next.taskKey());
               if (current != null && current == next) {
                  this.promotedKeys.remove(next.taskKey());
                  int queueDepth = this.totalForegroundQueued() + this.totalBackgroundQueued();
                  if (this.shouldDropStale(current, foregroundWorker, queueDepth)) {
                     this.droppedTasks.incrementAndGet();
                     current.notifyDrop();
                  } else {
                     this.executeTask(current, counter, foregroundWorker);
                  }
               }
            }
         }
      }
   }

   private int executeBatchFromAffinityLane(
      PriorityScheduler.AffinityLane lane, LongAdder laneQueuedCounter, AtomicLong counter, int maxAdditional, boolean foregroundWorker
   ) {
      if (maxAdditional > 0 && lane != null) {
         int executed = 0;

         while (executed < maxAdditional) {
            PriorityTask next = this.pollAffinityLane(lane, laneQueuedCounter);
            if (next == null) {
               break;
            }

            if (!next.isSuperseded()) {
               PriorityTask current = this.coalesceMap.remove(next.taskKey());
               if (current != null && current == next) {
                  this.promotedKeys.remove(next.taskKey());
                  int queueDepth = this.totalForegroundQueued() + this.totalBackgroundQueued();
                  if (this.shouldDropStale(current, foregroundWorker, queueDepth)) {
                     this.droppedTasks.incrementAndGet();
                  } else {
                     this.executeTask(current, counter, foregroundWorker);
                     executed++;
                  }
               }
            }
         }

         return executed;
      } else {
         return 0;
      }
   }

   private boolean shouldDropStale(PriorityTask task, boolean foregroundWorker, int totalQueueDepth) {
      if (task != null && !foregroundWorker) {
         if (task.type() == PriorityTaskType.FOREGROUND) {
            return false;
         }

         TaskMetadata metadata = task.metadata();
         if (metadata != null && metadata.gpuRequired()) {
            return false;
         }

         if (totalQueueDepth < Math.max(24, this.queueBound / 3)) {
            return false;
         }

         long age = System.nanoTime() - task.enqueuedAtNanos();
         long staleThreshold = totalQueueDepth > this.queueBound ? this.runtimeBackgroundStaleOverloadNanos : this.runtimeBackgroundStaleBaseNanos;
         return age > staleThreshold;
      } else {
         return false;
      }
   }

   private void applyRuntimeTuning() {
      RuntimeAutoTuner.RuntimeTuning tuning = this.runtimeAutoTuner
         .maybeTune(
            this.totalForegroundQueued(),
            this.totalBackgroundQueued(),
            this.queueBound,
            this.droppedTasks.get(),
            this.workerCrashes.get(),
            SystemLoadMonitor.currentSystemLoad(),
            SystemLoadMonitor.maxCpuLoad()
         );
      if (tuning != null) {
         this.autoBatchController
            .applyRuntimeTuning(
               tuning.foregroundTargetNanos(), tuning.backgroundTargetNanos(), tuning.foregroundMaxAdditional(), tuning.backgroundMaxAdditional()
            );
         this.runtimeBackgroundStaleBaseNanos = tuning.staleBaseNanos();
         this.runtimeBackgroundStaleOverloadNanos = tuning.staleOverloadNanos();
         this.scaler.applyRuntimeTuning(tuning.foregroundThrottlePenalty(), tuning.backgroundThrottlePenalty(), tuning.healthyLoadBoost());
         TaskScheduler.applyRuntimeTuning(tuning.gpuUtilLimit(), tuning.gpuBatchTargetNanos());
      }
   }

   private void adjustScaling() {
      int foregroundQueued = this.totalForegroundQueued();
      int backgroundQueued = this.totalBackgroundQueued();
      double queuePressure = Math.min(1.0, (double)(foregroundQueued + backgroundQueued) / Math.max(1, this.queueBound));
      double systemLoad = SystemLoadMonitor.currentSystemLoad();
      DynamicThreadScaler.ScalingProfile profile = this.scaler.scale(foregroundQueued, backgroundQueued, queuePressure, systemLoad);
      this.desiredForegroundWorkers.set(profile.foregroundWorkers());
      this.desiredBackgroundWorkers.set(profile.backgroundWorkers());
   }

   public PriorityScheduler.SchedulerSnapshot snapshot() {
      int foregroundQueued = this.totalForegroundQueued();
      int backgroundQueued = this.totalBackgroundQueued();
      return new PriorityScheduler.SchedulerSnapshot(
         this.tasksSubmitted.get(),
         this.tasksExecuted.get(),
         this.foregroundExecuted.get(),
         this.backgroundExecuted.get(),
         this.duplicatesSuppressed.get(),
         this.droppedTasks.get(),
         this.coalesceMap.size(),
         foregroundQueued,
         backgroundQueued,
         this.workerCrashes.get(),
         this.desiredForegroundWorkers.get(),
         this.desiredBackgroundWorkers.get()
      );
   }

   public ThreadPoolStats stats() {
      PriorityScheduler.SchedulerSnapshot snapshot = this.snapshot();
      return new ThreadPoolStats(
         Instant.now(),
         snapshot.submitted(),
         snapshot.executed(),
         snapshot.foreground(),
         snapshot.background(),
         snapshot.suppressedDuplicates(),
         snapshot.dropped(),
         snapshot.coalesced(),
         snapshot.foregroundQueue(),
         snapshot.backgroundQueue(),
         snapshot.workerCrashes(),
         snapshot.desiredForegroundWorkers(),
         snapshot.desiredBackgroundWorkers()
      );
   }

   private PriorityTask pollForegroundTask(int workerIndex) {
      PriorityTask task = this.pollAffinityLane(this.foregroundAffinityLanes[workerIndex], this.foregroundAffinityQueued);
      if (task != null) {
         return task;
      }

      task = this.foregroundBucket.poll();
      return task != null
         ? task
         : this.tryStealAffinityTask(this.foregroundAffinityLanes, workerIndex, Math.max(1, this.desiredForegroundWorkers.get()), this.foregroundAffinityQueued);
   }

   private PriorityTask pollBackgroundTask(int workerIndex) {
      PriorityTask task = this.pollAffinityLane(this.backgroundAffinityLanes[workerIndex], this.backgroundAffinityQueued);
      if (task != null) {
         return task;
      }

      task = this.backgroundBucket.poll();
      return task != null
         ? task
         : this.tryStealAffinityTask(this.backgroundAffinityLanes, workerIndex, Math.max(1, this.desiredBackgroundWorkers.get()), this.backgroundAffinityQueued);
   }

   private boolean routeToAffinityLane(PriorityTask task, boolean foreground) {
      TaskMetadata metadata = task.metadata();
      if (metadata == null) {
         return false;
      }

      String affinity = metadata.affinityKey();
      if (affinity != null && !affinity.isBlank()) {
         PriorityScheduler.AffinityLane[] lanes = foreground ? this.foregroundAffinityLanes : this.backgroundAffinityLanes;
         if (lanes.length == 0) {
            return false;
         }

         int laneIndex = affinityLaneIndex(task.modId(), affinity, lanes.length);
         PriorityScheduler.AffinityLane lane = lanes[laneIndex];
         lane.deque.offerLast(task);
         lane.size.incrementAndGet();
         if (foreground) {
            this.foregroundAffinityQueued.increment();
         } else {
            this.backgroundAffinityQueued.increment();
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean shouldTrackPromotion(PriorityTask task, boolean critical, boolean routedForeground) {
      if (task != null && !critical && !routedForeground && task.type() == PriorityTaskType.BACKGROUND) {
         TaskMetadata metadata = task.metadata();
         return metadata == null || metadata.affinityKey().isBlank();
      } else {
         return false;
      }
   }

   private PriorityTask pollAffinityLane(PriorityScheduler.AffinityLane lane, LongAdder queuedCounter) {
      if (lane == null) {
         return null;
      }

      PriorityTask task = lane.deque.pollFirst();
      if (task != null) {
         lane.size.updateAndGet(current -> current > 0 ? current - 1 : 0);
         queuedCounter.decrement();
      }

      return task;
   }

   private PriorityTask tryStealAffinityTask(PriorityScheduler.AffinityLane[] lanes, int workerIndex, int activeWorkers, LongAdder queuedCounter) {
      if (lanes != null && lanes.length > 1) {
         int activeLaneCount = Math.max(1, Math.min(activeWorkers, lanes.length));

         for (int offset = 1; offset < lanes.length; offset++) {
            int targetIndex = (workerIndex + offset) % lanes.length;
            PriorityScheduler.AffinityLane lane = lanes[targetIndex];
            boolean inactiveLane = targetIndex >= activeLaneCount;
            if (lane != null && (inactiveLane || lane.size.get() >= AFFINITY_STEAL_THRESHOLD)) {
               PriorityTask stolen = lane.deque.pollLast();
               if (stolen != null) {
                  lane.size.updateAndGet(current -> current > 0 ? current - 1 : 0);
                  queuedCounter.decrement();
                  return stolen;
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private void wakeOneWorker(boolean foreground) {
      AtomicReference<Thread>[] threads = foreground ? this.foregroundWorkerThreads : this.backgroundWorkerThreads;

      for (AtomicReference<Thread> ref : threads) {
         Thread t = ref.get();
         if (t != null) {
            LockSupport.unpark(t);
            return;
         }
      }

      this.ensureWorkerCapacity();
   }

   private void wakeAllWorkers() {
      for (AtomicReference<Thread> ref : this.foregroundWorkerThreads) {
         Thread t = ref.get();
         if (t != null) {
            LockSupport.unpark(t);
         }
      }

      for (AtomicReference<Thread> ref : this.backgroundWorkerThreads) {
         Thread t = ref.get();
         if (t != null) {
            LockSupport.unpark(t);
         }
      }
   }

   private int totalForegroundQueued() {
      return this.foregroundBucket.size() + (int)Math.max(0L, this.foregroundAffinityQueued.sum());
   }

   private int totalBackgroundQueued() {
      return this.backgroundBucket.size() + (int)Math.max(0L, this.backgroundAffinityQueued.sum());
   }

   private static int resolveStartupWorkers(String propertyName, int initialWorkers, int maxWorkers) {
      int startupWorkers = Integer.getInteger(propertyName, 1);
      return Math.max(1, Math.min(maxWorkers, startupWorkers));
   }

   private static int murmur3Mix(int h) {
      h ^= h >>> 16;
      h *= -2048144789;
      h ^= h >>> 13;
      h *= -1028477387;
      return h ^ h >>> 16;
   }

   private static int affinityLaneIndex(String modId, String affinity, int laneCount) {
      int hash = murmur3Mix(31 * Objects.requireNonNullElse(modId, "").hashCode() + affinity.hashCode());
      return Math.floorMod(hash, laneCount);
   }

   private static PriorityScheduler.AffinityLane[] createAffinityLanes(int count) {
      int safeCount = Math.max(1, count);
      PriorityScheduler.AffinityLane[] lanes = new PriorityScheduler.AffinityLane[safeCount];

      for (int i = 0; i < safeCount; i++) {
         lanes[i] = new PriorityScheduler.AffinityLane();
      }

      return lanes;
   }

   private static AtomicBoolean[] createWorkerSlots(int count) {
      int safeCount = Math.max(1, count);
      AtomicBoolean[] slots = new AtomicBoolean[safeCount];

      for (int i = 0; i < safeCount; i++) {
         slots[i] = new AtomicBoolean(false);
      }

      return slots;
   }

   private static AtomicReference<Thread>[] createWorkerThreadSlots(int count) {
      int safeCount = Math.max(1, count);
      AtomicReference<Thread>[] slots = new AtomicReference[safeCount];

      for (int i = 0; i < safeCount; i++) {
         slots[i] = new AtomicReference<>(null);
      }

      return slots;
   }

   private static final class AffinityLane {
      private final ConcurrentLinkedDeque<PriorityTask> deque = new ConcurrentLinkedDeque<>();
      private final AtomicInteger size = new AtomicInteger(0);
   }

   private static final class BucketedQueue {
      private final ConcurrentLinkedQueue<PriorityTask> critical = new ConcurrentLinkedQueue<>();
      private final ConcurrentLinkedQueue<PriorityTask> high = new ConcurrentLinkedQueue<>();
      private final ConcurrentLinkedQueue<PriorityTask> normal = new ConcurrentLinkedQueue<>();
      private final AtomicInteger size = new AtomicInteger();

      void offer(PriorityTask task) {
         if (isCritical(task)) {
            this.critical.offer(task);
         } else if (task.score() >= 0.5) {
            this.high.offer(task);
         } else {
            this.normal.offer(task);
         }

         this.size.incrementAndGet();
      }

      PriorityTask poll() {
         PriorityTask task = this.critical.poll();
         if (task != null) {
            this.size.decrementAndGet();
            return task;
         } else {
            task = this.high.poll();
            if (task != null) {
               this.size.decrementAndGet();
               return task;
            } else {
               task = this.normal.poll();
               if (task != null) {
                  this.size.decrementAndGet();
                  return task;
               } else {
                  return null;
               }
            }
         }
      }

      int size() {
         return Math.max(0, this.size.get());
      }

      private static boolean isCritical(PriorityTask task) {
         return task.type() == PriorityTaskType.FOREGROUND || task.metadata() != null && task.metadata().gpuRequired() || task.score() >= 0.9;
      }
   }

   private static final class PromotionCandidate implements Delayed {
      final long taskKey;
      private final long promoteAtNanos;

      PromotionCandidate(long taskKey, long promoteAtNanos) {
         this.taskKey = taskKey;
         this.promoteAtNanos = promoteAtNanos;
      }

      @Override
      public long getDelay(TimeUnit unit) {
         return unit.convert(this.promoteAtNanos - System.nanoTime(), TimeUnit.NANOSECONDS);
      }

      public int compareTo(Delayed other) {
         return other instanceof PriorityScheduler.PromotionCandidate pc
            ? Long.compare(this.promoteAtNanos, pc.promoteAtNanos)
            : Long.compare(this.getDelay(TimeUnit.NANOSECONDS), other.getDelay(TimeUnit.NANOSECONDS));
      }
   }

   public record SchedulerSnapshot(
      long submitted,
      long executed,
      long foreground,
      long background,
      long suppressedDuplicates,
      long dropped,
      int coalesced,
      int foregroundQueue,
      int backgroundQueue,
      long workerCrashes,
      int desiredForegroundWorkers,
      int desiredBackgroundWorkers
   ) {
   }

   @FunctionalInterface
   private interface WorkerLoop {
      void run(int var1);
   }
}
