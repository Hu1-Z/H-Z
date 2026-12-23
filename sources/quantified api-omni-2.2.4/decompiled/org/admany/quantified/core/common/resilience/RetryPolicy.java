package org.admany.quantified.core.common.resilience;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.logging.Logger;

public class RetryPolicy {
   private static final Logger LOGGER = Logger.getLogger(RetryPolicy.class.getName());
   private final int maxRetries;
   private final RetryPolicy.BackoffStrategy backoffStrategy;
   private final Duration initialDelay;
   private final double backoffMultiplier;
   private final Duration maxDelay;

   private RetryPolicy(int maxRetries, RetryPolicy.BackoffStrategy backoffStrategy, Duration initialDelay, double backoffMultiplier, Duration maxDelay) {
      this.maxRetries = maxRetries;
      this.backoffStrategy = backoffStrategy;
      this.initialDelay = initialDelay;
      this.backoffMultiplier = backoffMultiplier;
      this.maxDelay = maxDelay;
   }

   public static RetryPolicy none() {
      return new RetryPolicy(0, RetryPolicy.BackoffStrategy.NONE, Duration.ZERO, 1.0, Duration.ZERO);
   }

   public static RetryPolicy linear(int maxRetries, Duration delay) {
      return new RetryPolicy(maxRetries, RetryPolicy.BackoffStrategy.LINEAR_BACKOFF, delay, 1.0, Duration.ofHours(1L));
   }

   public static RetryPolicy exponential(int maxRetries, Duration initialDelay) {
      return new RetryPolicy(maxRetries, RetryPolicy.BackoffStrategy.EXPONENTIAL_BACKOFF, initialDelay, 2.0, Duration.ofMinutes(5L));
   }

   public static RetryPolicy exponential(int maxRetries, Duration initialDelay, double multiplier, Duration maxDelay) {
      return new RetryPolicy(maxRetries, RetryPolicy.BackoffStrategy.EXPONENTIAL_BACKOFF, initialDelay, multiplier, maxDelay);
   }

   public <T> CompletableFuture<T> execute(Supplier<CompletableFuture<T>> taskSupplier) {
      return this.executeWithRetry(taskSupplier, 0);
   }

   private <T> CompletableFuture<T> executeWithRetry(Supplier<CompletableFuture<T>> taskSupplier, int attempt) {
      try {
         CompletableFuture<T> task = taskSupplier.get();
         return task.exceptionally(
            error -> {
               if (attempt < this.maxRetries) {
                  Duration delay = this.calculateDelay(attempt);
                  LOGGER.fine(
                     "Task failed (attempt " + (attempt + 1) + "/" + (this.maxRetries + 1) + "), retrying in " + delay.toMillis() + "ms: " + error.getMessage()
                  );
                  CompletableFuture<T> retryFuturex = new CompletableFuture<>();
                  CompletableFuture.delayedExecutor(delay.toMillis(), TimeUnit.MILLISECONDS)
                     .execute(() -> this.executeWithRetry(taskSupplier, attempt + 1).whenComplete((result, retryError) -> {
                        if (retryError != null) {
                           retryFuturex.completeExceptionally(retryError);
                        } else {
                           retryFuturex.complete((T)result);
                        }
                     }));
                  return retryFuturex.join();
               } else if (error instanceof RuntimeException) {
                  throw (RuntimeException)error;
               } else {
                  throw new RuntimeException(error);
               }
            }
         );
      } catch (Exception e) {
         if (attempt < this.maxRetries) {
            Duration delay = this.calculateDelay(attempt);
            LOGGER.fine(
               "Task setup failed (attempt " + (attempt + 1) + "/" + (this.maxRetries + 1) + "), retrying in " + delay.toMillis() + "ms: " + e.getMessage()
            );
            CompletableFuture<T> retryFuture = new CompletableFuture<>();
            CompletableFuture.delayedExecutor(delay.toMillis(), TimeUnit.MILLISECONDS)
               .execute(() -> this.executeWithRetry(taskSupplier, attempt + 1).whenComplete((result, retryError) -> {
                  if (retryError != null) {
                     retryFuture.completeExceptionally(retryError);
                  } else {
                     retryFuture.complete((T)result);
                  }
               }));
            return retryFuture;
         } else {
            CompletableFuture<T> failed = new CompletableFuture<>();
            failed.completeExceptionally(e);
            return failed;
         }
      }
   }

   private Duration calculateDelay(int attempt) {
      switch (this.backoffStrategy) {
         case NONE:
            return Duration.ZERO;
         case LINEAR_BACKOFF:
            return this.initialDelay;
         case EXPONENTIAL_BACKOFF:
            long delayMillis = (long)(this.initialDelay.toMillis() * Math.pow(this.backoffMultiplier, attempt));
            return Duration.ofMillis(Math.min(delayMillis, this.maxDelay.toMillis()));
         default:
            return this.initialDelay;
      }
   }

   public int getMaxRetries() {
      return this.maxRetries;
   }

   public RetryPolicy.BackoffStrategy getBackoffStrategy() {
      return this.backoffStrategy;
   }

   public enum BackoffStrategy {
      NONE,
      LINEAR_BACKOFF,
      EXPONENTIAL_BACKOFF;
   }
}
