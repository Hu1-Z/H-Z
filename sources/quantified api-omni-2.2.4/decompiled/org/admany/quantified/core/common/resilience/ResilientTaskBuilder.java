package org.admany.quantified.core.common.resilience;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public class ResilientTaskBuilder<T> {
   private CircuitBreaker circuitBreaker;
   private org.admany.quantified.core.common.resilience.RetryPolicy retryPolicy = org.admany.quantified.core.common.resilience.RetryPolicy.none();
   private Bulkhead bulkhead;
   private Duration timeout = Duration.ofSeconds(30L);

   public static ResilientTaskBuilder<?> create(String taskName) {
      return new ResilientTaskBuilder();
   }

   public ResilientTaskBuilder<T> circuitBreaker(String name, int failureThreshold, Duration recoveryTimeout) {
      this.circuitBreaker = new CircuitBreaker(name, failureThreshold, recoveryTimeout);
      return this;
   }

   public ResilientTaskBuilder<T> retry(org.admany.quantified.core.common.resilience.RetryPolicy retryPolicy) {
      this.retryPolicy = retryPolicy;
      return this;
   }

   public ResilientTaskBuilder<T> bulkhead(String name, int maxConcurrent) {
      this.bulkhead = new Bulkhead(name, maxConcurrent);
      return this;
   }

   public ResilientTaskBuilder<T> timeout(Duration timeout) {
      this.timeout = timeout;
      return this;
   }

   public CompletableFuture<T> executeAsync(Supplier<CompletableFuture<T>> taskSupplier) {
      Supplier<CompletableFuture<T>> currentSupplier = () -> this.retryPolicy.execute(taskSupplier);
      if (this.bulkhead != null) {
         Supplier<CompletableFuture<T>> previousSupplier = currentSupplier;
         currentSupplier = () -> this.bulkhead.execute(previousSupplier);
      }

      return this.circuitBreaker != null
         ? this.circuitBreaker.execute(currentSupplier).orTimeout(this.timeout.toMillis(), TimeUnit.MILLISECONDS)
         : currentSupplier.get().orTimeout(this.timeout.toMillis(), TimeUnit.MILLISECONDS);
   }

   public CircuitBreaker.State getCircuitBreakerState() {
      return this.circuitBreaker != null ? this.circuitBreaker.getState() : null;
   }

   public ResilientTaskBuilder.BulkheadMetrics getBulkheadMetrics() {
      return this.bulkhead == null
         ? null
         : new ResilientTaskBuilder.BulkheadMetrics(this.bulkhead.getActiveCount(), this.bulkhead.getQueueSize(), this.bulkhead.getMaxConcurrent());
   }

   public ResilientTaskBuilder<T> withCircuitBreaker(int failureThreshold, long recoveryTimeoutMs) {
      return this.circuitBreaker("default", failureThreshold, Duration.ofMillis(recoveryTimeoutMs));
   }

   public ResilientTaskBuilder<T> withRetryPolicy(ResilientTaskBuilder.RetryPolicy policy, int maxRetries) {
      return this.retry(switch (policy) {
         case NONE -> org.admany.quantified.core.common.resilience.RetryPolicy.none();
         case LINEAR_BACKOFF -> org.admany.quantified.core.common.resilience.RetryPolicy.linear(maxRetries, Duration.ofSeconds(1L));
         case EXPONENTIAL_BACKOFF -> org.admany.quantified.core.common.resilience.RetryPolicy.exponential(maxRetries, Duration.ofMillis(100L));
         default -> org.admany.quantified.core.common.resilience.RetryPolicy.none();
      });
   }

   public ResilientTaskBuilder<T> withBulkhead(int maxConcurrent) {
      return this.bulkhead("default", maxConcurrent);
   }

   public CompletableFuture<T> execute(Supplier<T> task) {
      return this.executeAsync(() -> CompletableFuture.completedFuture(task.get()));
   }

   public record BulkheadMetrics(int activeCount, int queueSize, int maxConcurrent) {
   }

   public enum RetryPolicy {
      NONE,
      LINEAR_BACKOFF,
      EXPONENTIAL_BACKOFF;
   }
}
