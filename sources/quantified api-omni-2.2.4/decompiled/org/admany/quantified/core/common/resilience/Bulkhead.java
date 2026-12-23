package org.admany.quantified.core.common.resilience;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public class Bulkhead {
   private final String name;
   private final Semaphore semaphore;
   private final LinkedBlockingQueue<Bulkhead.QueuedTask<?>> queue;
   private final int maxQueueSize;

   public Bulkhead(String name, int maxConcurrent, int maxQueueSize) {
      this.name = name;
      this.semaphore = new Semaphore(maxConcurrent);
      this.queue = new LinkedBlockingQueue<>(maxQueueSize);
      this.maxQueueSize = maxQueueSize;
   }

   public Bulkhead(String name, int maxConcurrent) {
      this(name, maxConcurrent, Integer.MAX_VALUE);
   }

   public <T> CompletableFuture<T> execute(Supplier<CompletableFuture<T>> taskSupplier) {
      Bulkhead.QueuedTask<T> queuedTask = new Bulkhead.QueuedTask<>(taskSupplier);
      if (!this.queue.offer(queuedTask)) {
         CompletableFuture<T> failed = new CompletableFuture<>();
         ErrorHandler.QuantifiedException exception = ErrorHandler.getInstance()
            .createException(ErrorHandler.ErrorType.BULKHEAD_FULL, "Bulkhead execution", Map.of("bulkhead", this.name, "maxQueueSize", this.maxQueueSize));
         failed.completeExceptionally(exception);
         return failed;
      } else {
         return this.processQueue();
      }
   }

   private <T> CompletableFuture<T> processQueue() {
      try {
         if (!this.semaphore.tryAcquire(1L, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Failed to acquire semaphore permit");
         }

         Bulkhead.QueuedTask<?> queuedTask = this.queue.poll();
         if (queuedTask == null) {
            this.semaphore.release();
            throw new IllegalStateException("No task in queue");
         }

         Bulkhead.QueuedTask<T> typedTask = (Bulkhead.QueuedTask<T>)queuedTask;

         try {
            CompletableFuture<T> task = typedTask.taskSupplier.get();
            return task.whenComplete((result, error) -> {
               this.semaphore.release();
               if (!this.queue.isEmpty()) {
                  this.processQueue();
               }
            });
         } catch (Exception e) {
            this.semaphore.release();
            if (!this.queue.isEmpty()) {
               this.processQueue();
            }

            CompletableFuture<T> failed = new CompletableFuture<>();
            failed.completeExceptionally(e);
            return failed;
         }
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
         CompletableFuture<T> failed = new CompletableFuture<>();
         failed.completeExceptionally(e);
         return failed;
      }
   }

   public int getActiveCount() {
      return this.semaphore.availablePermits();
   }

   public int getQueueSize() {
      return this.queue.size();
   }

   public int getMaxConcurrent() {
      return this.semaphore.availablePermits() + (this.semaphore.drainPermits() - this.semaphore.availablePermits());
   }

   private static class QueuedTask<T> {
      final Supplier<CompletableFuture<T>> taskSupplier;

      QueuedTask(Supplier<CompletableFuture<T>> taskSupplier) {
         this.taskSupplier = taskSupplier;
      }
   }
}
