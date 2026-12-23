package org.admany.quantified.core.common.parallel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Consumer;
import java.util.function.Function;
import org.admany.quantified.api.model.ParallelTaskSpec;
import org.admany.quantified.api.parallel.ParallelSliceCachePolicy;
import org.admany.quantified.core.common.async.core.AsyncManager;
import org.admany.quantified.core.common.async.task.PriorityTaskType;
import org.admany.quantified.core.common.async.task.TaskMetadata;
import org.admany.quantified.core.common.parallel.cache.ParallelResultCache;
import org.admany.quantified.core.common.parallel.config.ParallelConfig;
import org.admany.quantified.core.common.parallel.executor.ParallelScheduler;
import org.admany.quantified.core.common.parallel.metrics.ParallelMetrics;
import org.admany.quantified.core.common.parallel.policy.ParallelFailurePolicy;
import org.admany.quantified.core.common.parallel.throttle.ParallelBackpressure;
import org.admany.quantified.core.common.parallel.throttle.ParallelModTracker;
import org.admany.quantified.core.common.telemetry.TaskKindTelemetry;

public final class ParallelTaskManager {
   private static final int INLINE_SYNC_THRESHOLD = Math.max(256, Integer.getInteger("quantified.parallel.inlineThreshold", 8192));

   private ParallelTaskManager() {
   }

   public static <S, R, O> CompletableFuture<O> submit(ParallelTaskSpec<S, R, O> spec) {
      return spec.hasDirectSliceExecutor() ? submitUnifiedSync(spec) : submitLegacy(spec);
   }

   private static <S, R, O> CompletableFuture<O> submitUnifiedSync(ParallelTaskSpec<S, R, O> spec) {
      List<S> slices = spec.sliceSupplier().get();
      if (slices.isEmpty()) {
         O value = spec.reducer().apply(List.of());
         return CompletableFuture.completedFuture(value);
      }

      if (!TaskKindTelemetry.isInternalBatchName(spec.taskName())) {
         TaskKindTelemetry.recordParallel(spec.modId(), spec.taskName());
      }

      ParallelMetrics.recordSubmission(spec.modId(), slices.size());
      int jobParallelism = Math.max(1, Math.min(spec.maxParallelism(), ParallelConfig.maxThreads()));
      int workerCount = Math.min(jobParallelism, slices.size());
      if (slices.size() > INLINE_SYNC_THRESHOLD && workerCount > 1) {
         Object[] results = new Object[slices.size()];
         AtomicBoolean failFast = new AtomicBoolean(false);
         AtomicReference<Throwable> firstFailure = new AtomicReference<>();
         AtomicBoolean resultCompleted = new AtomicBoolean(false);
         AtomicInteger cursor = new AtomicInteger(0);
         Semaphore modSemaphore = ParallelModTracker.semaphore(spec.modId());
         CompletableFuture<O> result = new CompletableFuture<>();
         AtomicInteger activeWorkers = new AtomicInteger(workerCount);
         ParallelTaskManager.BatchSizing sizing = resolveBatchSizing(slices.size(), workerCount);
         Function<S, R> directExecutor = spec.directSliceExecutor();
         ParallelSliceCachePolicy<S, R> cachePolicy = spec.cachePolicy();
         Consumer<R> listener = spec.sliceListener();
         ParallelFailurePolicy failurePolicy = spec.failurePolicy();
         String affinityPrefix = taskAffinity(spec.taskName());
         Runnable tryFinish = () -> {
            if (activeWorkers.get() == 0 && resultCompleted.compareAndSet(false, true)) {
               if (failFast.get()) {
                  Throwable failure = firstFailure.get();
                  result.completeExceptionally(failure != null ? failure : new IllegalStateException("Parallel batch failed"));
               } else {
                  try {
                     List<R> collected = new ArrayList<>(results.length);

                     for (Object entry : results) {
                        R cast = (R)entry;
                        collected.add(cast);
                     }

                     result.complete(spec.reducer().apply(collected));
                  } catch (Throwable t) {
                     result.completeExceptionally(t);
                  }
               }
            }
         };

         for (int workerIndex = 0; workerIndex < workerCount; workerIndex++) {
            int shard = workerIndex;
            TaskMetadata metadata = TaskMetadata.builder().batchable(false).affinityKey(affinityPrefix + "|w" + shard).build();
            AsyncManager.submitDirect(
               spec.taskKey() ^ -7046029254386353131L + workerIndex,
               PriorityTaskType.BUILDING,
               PriorityTaskType.BUILDING.defaultScore(),
               () -> {
                  runUnifiedWorker(
                     spec, slices, results, cursor, modSemaphore, failFast, firstFailure, directExecutor, cachePolicy, listener, failurePolicy, sizing.max()
                  );
                  if (activeWorkers.decrementAndGet() == 0) {
                     tryFinish.run();
                  }

                  return null;
               },
               true,
               spec.modId(),
               metadata
            );
         }

         return result;
      } else {
         return submitUnifiedInline(spec, slices);
      }
   }

   private static <S, R, O> CompletableFuture<O> submitUnifiedInline(ParallelTaskSpec<S, R, O> spec, List<S> slices) {
      Object[] results = new Object[slices.size()];
      ParallelSliceCachePolicy<S, R> cachePolicy = spec.cachePolicy();
      Consumer<R> listener = spec.sliceListener();
      Function<S, R> directExecutor = spec.directSliceExecutor();
      int successes = 0;

      for (int index = 0; index < slices.size(); index++) {
         S slice = slices.get(index);

         try {
            R value = cachePolicy != null ? ParallelResultCache.tryLoad(spec, cachePolicy, slice) : null;
            if (value == null) {
               value = directExecutor.apply(slice);
               if (cachePolicy != null) {
                  ParallelResultCache.store(spec, cachePolicy, slice, value);
               }
            }

            results[index] = value;
            if (listener != null) {
               try {
                  listener.accept(value);
               } catch (Throwable var13) {
               }
            }

            successes++;
         } catch (Throwable throwable) {
            if (spec.failurePolicy() == ParallelFailurePolicy.FAIL_FAST) {
               CompletableFuture<O> failed = new CompletableFuture<>();
               failed.completeExceptionally(throwable);
               return failed;
            }
         }
      }

      ParallelMetrics.recordDispatch(spec.modId(), slices.size());
      ParallelMetrics.recordCompletion(spec.modId(), successes, Math.max(0, slices.size() - successes));

      try {
         List<R> collected = new ArrayList<>(results.length);

         for (Object entry : results) {
            R cast = (R)entry;
            collected.add(cast);
         }

         return CompletableFuture.completedFuture(spec.reducer().apply(collected));
      } catch (Throwable throwable) {
         CompletableFuture<O> failed = new CompletableFuture<>();
         failed.completeExceptionally(throwable);
         return failed;
      }
   }

   static <S, R, O> CompletableFuture<O> submitLegacy(ParallelTaskSpec<S, R, O> spec) {
      final List<S> slices = spec.sliceSupplier().get();
      if (slices.isEmpty()) {
         O value = spec.reducer().apply(List.of());
         return CompletableFuture.completedFuture(value);
      }

      if (!TaskKindTelemetry.isInternalBatchName(spec.taskName())) {
         TaskKindTelemetry.recordParallel(spec.modId(), spec.taskName());
      }

      ParallelMetrics.recordSubmission(spec.modId(), slices.size());
      final ExecutorService executor = ParallelScheduler.executor();
      int jobParallelism = Math.max(1, Math.min(spec.maxParallelism(), ParallelConfig.maxThreads()));
      int workerCount = Math.min(jobParallelism, slices.size());
      final ParallelTaskManager.BatchSizing sizing = resolveBatchSizing(slices.size(), workerCount);
      final ParallelTaskManager.AdaptiveBatchSizer adaptiveBatchSizer = new ParallelTaskManager.AdaptiveBatchSizer(
         sizing.initial(), sizing.min(), sizing.max(), sizing.targetNanos()
      );
      final Object[] results = new Object[slices.size()];
      final AtomicBoolean failFast = new AtomicBoolean(false);
      final AtomicReference<Throwable> firstFailure = new AtomicReference<>();
      final AtomicBoolean resultCompleted = new AtomicBoolean(false);
      final AtomicInteger cursor = new AtomicInteger(0);
      final Semaphore modSemaphore = ParallelModTracker.semaphore(spec.modId());
      final CompletableFuture<O> result = new CompletableFuture<>();
      final AtomicInteger remaining = new AtomicInteger(slices.size());

      class BatchPump implements Runnable {
         private final int[] indices = new int[sizing.max()];
         private final Object[] pending = new Object[sizing.max()];
         private final int minBackoffMs = Math.max(1, Integer.getInteger("quantified.parallel.backoffMs", 4));
         private final int maxBackoffMs = Math.max(this.minBackoffMs, Integer.getInteger("quantified.parallel.backoffMaxMs", 50));
         private int backoffMs = this.minBackoffMs;

         @Override
         public void run() {
            if (!failFast.get()) {
               int currentBatchSize = adaptiveBatchSizer.size();
               int permittedBatchSize = ParallelTaskManager.resolvePermittedBatchSize(currentBatchSize, modSemaphore);
               if (permittedBatchSize <= 0) {
                  this.rescheduleWithBackoff();
               } else if (!ParallelTaskManager.tryAcquirePermits(modSemaphore, permittedBatchSize)) {
                  this.rescheduleWithBackoff();
               } else {
                  this.resetBackoff();
                  int start = cursor.getAndAdd(permittedBatchSize);
                  if (start >= slices.size()) {
                     ParallelTaskManager.releasePermits(modSemaphore, permittedBatchSize);
                  } else {
                     int end = Math.min(slices.size(), start + permittedBatchSize);
                     int acquiredPermits = end - start;
                     if (acquiredPermits <= 0) {
                        ParallelTaskManager.releasePermits(modSemaphore, permittedBatchSize);
                     } else {
                        if (acquiredPermits < permittedBatchSize) {
                           ParallelTaskManager.releasePermits(modSemaphore, permittedBatchSize - acquiredPermits);
                        }

                        if (failFast.get()) {
                           this.recordSkippedBatch(end - start);
                           ParallelTaskManager.releasePermits(modSemaphore, acquiredPermits);
                        } else {
                           int pendingCount = 0;
                           int cachedCount = 0;

                           for (int i = start; i < end; i++) {
                              if (failFast.get()) {
                                 this.recordSkippedBatch(end - i);
                                 break;
                              }

                              S slice = slices.get(i);
                              if (cachePolicy != null) {
                                 R cached = ParallelResultCache.tryLoad(spec, cachePolicy, slice);
                                 if (cached != null) {
                                    results[i] = cached;
                                    if (listener != null) {
                                       try {
                                          listener.accept(cached);
                                       } catch (Throwable var20) {
                                       }
                                    }

                                    cachedCount++;
                                    continue;
                                 }
                              }

                              this.indices[pendingCount] = i;
                              this.pending[pendingCount] = slice;
                              pendingCount++;
                           }

                           if (acquiredPermits > pendingCount) {
                              ParallelTaskManager.releasePermits(modSemaphore, acquiredPermits - pendingCount);
                           }

                           int cachedCountFinal = cachedCount;
                           int pendingCountFinal = pendingCount;
                           if (pendingCountFinal == 0) {
                              if (cachedCountFinal > 0) {
                                 ParallelMetrics.recordCompletion(spec.modId(), cachedCountFinal, 0);
                                 if (remaining.addAndGet(-cachedCountFinal) == 0) {
                                    tryFinish.run();
                                 }
                              }

                              if (!failFast.get()) {
                                 executor.execute(this);
                              }
                           } else if (failFast.get()) {
                              this.recordBatchFailure(cachedCountFinal, pendingCountFinal, null);
                           } else {
                              ParallelMetrics.recordDispatch(spec.modId(), pendingCountFinal);
                              long batchStartNanos = System.nanoTime();
                              AtomicInteger batchRemaining = new AtomicInteger(pendingCountFinal);
                              AtomicInteger batchSuccess = new AtomicInteger();
                              AtomicInteger batchFailure = new AtomicInteger();

                              for (int i = 0; i < pendingCountFinal; i++) {
                                 if (failFast.get() && failurePolicy == ParallelFailurePolicy.FAIL_FAST) {
                                    int skipped = pendingCountFinal - i;

                                    for (int j = i; j < pendingCountFinal; j++) {
                                       results[this.indices[j]] = null;
                                    }

                                    batchFailure.addAndGet(skipped);
                                    if (batchRemaining.addAndGet(-skipped) == 0) {
                                       this.finishBatch(cachedCountFinal, pendingCountFinal, batchSuccess, batchFailure, batchStartNanos);
                                    }
                                    break;
                                 }

                                 int index = this.indices[i];
                                 S slice = (S)this.pending[i];

                                 CompletableFuture<R> sliceFuture;
                                 try {
                                    sliceFuture = spec.sliceExecutor().apply(slice);
                                    if (sliceFuture == null) {
                                       throw new IllegalStateException("Slice executor returned null future");
                                    }
                                 } catch (Throwable throwable) {
                                    results[index] = null;
                                    batchFailure.incrementAndGet();
                                    if (failurePolicy == ParallelFailurePolicy.FAIL_FAST) {
                                       ParallelTaskManager.triggerFailFast(
                                          spec, throwable, failFast, firstFailure, resultCompleted, result, remaining, cursor, slices.size()
                                       );
                                    }

                                    if (batchRemaining.decrementAndGet() == 0) {
                                       this.finishBatch(cachedCountFinal, pendingCountFinal, batchSuccess, batchFailure, batchStartNanos);
                                    }
                                    continue;
                                 }

                                 sliceFuture.whenComplete(
                                    (value, error) -> {
                                       if (error != null) {
                                          results[index] = null;
                                          batchFailure.incrementAndGet();
                                          if (failurePolicy == ParallelFailurePolicy.FAIL_FAST) {
                                             ParallelTaskManager.triggerFailFast(
                                                spec, error, failFast, firstFailure, resultCompleted, result, remaining, cursor, slices.size()
                                             );
                                          }
                                       } else {
                                          results[index] = value;
                                          batchSuccess.incrementAndGet();
                                          if (cachePolicy != null) {
                                             ParallelResultCache.store(spec, cachePolicy, slice, (R)value);
                                          }

                                          if (listener != null) {
                                             try {
                                                listener.accept((R)value);
                                             } catch (Throwable var25x) {
                                             }
                                          }
                                       }

                                       if (batchRemaining.decrementAndGet() == 0) {
                                          this.finishBatch(cachedCountFinal, pendingCountFinal, batchSuccess, batchFailure, batchStartNanos);
                                       }
                                    }
                                 );
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         private void finishBatch(int cachedCount, int pendingCount, AtomicInteger batchSuccess, AtomicInteger batchFailure, long batchStartNanos) {
            modSemaphore.release(pendingCount);
            ParallelBackpressure.release(pendingCount);
            int successes = cachedCount + batchSuccess.get();
            int failures = batchFailure.get();
            ParallelMetrics.recordCompletion(spec.modId(), successes, failures);
            adaptiveBatchSizer.update(System.nanoTime() - batchStartNanos);
            if (remaining.addAndGet(-(cachedCount + pendingCount)) == 0) {
               tryFinish.run();
            }

            if (!failFast.get()) {
               executor.execute(this);
            }
         }

         private void recordBatchFailure(int cachedCount, int pendingCount, Throwable error) {
            ParallelTaskManager.releasePermits(modSemaphore, pendingCount);

            for (int i = 0; i < pendingCount; i++) {
               results[this.indices[i]] = null;
            }

            if (failurePolicy == ParallelFailurePolicy.FAIL_FAST && error != null) {
               ParallelTaskManager.triggerFailFast(spec, error, failFast, firstFailure, resultCompleted, result, remaining, cursor, slices.size());
            }

            ParallelMetrics.recordCompletion(spec.modId(), cachedCount, pendingCount);
            if (remaining.addAndGet(-(cachedCount + pendingCount)) == 0) {
               tryFinish.run();
            }
         }

         private void recordSkippedBatch(int count) {
            if (count > 0) {
               ParallelMetrics.recordCompletion(spec.modId(), 0, count);
               if (remaining.addAndGet(-count) == 0) {
                  tryFinish.run();
               }
            }
         }

         private void rescheduleWithBackoff() {
            if (!failFast.get()) {
               ParallelMetrics.recordRejection();
               int delay = this.backoffMs;
               this.backoffMs = Math.min(this.maxBackoffMs, this.backoffMs * 2);
               CompletableFuture.delayedExecutor(delay, TimeUnit.MILLISECONDS, executor).execute(this);
            }
         }

         private void resetBackoff() {
            this.backoffMs = this.minBackoffMs;
         }
      }

      final Runnable tryFinish = () -> {
         if (remaining.get() == 0) {
            if (resultCompleted.compareAndSet(false, true)) {
               if (failFast.get()) {
                  Throwable failure = firstFailure.get();
                  result.completeExceptionally(failure != null ? failure : new IllegalStateException("Parallel batch failed"));
               } else {
                  try {
                     List<R> collected = new ArrayList<>(results.length);

                     for (Object entry : results) {
                        R cast = (R)entry;
                        collected.add(cast);
                     }

                     result.complete(spec.reducer().apply(collected));
                  } catch (Throwable t) {
                     result.completeExceptionally(t);
                  }
               }
            }
         }
      };
      final ParallelSliceCachePolicy<S, R> cachePolicy = spec.cachePolicy();
      final Consumer<R> listener = spec.sliceListener();
      final ParallelFailurePolicy failurePolicy = spec.failurePolicy();

      for (int i = 0; i < workerCount; i++) {
         executor.execute(new BatchPump());
      }

      return result;
   }

   private static <S, R, O> void runUnifiedWorker(
      ParallelTaskSpec<S, R, O> spec,
      List<S> slices,
      Object[] results,
      AtomicInteger cursor,
      Semaphore modSemaphore,
      AtomicBoolean failFast,
      AtomicReference<Throwable> firstFailure,
      Function<S, R> directExecutor,
      ParallelSliceCachePolicy<S, R> cachePolicy,
      Consumer<R> listener,
      ParallelFailurePolicy failurePolicy,
      int maxBatchSize
   ) {
      int batchSize = Math.max(1, maxBatchSize);

      while (!failFast.get()) {
         int permits = acquirePermits(modSemaphore, batchSize);
         if (permits <= 0) {
            break;
         }

         int start = cursor.getAndAdd(permits);
         if (start >= slices.size()) {
            releasePermits(modSemaphore, permits);
            break;
         }

         int end = Math.min(slices.size(), start + permits);
         int actualPermits = end - start;
         if (actualPermits <= 0) {
            releasePermits(modSemaphore, permits);
            break;
         }

         if (actualPermits < permits) {
            releasePermits(modSemaphore, permits - actualPermits);
         }

         int successes = 0;
         int failures = 0;
         int index = start;

         while (true) {
            if (index < end) {
               if (!failFast.get()) {
                  S slice = slices.get(index);

                  try {
                     R value = cachePolicy != null ? ParallelResultCache.tryLoad(spec, cachePolicy, slice) : null;
                     if (value == null) {
                        value = directExecutor.apply(slice);
                        if (cachePolicy != null) {
                           ParallelResultCache.store(spec, cachePolicy, slice, value);
                        }
                     }

                     results[index] = value;
                     if (listener != null) {
                        try {
                           listener.accept(value);
                        } catch (Throwable var23) {
                        }
                     }

                     successes++;
                  } catch (Throwable throwable) {
                     results[index] = null;
                     failures++;
                     if (failurePolicy == ParallelFailurePolicy.FAIL_FAST) {
                        firstFailure.compareAndSet(null, throwable);
                        failFast.set(true);
                     }
                  }

                  index++;
                  continue;
               }

               failures += end - index;
            }

            ParallelMetrics.recordDispatch(spec.modId(), actualPermits);
            ParallelMetrics.recordCompletion(spec.modId(), successes, failures);
            modSemaphore.release(actualPermits);
            ParallelBackpressure.release(actualPermits);
            break;
         }
      }
   }

   private static int acquirePermits(Semaphore modSemaphore, int desired) {
      int attempts = 0;
      int target = Math.max(1, desired);

      while (attempts++ < 32) {
         int allowed = resolvePermittedBatchSize(target, modSemaphore);
         if (allowed > 0 && tryAcquirePermits(modSemaphore, allowed)) {
            return allowed;
         }

         ParallelMetrics.recordRejection();
         LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(Math.min(8, attempts)));
      }

      return 0;
   }

   private static String taskAffinity(String taskName) {
      return taskName != null && !taskName.isBlank() ? "parallel|" + taskName.trim().toLowerCase().replace(' ', '_') : "parallel|default";
   }

   private static int resolveBatchSize(int sliceCount, int workers) {
      if (sliceCount > 0 && workers > 0) {
         int min = Math.max(1, Integer.getInteger("quantified.parallel.batchMin", 8));
         int max = Math.max(min, Integer.getInteger("quantified.parallel.batchMax", 256));
         int base = Math.max(1, sliceCount / workers);
         return Math.min(sliceCount, Math.min(max, Math.max(min, base)));
      } else {
         return 1;
      }
   }

   private static ParallelTaskManager.BatchSizing resolveBatchSizing(int sliceCount, int workers) {
      int min = Math.max(1, Integer.getInteger("quantified.parallel.batchMin", 8));
      int max = Math.max(min, Integer.getInteger("quantified.parallel.batchMax", 256));
      long targetMs = Math.max(1L, Long.getLong("quantified.parallel.batchTargetMs", 4L));
      int initial = resolveBatchSize(sliceCount, workers);
      return new ParallelTaskManager.BatchSizing(initial, min, max, targetMs * 1000000L);
   }

   private static int resolvePermittedBatchSize(int desired, Semaphore modSemaphore) {
      if (desired <= 0) {
         return 0;
      }

      int modAvailable = Math.max(0, modSemaphore.availablePermits());
      int globalAvailable = Math.max(0, ParallelBackpressure.availablePermits());
      int allowed = Math.min(desired, Math.min(modAvailable, globalAvailable));
      return Math.max(0, allowed);
   }

   private static boolean tryAcquirePermits(Semaphore modSemaphore, int permits) {
      if (permits <= 0) {
         return false;
      } else if (!ParallelBackpressure.tryAcquire(permits)) {
         return false;
      } else if (!modSemaphore.tryAcquire(permits)) {
         ParallelBackpressure.release(permits);
         return false;
      } else {
         return true;
      }
   }

   private static void releasePermits(Semaphore modSemaphore, int permits) {
      if (permits > 0) {
         modSemaphore.release(permits);
         ParallelBackpressure.release(permits);
      }
   }

   private static <O> void triggerFailFast(
      ParallelTaskSpec<?, ?, O> spec,
      Throwable error,
      AtomicBoolean failFast,
      AtomicReference<Throwable> firstFailure,
      AtomicBoolean resultCompleted,
      CompletableFuture<O> result,
      AtomicInteger remaining,
      AtomicInteger cursor,
      int totalSlices
   ) {
      if (failFast.compareAndSet(false, true)) {
         firstFailure.compareAndSet(null, error);
         int claimed = Math.min(totalSlices, cursor.get());
         int unassigned = totalSlices - claimed;
         if (unassigned > 0) {
            ParallelMetrics.recordCompletion(spec.modId(), 0, unassigned);
            remaining.addAndGet(-unassigned);
         }

         if (resultCompleted.compareAndSet(false, true)) {
            result.completeExceptionally(error);
         }
      }
   }

   private static final class AdaptiveBatchSizer {
      private static final double SHRINK_FACTOR = 0.7;
      private static final double GROW_FACTOR = 1.2;
      private final int min;
      private final int max;
      private final long targetNanos;
      private final AtomicInteger current;

      private AdaptiveBatchSizer(int initial, int min, int max, long targetNanos) {
         this.min = min;
         this.max = Math.max(min, max);
         this.targetNanos = Math.max(1L, targetNanos);
         this.current = new AtomicInteger(Math.max(min, Math.min(this.max, initial)));
      }

      private int size() {
         return this.current.get();
      }

      private void update(long elapsedNanos) {
         if (elapsedNanos > 0L) {
            int prev = this.current.get();
            int next = prev;
            if (elapsedNanos > this.targetNanos && prev > this.min) {
               next = Math.max(this.min, (int)Math.floor(prev * 0.7));
            } else if (elapsedNanos < this.targetNanos / 2L && prev < this.max) {
               next = Math.min(this.max, (int)Math.ceil(prev * 1.2));
            }

            if (next != prev) {
               this.current.compareAndSet(prev, next);
            }
         }
      }
   }

   private record BatchSizing(int initial, int min, int max, long targetNanos) {
   }
}
