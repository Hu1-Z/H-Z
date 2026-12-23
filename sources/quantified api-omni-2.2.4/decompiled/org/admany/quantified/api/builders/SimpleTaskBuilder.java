package org.admany.quantified.api.builders;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.admany.quantified.api.model.QuantifiedTask;
import org.admany.quantified.core.common.async.task.PriorityTaskType;

public class SimpleTaskBuilder<T> implements QuantifiedTaskBuilder {
   private final String modId;
   private final String name;
   private final Supplier<T> work;
   private QuantifiedTaskBuilder.Priority priority = QuantifiedTaskBuilder.Priority.AUTO;
   private Duration timeout;
   private int maxRetries = 0;
   private long vramBytes = 0L;
   private int computeUnits = 1;
   private Consumer<Double> progressCallback;
   private Consumer<Throwable> failureCallback;
   private boolean allowMainThreadRerouting = false;

   public SimpleTaskBuilder(String modId, String name, Supplier<T> work) {
      this.modId = modId;
      this.name = name;
      this.work = work;
   }

   @Override
   public QuantifiedTaskBuilder priority(QuantifiedTaskBuilder.Priority priority) {
      this.priority = priority;
      return this;
   }

   @Override
   public QuantifiedTaskBuilder timeout(Duration timeout) {
      this.timeout = timeout;
      return this;
   }

   @Override
   public QuantifiedTaskBuilder retry(int maxRetries) {
      this.maxRetries = maxRetries;
      return this;
   }

   @Override
   public QuantifiedTaskBuilder resourceEstimate(long vramBytes, int computeUnits) {
      this.vramBytes = vramBytes;
      this.computeUnits = computeUnits;
      return this;
   }

   @Override
   public QuantifiedTaskBuilder onProgress(Consumer<Double> progressCallback) {
      this.progressCallback = progressCallback;
      return this;
   }

   @Override
   public QuantifiedTaskBuilder onFailure(Consumer<Throwable> failureCallback) {
      this.failureCallback = failureCallback;
      return this;
   }

   @Override
   public QuantifiedTaskBuilder allowMainThreadRerouting(boolean allow) {
      this.allowMainThreadRerouting = allow;
      return this;
   }

   @Override
   public <R> CompletableFuture<R> submit(Supplier<R> work) {
      try {
         return CompletableFuture.completedFuture(work.get());
      } catch (Throwable t) {
         CompletableFuture<R> cf = new CompletableFuture();
         cf.completeExceptionally(t);
         return cf;
      }
   }

   public QuantifiedTask<T> build() {
      return QuantifiedTask.builder(this.modId, this.name, this.work).priority(this.mapPriority(this.priority)).timeout(this.timeout).build();
   }

   private PriorityTaskType mapPriority(QuantifiedTaskBuilder.Priority p) {
      switch (p) {
         case FOREGROUND:
            return PriorityTaskType.FOREGROUND;
         case BACKGROUND:
            return PriorityTaskType.BACKGROUND;
         case CRITICAL:
            return PriorityTaskType.OTHER;
         case AUTO:
            return PriorityTaskType.OTHER;
         default:
            return PriorityTaskType.OTHER;
      }
   }
}
