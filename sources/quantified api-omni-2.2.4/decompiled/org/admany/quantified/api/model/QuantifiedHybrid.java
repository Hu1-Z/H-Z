package org.admany.quantified.api.model;

import java.time.Duration;
import java.util.Objects;
import java.util.function.Supplier;
import org.admany.quantified.core.common.async.task.PriorityTaskType;

public final class QuantifiedHybrid<T> {
   private final QuantifiedTask<T> delegate;
   private final String cacheName;
   private final String cacheKey;
   private final Duration ttl;
   private final long maximumSize;

   private QuantifiedHybrid(QuantifiedHybrid.Builder<T> builder) {
      this.delegate = builder.taskBuilder.build();
      this.cacheName = builder.cacheName;
      this.cacheKey = builder.cacheKey;
      this.ttl = builder.ttl;
      this.maximumSize = builder.maximumSize;
   }

   public QuantifiedTask<T> toTask() {
      return this.delegate;
   }

   public String cacheName() {
      return this.cacheName;
   }

   public String cacheKey() {
      return this.cacheKey;
   }

   public Duration ttl() {
      return this.ttl;
   }

   public long maximumSize() {
      return this.maximumSize;
   }

   public PriorityTaskType priority() {
      return this.delegate.priority();
   }

   public boolean autoPriority() {
      return this.delegate.autoPriority();
   }

   public boolean threadSafe() {
      return this.delegate.threadSafe();
   }

   public static <T> QuantifiedHybrid.Builder<T> builder(String modId, String name, Supplier<T> work) {
      return new QuantifiedHybrid.Builder<>(modId, name, work);
   }

   public static final class Builder<T> {
      private final QuantifiedTask.Builder<T> taskBuilder;
      private String cacheName = "default";
      private String cacheKey;
      private Duration ttl = Duration.ofMinutes(5L);
      private long maximumSize = 2048L;

      private Builder(String modId, String name, Supplier<T> work) {
         this.taskBuilder = QuantifiedTask.builder(modId, name, work);
      }

      public QuantifiedHybrid.Builder<T> priority(PriorityTaskType priority) {
         this.taskBuilder.priority(priority);
         return this;
      }

      public QuantifiedHybrid.Builder<T> priorityAuto() {
         this.taskBuilder.priorityAuto();
         return this;
      }

      public QuantifiedHybrid.Builder<T> priorityForeground() {
         this.taskBuilder.priorityForeground();
         return this;
      }

      public QuantifiedHybrid.Builder<T> priorityBackground() {
         this.taskBuilder.priorityBackground();
         return this;
      }

      public QuantifiedHybrid.Builder<T> threadSafe() {
         this.taskBuilder.threadSafe();
         return this;
      }

      public QuantifiedHybrid.Builder<T> notThreadSafe() {
         this.taskBuilder.notThreadSafe();
         return this;
      }

      public QuantifiedHybrid.Builder<T> threadSafe(boolean threadSafe) {
         this.taskBuilder.threadSafe(threadSafe);
         return this;
      }

      public QuantifiedHybrid.Builder<T> timeout(Duration timeout) {
         this.taskBuilder.timeout(timeout);
         return this;
      }

      public QuantifiedHybrid.Builder<T> cache(String cacheName) {
         this.cacheName = Objects.requireNonNull(cacheName, "cacheName");
         return this;
      }

      public QuantifiedHybrid.Builder<T> cacheKey(String cacheKey) {
         this.cacheKey = cacheKey;
         return this;
      }

      public QuantifiedHybrid.Builder<T> ttl(Duration ttl) {
         this.ttl = Objects.requireNonNull(ttl, "ttl");
         return this;
      }

      public QuantifiedHybrid.Builder<T> maximumSize(long maximumSize) {
         this.maximumSize = maximumSize;
         return this;
      }

      public QuantifiedHybrid<T> build() {
         if (this.cacheKey != null && !this.cacheKey.isBlank()) {
            return new QuantifiedHybrid<>(this);
         } else {
            throw new IllegalStateException("Hybrid tasks require a cache key");
         }
      }
   }
}
