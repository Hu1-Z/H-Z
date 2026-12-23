package org.admany.quantified.core.common.resilience;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.admany.quantified.core.common.dev.DeveloperOverlayManager;

public class ErrorHandler {
   private static final Logger LOGGER = Logger.getLogger(ErrorHandler.class.getName());
   private static final ErrorHandler INSTANCE = new ErrorHandler();
   private final Map<String, ErrorHandler.ErrorContext> recentErrors = new ConcurrentHashMap<>();

   private ErrorHandler() {
   }

   public static ErrorHandler getInstance() {
      return INSTANCE;
   }

   public void handleError(ErrorHandler.ErrorType errorType, String operation, Throwable cause, Map<String, Object> context) {
      String errorId = this.generateErrorId();
      ErrorHandler.ErrorContext errorContext = new ErrorHandler.ErrorContext(errorId, errorType, operation, cause, context, Instant.now());
      this.recentErrors.put(errorId, errorContext);
      if (this.recentErrors.size() > 100) {
         this.recentErrors.entrySet().stream().min(Entry.comparingByValue()).ifPresent(e -> this.recentErrors.remove(e.getKey()));
      }

      Level logLevel = this.determineLogLevel(errorType);
      LOGGER.log(logLevel, this.formatErrorMessage(errorContext), cause);
      DeveloperOverlayManager.recordApiLog("[ERROR] " + errorType.name() + ": " + errorType.description);
      String recoverySuggestion = this.getRecoverySuggestion(errorType, context);
      if (recoverySuggestion != null) {
         DeveloperOverlayManager.recordApiLog("[RECOVERY] " + recoverySuggestion);
      }
   }

   public void handleError(ErrorHandler.ErrorType errorType, String operation, Throwable cause) {
      this.handleError(errorType, operation, cause, Map.of());
   }

   public void handleError(ErrorHandler.ErrorType errorType, String operation, Map<String, Object> context) {
      this.handleError(errorType, operation, null, context);
   }

   public ErrorHandler.QuantifiedException createException(ErrorHandler.ErrorType errorType, String operation, Map<String, Object> context) {
      String errorId = this.generateErrorId();
      return new ErrorHandler.QuantifiedException(errorType, operation, context, errorId);
   }

   public Map<String, ErrorHandler.ErrorContext> getRecentErrors() {
      return Map.copyOf(this.recentErrors);
   }

   public void clearErrorHistory() {
      this.recentErrors.clear();
   }

   private String generateErrorId() {
      return "ERR-" + System.currentTimeMillis() + "-" + safeThreadId(Thread.currentThread());
   }

   private static long safeThreadId(Thread thread) {
      if (thread == null) {
         return -1L;
      }

      try {
         Method threadId = Thread.class.getMethod("threadId");
         Object value = threadId.invoke(thread);
         if (value instanceof Long) {
            return (Long)value;
         }
      } catch (Throwable var4) {
      }

      try {
         Method getId = Thread.class.getMethod("getId");
         Object value = getId.invoke(thread);
         if (value instanceof Long) {
            return (Long)value;
         }
      } catch (Throwable var3) {
      }

      return -1L;
   }

   private Level determineLogLevel(ErrorHandler.ErrorType errorType) {
      return switch (errorType) {
         case CIRCUIT_OPEN, CIRCUIT_HALF_OPEN_FAILED, SCHEDULER_OVERLOADED, SCHEDULER_UNHEALTHY, GPU_UNAVAILABLE, NETWORK_UNAVAILABLE -> Level.WARNING;
         case RETRY_EXHAUSTED, RETRY_TIMEOUT, BULKHEAD_FULL, BULKHEAD_TIMEOUT, MEMORY_INSUFFICIENT, CACHE_FULL -> Level.SEVERE;
         default -> Level.INFO;
      };
   }

   private String formatErrorMessage(ErrorHandler.ErrorContext context) {
      StringBuilder message = new StringBuilder();
      message.append("Error [").append(context.errorId).append("]: ");
      message.append(context.errorType.name()).append(" - ");
      message.append(context.errorType.description);
      message.append(" | Operation: ").append(context.operation);
      if (!context.context.isEmpty()) {
         message.append(" | Context: ").append(context.context);
      }

      return message.toString();
   }

   private String getRecoverySuggestion(ErrorHandler.ErrorType errorType, Map<String, Object> context) {
      return switch (errorType) {
         case CIRCUIT_OPEN -> "Wait for circuit breaker to transition to half-open state, or check service health.";
         default -> null;
         case RETRY_EXHAUSTED -> "Verify service availability, check network connectivity, or reduce operation complexity.";
         case BULKHEAD_FULL -> "Reduce concurrent operations or increase bulkhead capacity in configuration.";
         case SCHEDULER_OVERLOADED -> "Implement backpressure in task submission or increase scheduler capacity.";
         case GPU_UNAVAILABLE -> "Ensure GPU drivers are installed and OpenCL is available, or disable GPU acceleration.";
         case MEMORY_INSUFFICIENT -> "Increase JVM heap size (-Xmx) or optimize memory usage in operations.";
         case NETWORK_TIMEOUT -> "Increase timeout values or check network stability.";
         case MOD_NOT_REGISTERED -> "Register the mod with QuantifiedAPI.registerMod() before using API features.";
      };
   }

   public record ErrorContext(
      String errorId, ErrorHandler.ErrorType errorType, String operation, Throwable cause, Map<String, Object> context, Instant timestamp
   ) implements Comparable<ErrorHandler.ErrorContext> {
      public int compareTo(ErrorHandler.ErrorContext other) {
         return other.timestamp.compareTo(this.timestamp);
      }
   }

   public enum ErrorType {
      CIRCUIT_OPEN("Circuit breaker is open", "The service is temporarily unavailable due to repeated failures. Try again later."),
      CIRCUIT_HALF_OPEN_FAILED("Circuit breaker recovery failed", "Service recovery attempt failed. Circuit remains open."),
      RETRY_EXHAUSTED("All retry attempts failed", "The operation failed after all retry attempts. Check system resources and try again."),
      RETRY_TIMEOUT("Retry timeout exceeded", "The operation timed out during retry attempts. Consider increasing timeout or checking network."),
      BULKHEAD_FULL("Bulkhead capacity exceeded", "Too many concurrent operations. Wait for current operations to complete or increase bulkhead size."),
      BULKHEAD_TIMEOUT("Bulkhead queue timeout", "Operation queued too long in bulkhead. System may be overloaded."),
      SCHEDULER_OVERLOADED("Scheduler overloaded", "Task queue is full. Reduce task submission rate or increase queue capacity."),
      SCHEDULER_UNHEALTHY("System unhealthy", "System health checks failed. Tasks deferred until system recovers."),
      GPU_UNAVAILABLE("GPU unavailable", "GPU acceleration requested but no GPU available. Falling back to CPU."),
      MEMORY_INSUFFICIENT("Insufficient memory", "Not enough memory for operation. Free up memory or reduce operation size."),
      CACHE_FULL("Cache capacity exceeded", "Cache is full. Consider increasing cache size or implementing eviction policy."),
      NETWORK_TIMEOUT("Network timeout", "Network operation timed out. Check connectivity and retry."),
      NETWORK_UNAVAILABLE("Network unavailable", "Network services are unavailable. Check network configuration."),
      MOD_NOT_REGISTERED("Mod not registered", "Attempting to use API with unregistered mod. Register the mod first."),
      MOD_PERMISSION_DENIED("Mod permission denied", "Mod lacks permission for this operation. Check mod permissions."),
      UNKNOWN_ERROR("Unknown error", "An unexpected error occurred. Check logs for details."),
      CONFIGURATION_ERROR("Configuration error", "Invalid configuration detected. Check configuration values.");

      public final String name;
      public final String description;

      ErrorType(String name, String description) {
         this.name = name;
         this.description = description;
      }
   }

   public static class QuantifiedException extends RuntimeException {
      private final ErrorHandler.ErrorType errorType;
      private final String operation;
      private final Map<String, Object> context;
      private final String errorId;

      public QuantifiedException(ErrorHandler.ErrorType errorType, String operation, Map<String, Object> context, String errorId) {
         super(errorType.description);
         this.errorType = errorType;
         this.operation = operation;
         this.context = Map.copyOf(context);
         this.errorId = errorId;
      }

      public ErrorHandler.ErrorType getErrorType() {
         return this.errorType;
      }

      public String getOperation() {
         return this.operation;
      }

      public Map<String, Object> getContext() {
         return this.context;
      }

      public String getErrorId() {
         return this.errorId;
      }

      @Override
      public String toString() {
         return "QuantifiedException{errorId='"
            + this.errorId
            + "', errorType="
            + this.errorType
            + ", operation='"
            + this.operation
            + "', context="
            + this.context
            + "}";
      }
   }
}
