package org.admany.quantified.core.common.resilience;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.logging.Logger;

public class CircuitBreaker {
   private static final Logger LOGGER = Logger.getLogger(CircuitBreaker.class.getName());
   private final String name;
   private final int failureThreshold;
   private final Duration recoveryTimeout;
   private final AtomicInteger consecutiveFailures = new AtomicInteger(0);
   private final AtomicLong lastFailureTime = new AtomicLong(0L);
   private final AtomicReference<CircuitBreaker.State> state = new AtomicReference<>(CircuitBreaker.State.CLOSED);

   public CircuitBreaker(String name, int failureThreshold, Duration recoveryTimeout) {
      this(name, failureThreshold, recoveryTimeout, Duration.ofMinutes(1L));
   }

   public CircuitBreaker(String name, int failureThreshold, Duration recoveryTimeout, Duration monitoringWindow) {
      this.name = name;
      this.failureThreshold = failureThreshold;
      this.recoveryTimeout = recoveryTimeout;
   }

   public <T> CompletableFuture<T> execute(Supplier<CompletableFuture<T>> taskSupplier) {
      CircuitBreaker.State currentState = this.state.get();
      switch (currentState) {
         case CLOSED:
         default:
            return this.executeInClosed(taskSupplier);
         case OPEN:
            if (this.shouldAttemptReset() && this.state.compareAndSet(CircuitBreaker.State.OPEN, CircuitBreaker.State.HALF_OPEN)) {
               LOGGER.info("Circuit breaker '" + this.name + "' entering HALF_OPEN state");
               return this.executeInHalfOpen(taskSupplier);
            }

            CompletableFuture<T> failed = new CompletableFuture<>();
            ErrorHandler.QuantifiedException exception = ErrorHandler.getInstance()
               .createException(ErrorHandler.ErrorType.CIRCUIT_OPEN, "Circuit breaker execution", Map.of("circuitBreaker", this.name, "state", currentState));
            failed.completeExceptionally(exception);
            return failed;
         case HALF_OPEN:
            return this.executeInHalfOpen(taskSupplier);
      }
   }

   private <T> CompletableFuture<T> executeInClosed(Supplier<CompletableFuture<T>> taskSupplier) {
      try {
         CompletableFuture<T> task = taskSupplier.get();
         return task.whenComplete((result, error) -> {
            if (error != null) {
               this.recordFailure();
            } else {
               this.recordSuccess();
            }
         });
      } catch (Exception e) {
         this.recordFailure();
         CompletableFuture<T> failed = new CompletableFuture<>();
         failed.completeExceptionally(e);
         return failed;
      }
   }

   private <T> CompletableFuture<T> executeInHalfOpen(Supplier<CompletableFuture<T>> taskSupplier) {
      try {
         CompletableFuture<T> task = taskSupplier.get();
         return task.whenComplete(
            (result, error) -> {
               if (error != null) {
                  if (this.state.compareAndSet(CircuitBreaker.State.HALF_OPEN, CircuitBreaker.State.OPEN)) {
                     LOGGER.warning("Circuit breaker '" + this.name + "' test failed, returning to OPEN");
                     this.lastFailureTime.set(System.currentTimeMillis());
                     ErrorHandler.getInstance()
                        .handleError(ErrorHandler.ErrorType.CIRCUIT_HALF_OPEN_FAILED, "Circuit breaker recovery test", Map.of("circuitBreaker", this.name));
                  }
               } else if (this.state.compareAndSet(CircuitBreaker.State.HALF_OPEN, CircuitBreaker.State.CLOSED)) {
                  LOGGER.info("Circuit breaker '" + this.name + "' test succeeded, returning to CLOSED");
                  this.consecutiveFailures.set(0);
               }
            }
         );
      } catch (Exception e) {
         if (this.state.compareAndSet(CircuitBreaker.State.HALF_OPEN, CircuitBreaker.State.OPEN)) {
            LOGGER.warning("Circuit breaker '" + this.name + "' test setup failed, returning to OPEN");
            this.lastFailureTime.set(System.currentTimeMillis());
         }

         CompletableFuture<T> failed = new CompletableFuture<>();
         failed.completeExceptionally(e);
         return failed;
      }
   }

   private void recordFailure() {
      int failures = this.consecutiveFailures.incrementAndGet();
      this.lastFailureTime.set(System.currentTimeMillis());
      if (failures >= this.failureThreshold && this.state.compareAndSet(CircuitBreaker.State.CLOSED, CircuitBreaker.State.OPEN)) {
         LOGGER.warning("Circuit breaker '" + this.name + "' opened after " + failures + " consecutive failures");
      }
   }

   private void recordSuccess() {
      this.consecutiveFailures.set(0);
   }

   private boolean shouldAttemptReset() {
      long timeSinceLastFailure = System.currentTimeMillis() - this.lastFailureTime.get();
      return timeSinceLastFailure >= this.recoveryTimeout.toMillis();
   }

   public CircuitBreaker.State getState() {
      return this.state.get();
   }

   public int getConsecutiveFailures() {
      return this.consecutiveFailures.get();
   }

   public enum State {
      CLOSED,
      OPEN,
      HALF_OPEN;
   }
}
