package org.admany.quantified.core.common.resilience;

import java.time.Duration;
import java.time.Instant;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.admany.quantified.core.common.cache.CacheManager;
import org.admany.quantified.core.common.dev.DeveloperOverlayManager;
import org.admany.quantified.core.common.opencl.core.OpenCLManager;
import org.admany.quantified.core.common.platform.QuantifiedCoreRuntime;
import org.admany.quantified.core.common.util.TaskScheduler;

public class AutoHealthChecker {
   private static final Logger LOGGER = Logger.getLogger(AutoHealthChecker.class.getName());
   private static final AutoHealthChecker INSTANCE = new AutoHealthChecker();
   private final AtomicBoolean healthy = new AtomicBoolean(true);
   private final ConcurrentHashMap<String, AutoHealthChecker.HealthCheck> healthChecks = new ConcurrentHashMap<>();
   private volatile Instant lastHealthCheck = Instant.now();
   private volatile AutoHealthChecker.HealthStatus lastStatus = AutoHealthChecker.HealthStatus.HEALTHY;

   private AutoHealthChecker() {
      this.initializeDefaultChecks();
      this.startHealthMonitoring();
   }

   public static AutoHealthChecker getInstance() {
      return INSTANCE;
   }

   private void initializeDefaultChecks() {
      this.registerHealthCheck("gpu_available", Duration.ofSeconds(30L), () -> {
         try {
            return OpenCLManager.hasExecutableRuntime();
         } catch (Exception e) {
            return false;
         }
      });
      this.registerHealthCheck("cache_healthy", Duration.ofMinutes(1L), () -> {
         try {
            CacheManager.CacheInventory inventory = CacheManager.inventory();
            return inventory.statsByName().values().stream().allMatch(stats -> stats.hitRate() > 0.1);
         } catch (Exception e) {
            return false;
         }
      });
      this.registerHealthCheck("queue_healthy", Duration.ofSeconds(10L), () -> {
         try {
            TaskScheduler.SchedulingStats stats = TaskScheduler.getStats();
            return stats.totalTasks() < 1000L;
         } catch (Exception e) {
            return false;
         }
      });
      this.registerHealthCheck("memory_healthy", Duration.ofSeconds(30L), () -> {
         Runtime runtime = Runtime.getRuntime();
         long maxMemory = runtime.maxMemory();
         long usedMemory = runtime.totalMemory() - runtime.freeMemory();
         double usageRatio = (double)usedMemory / maxMemory;
         return usageRatio < 0.9;
      });
      this.registerHealthCheck("mods_connected", Duration.ofMinutes(2L), () -> {
         try {
            ConcurrentHashMap<String, QuantifiedCoreRuntime.ModInfo> mods = QuantifiedCoreRuntime.getRegisteredMods();
            return !mods.isEmpty();
         } catch (Exception e) {
            return false;
         }
      });
   }

   private void registerHealthCheck(String name, Duration interval, AutoHealthChecker.HealthCheck check) {
      this.healthChecks.put(name, check);
      LOGGER.fine("Registered auto health check: " + name + " (interval: " + interval + ")");
   }

   private void startHealthMonitoring() {
      CompletableFuture.delayedExecutor(5000L, TimeUnit.MILLISECONDS).execute(() -> {
         try {
            this.performHealthChecks();
         } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Health check cycle failed", e);
         } finally {
            this.startHealthMonitoring();
         }
      });
   }

   private void performHealthChecks() {
      this.lastHealthCheck = Instant.now();
      int totalChecks = this.healthChecks.size();
      int passedChecks = 0;
      int failedChecks = 0;

      for (Entry<String, AutoHealthChecker.HealthCheck> entry : this.healthChecks.entrySet()) {
         String checkName = entry.getKey();
         AutoHealthChecker.HealthCheck check = entry.getValue();

         try {
            boolean result = check.check();
            if (result) {
               passedChecks++;
            } else {
               failedChecks++;
               LOGGER.warning("Health check failed: " + checkName);
               DeveloperOverlayManager.recordApiLog("[Health] Check failed: " + checkName);
            }
         } catch (Exception e) {
            failedChecks++;
            LOGGER.warning("Health check error for " + checkName + ": " + e.getMessage());
            DeveloperOverlayManager.recordApiLog("[Health] Check error: " + checkName + " - " + e.getMessage());
         }
      }

      AutoHealthChecker.HealthStatus newStatus;
      if (failedChecks == 0) {
         newStatus = AutoHealthChecker.HealthStatus.HEALTHY;
      } else if (failedChecks <= totalChecks / 3) {
         newStatus = AutoHealthChecker.HealthStatus.DEGRADED;
      } else {
         newStatus = AutoHealthChecker.HealthStatus.UNHEALTHY;
      }

      if (newStatus != this.lastStatus) {
         LOGGER.info("System health changed from " + this.lastStatus + " to " + newStatus + " (" + passedChecks + "/" + totalChecks + " checks passed)");
         DeveloperOverlayManager.recordApiLog("[Health] Status: " + newStatus + " (" + passedChecks + "/" + totalChecks + " checks passed)");
         this.lastStatus = newStatus;
      }

      this.healthy.set(newStatus != AutoHealthChecker.HealthStatus.UNHEALTHY);
   }

   public boolean isHealthy() {
      return this.healthy.get();
   }

   public AutoHealthChecker.HealthReport getHealthReport() {
      return new AutoHealthChecker.HealthReport(
         this.lastStatus, this.lastHealthCheck, Duration.between(this.lastHealthCheck, Instant.now()), this.healthChecks.size()
      );
   }

   public void registerCustomHealthCheck(String name, Duration interval, AutoHealthChecker.HealthCheck check) {
      this.registerHealthCheck(name, interval, check);
   }

   @FunctionalInterface
   private interface HealthCheck {
      boolean check() throws Exception;
   }

   public record HealthReport(AutoHealthChecker.HealthStatus status, Instant lastCheck, Duration timeSinceLastCheck, int totalChecks) {
   }

   public enum HealthStatus {
      HEALTHY,
      DEGRADED,
      UNHEALTHY;
   }
}
