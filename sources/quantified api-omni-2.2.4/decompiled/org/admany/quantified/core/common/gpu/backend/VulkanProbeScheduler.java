package org.admany.quantified.core.common.gpu.backend;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.admany.quantified.core.common.config.MultithreadingConfig;
import org.admany.quantified.core.common.dev.DeveloperOverlayManager;
import org.admany.quantified.core.common.util.LwjglRuntimeTuning;
import org.admany.quantified.core.common.vulkan.core.VulkanIsolatedExecutor;
import org.admany.quantified.core.common.vulkan.core.VulkanManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VulkanProbeScheduler {
   private static final Logger LOGGER = LoggerFactory.getLogger(VulkanProbeScheduler.class);
   private static final AtomicReference<Thread> schedulerThread = new AtomicReference<>();
   private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(r -> {
      Thread thread = LwjglRuntimeTuning.newDaemonThread(r, "Quantified-Vulkan-Probe-Scheduler", LwjglRuntimeTuning.gpuThreadStackSizeKb());
      schedulerThread.compareAndSet(null, thread);
      return thread;
   });
   private static final int MAX_ATTEMPTS = 3;
   private static final Duration INITIAL_DELAY = Duration.ZERO;
   private static final Duration RETRY_DELAY = Duration.ofMinutes(1L);
   private static final AtomicInteger remainingAttempts = new AtomicInteger(0);
   private static final AtomicInteger attemptCounter = new AtomicInteger(0);
   private static final AtomicBoolean rendererTriggered = new AtomicBoolean(false);
   private static final AtomicBoolean worldTriggered = new AtomicBoolean(false);
   private static final AtomicBoolean inlineProbeRunning = new AtomicBoolean(false);
   private static final AtomicBoolean isolatedProbeRunning = new AtomicBoolean(false);
   private static volatile boolean scheduled = false;
   private static volatile boolean succeeded = false;
   private static volatile boolean unavailableLogged = false;

   private VulkanProbeScheduler() {
   }

   public static synchronized void scheduleBackgroundProbe() {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         markDisabled();
         reset();
      } else if (!VulkanRuntime.hasProbeRuntime()) {
         logProbeRuntimeUnavailable();
      } else if (probeAlreadyResolved()) {
         succeeded = true;
         LOGGER.debug("Vulkan background probe skipped because a successful probe snapshot is already cached");
         warmIsolatedRuntime("cached-probe");
      } else if (scheduled) {
         LOGGER.debug("Vulkan background probe already scheduled");
      } else {
         scheduled = true;
         succeeded = false;
         attemptCounter.set(0);
         remainingAttempts.set(3);
         rendererTriggered.set(false);
         worldTriggered.set(false);
         noteProbePending("Background probe pending");
         String armedMessage = "Vulkan probe scheduler armed (maxAttempts=3, initialDelayMs="
            + INITIAL_DELAY.toMillis()
            + ", retryDelayMs="
            + RETRY_DELAY.toMillis()
            + ")";
         LOGGER.info(armedMessage);
         DeveloperOverlayManager.recordApiLog("[Vulkan] " + armedMessage);
         scheduleProbe(INITIAL_DELAY, "initial");
      }
   }

   public static void triggerRendererProbe(String renderer) {
      String suffix = renderer != null && !renderer.isBlank() ? renderer : "unknown";
      if (rendererTriggered.compareAndSet(false, true)) {
         triggerInlineProbe("renderer:" + suffix);
      }
   }

   public static void triggerWorldProbe(String worldId) {
      String suffix = worldId != null && !worldId.isBlank() ? worldId : "unknown";
      if (worldTriggered.compareAndSet(false, true)) {
         triggerInlineProbe("world:" + suffix);
      }
   }

   public static void triggerInlineProbe(String reason) {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         markDisabled();
         reset();
      } else if (!VulkanRuntime.hasProbeRuntime()) {
         logProbeRuntimeUnavailable();
      } else if (probeAlreadyResolved()) {
         succeeded = true;
      } else if (!succeeded) {
         String triggerReason = reason != null ? reason : "unknown";
         if (!scheduled) {
            scheduleBackgroundProbe();
         }

         if (!inlineProbeRunning.compareAndSet(false, true)) {
            LOGGER.debug("Skipping inline Vulkan probe; one is already running");
         } else {
            LOGGER.info("Triggering Vulkan probe inline due to: " + triggerReason);
            DeveloperOverlayManager.recordApiLog("[Vulkan] Probe running inline (" + triggerReason + ")");
            noteProbePending("Inline probe (" + triggerReason + ")");
            forceProbe()
               .whenComplete(
                  (ok, err) -> {
                     try {
                        if (err != null) {
                           LOGGER.warn("Inline Vulkan probe failed (" + triggerReason + ")", err);
                           DeveloperOverlayManager.recordApiLog("[Vulkan] Inline probe failed (" + triggerReason + ") - " + err.getMessage());
                        } else if (Boolean.TRUE.equals(ok)) {
                           succeeded = true;
                           String deviceName = probeDeviceName();
                           LOGGER.info("Inline Vulkan probe succeeded for " + deviceName + " (" + triggerReason + ")");
                           DeveloperOverlayManager.recordApiLog("[Vulkan] Probe succeeded - " + deviceName + " (inline trigger: " + triggerReason + ")");
                           warmIsolatedRuntime(triggerReason);
                        } else {
                           String detail = probeFailureReason();
                           DeveloperOverlayManager.recordApiLog(
                              "[Vulkan] Inline probe unavailable ("
                                 + triggerReason
                                 + ") - "
                                 + (detail != null && !detail.isBlank() ? detail : "GPU acceleration disabled")
                           );
                        }
                     } finally {
                        inlineProbeRunning.set(false);
                     }
                  }
               );
         }
      }
   }

   public static void triggerProbe(String reason) {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         markDisabled();
         reset();
      } else if (!VulkanRuntime.hasProbeRuntime()) {
         logProbeRuntimeUnavailable();
      } else if (probeAlreadyResolved()) {
         succeeded = true;
      } else if (!succeeded) {
         String triggerReason = reason != null ? reason : "unknown";
         if (!scheduled) {
            scheduleBackgroundProbe();
         }

         LOGGER.info("Triggering Vulkan probe due to: " + triggerReason);
         noteProbePending("Probe queued (" + triggerReason + ")");
         scheduleProbe(Duration.ZERO, triggerReason);
      }
   }

   public static synchronized void reset() {
      scheduled = false;
      succeeded = false;
      unavailableLogged = false;
      attemptCounter.set(0);
      remainingAttempts.set(0);
      rendererTriggered.set(false);
      worldTriggered.set(false);
   }

   private static void scheduleProbe(Duration delay, String trigger) {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         markDisabled();
      } else if (!succeeded) {
         if (probeAlreadyResolved()) {
            succeeded = true;
         } else if (isAnyProbeRunning()) {
            LOGGER.debug("Skipping queued Vulkan probe because one is already running");
         } else {
            long delayMs = Math.max(0L, delay.toMillis());

            int current;
            do {
               current = remainingAttempts.get();
               if (current <= 0) {
                  String message = "Vulkan probe attempts exhausted; giving up after 3 tries";
                  LOGGER.warn(message);
                  DeveloperOverlayManager.recordApiLog("[Vulkan] " + message);
                  return;
               }
            } while (!remainingAttempts.compareAndSet(current, current - 1));

            int attemptNo = attemptCounter.incrementAndGet();
            LOGGER.info("Scheduling Vulkan probe attempt #" + attemptNo + " (" + trigger + ") in " + delayMs + " ms");
            DeveloperOverlayManager.recordApiLog("[Vulkan] Probe scheduled - attempt " + attemptNo + " (" + trigger + ") in " + delayMs + " ms");
            SCHEDULER.schedule(() -> runProbe(trigger, attemptNo), delayMs, TimeUnit.MILLISECONDS);
         }
      }
   }

   private static void runProbe(String trigger, int attemptNo) {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         markDisabled();
      } else if (!succeeded) {
         LOGGER.info("Running Vulkan probe attempt #" + attemptNo + " (" + trigger + ")");
         forceProbe().whenComplete((ok, err) -> handleProbeResult(trigger, attemptNo, ok != null && ok, err));
      }
   }

   private static void handleProbeResult(String trigger, int attemptNo, boolean ok, Throwable err) {
      if (!succeeded) {
         if (err != null) {
            LOGGER.warn("Vulkan probe attempt #" + attemptNo + " (" + trigger + ") failed", err);
            DeveloperOverlayManager.recordApiLog("[Vulkan] Probe attempt " + attemptNo + " failed (" + trigger + ") - " + err.getMessage());
            scheduleRetry("exception");
         } else if (ok) {
            succeeded = true;
            String deviceName = probeDeviceName();
            LOGGER.info("Vulkan probe succeeded on attempt #" + attemptNo + " (" + trigger + ") for " + deviceName);
            DeveloperOverlayManager.recordApiLog("[Vulkan] Probe succeeded - " + deviceName + " (attempt " + attemptNo + ", trigger: " + trigger + ")");
            warmIsolatedRuntime(trigger);
         } else {
            String reason = probeFailureReason();
            String detail = reason != null && !reason.isBlank() ? reason : "Vulkan runtime did not become available";
            DeveloperOverlayManager.recordApiLog("[Vulkan] Probe unavailable - attempt " + attemptNo + " (" + trigger + ") - " + detail);
            if (detail.contains("execution will use the isolated bundled runtime")) {
               LOGGER.info("Vulkan isolated probe completed; isolated runtime execution is available");
            } else {
               scheduleRetry("unavailable");
            }
         }
      }
   }

   private static void scheduleRetry(String reason) {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         markDisabled();
      } else if (!succeeded) {
         scheduleProbe(RETRY_DELAY, "retry:" + reason);
      }
   }

   private static void warmIsolatedRuntime(String trigger) {
      if (VulkanRuntime.runtimeMode() == VulkanRuntime.RuntimeMode.ISOLATED) {
         VulkanIsolatedExecutor.warmupAsync()
            .whenComplete(
               (ready, failure) -> {
                  if (failure == null && Boolean.TRUE.equals(ready)) {
                     LOGGER.info("Vulkan isolated runtime initialized successfully (" + trigger + ")");
                     DeveloperOverlayManager.recordApiLog("[Vulkan] Isolated runtime ready (" + trigger + ")");
                  } else {
                     String reason = VulkanIsolatedExecutor.failureReason();
                     String detail = reason != null && !reason.isBlank()
                        ? reason
                        : (failure != null ? failure.getMessage() : "runtime preflight returned unavailable");
                     LOGGER.warn("Vulkan isolated runtime preflight failed (" + trigger + "): " + detail);
                     VulkanRuntime.AvailabilitySnapshot snapshot = VulkanRuntime.snapshot();
                     GpuStartupDiagnostics.reportVulkan(
                        LOGGER,
                        -1,
                        snapshot.bindingPresent(),
                        true,
                        VulkanRuntime.runtimeMode(),
                        false,
                        "isolated runtime preflight: " + detail,
                        snapshot.devices()
                     );
                     DeveloperOverlayManager.recordApiLog("[Vulkan] Isolated runtime unavailable - " + detail);
                  }
               }
            );
      }
   }

   private static void markDisabled() {
      String message = "Vulkan probe skipped because enableGpuAcceleration=false";
      LOGGER.info(message);
      noteProbePending("GPU acceleration disabled in config");
      DeveloperOverlayManager.recordApiLog("[Vulkan] Probe skipped - GPU acceleration disabled in config");
   }

   private static void logProbeRuntimeUnavailable() {
      if (!unavailableLogged) {
         unavailableLogged = true;
         String message = "Vulkan backend unavailable - no in-process LWJGL Vulkan classes or embedded probe bundle present";
         LOGGER.info(message);
         DeveloperOverlayManager.recordApiLog("[Vulkan] " + message);
      }
   }

   private static void noteProbePending(String reason) {
      if (VulkanRuntime.hasBindings()) {
         VulkanProbeScheduler.InProcessVulkan.notePending(reason);
      } else {
         String detail = reason != null && !reason.isBlank() ? reason : "Vulkan probe pending";
         DeveloperOverlayManager.recordApiLog("[Vulkan] " + detail);
      }
   }

   private static boolean isAnyProbeRunning() {
      return VulkanRuntime.hasBindings() ? VulkanProbeScheduler.InProcessVulkan.isProbeRunning() : isolatedProbeRunning.get();
   }

   private static CompletableFuture<Boolean> forceProbe() {
      if (probeAlreadyResolved()) {
         succeeded = true;
         return CompletableFuture.completedFuture(true);
      }

      if (VulkanRuntime.hasBindings()) {
         return VulkanProbeScheduler.InProcessVulkan.forceProbe();
      }

      if (!isolatedProbeRunning.compareAndSet(false, true)) {
         return CompletableFuture.completedFuture(succeeded);
      }

      if (Thread.currentThread() != schedulerThread.get()) {
         CompletableFuture<Boolean> future = new CompletableFuture<>();
         SCHEDULER.submit(() -> {
            try {
               VulkanRuntime.AvailabilitySnapshot snapshot = VulkanRuntime.reprobe();
               future.complete(snapshot.available() || isolatedExecutionReady(snapshot));
            } catch (Throwable thr) {
               future.completeExceptionally(thr);
            } finally {
               isolatedProbeRunning.set(false);
            }
         });
         return future;
      }

      try {
         VulkanRuntime.AvailabilitySnapshot snapshot = VulkanRuntime.reprobe();
         return CompletableFuture.completedFuture(snapshot.available() || isolatedExecutionReady(snapshot));
      } catch (Throwable thr) {
         return CompletableFuture.failedFuture(thr);
      } finally {
         isolatedProbeRunning.set(false);
      }
   }

   private static String probeDeviceName() {
      if (VulkanRuntime.hasBindings()) {
         return VulkanProbeScheduler.InProcessVulkan.deviceName();
      }

      VulkanRuntime.AvailabilitySnapshot snapshot = VulkanRuntime.snapshot();
      return snapshot.devices().isEmpty() ? "unknown-vulkan-device" : snapshot.devices().get(0).name();
   }

   private static String probeFailureReason() {
      return VulkanRuntime.hasBindings() ? VulkanProbeScheduler.InProcessVulkan.failureReason() : VulkanRuntime.snapshot().failureReason();
   }

   private static boolean isolatedExecutionReady(VulkanRuntime.AvailabilitySnapshot snapshot) {
      return VulkanRuntime.runtimeMode() == VulkanRuntime.RuntimeMode.ISOLATED && snapshot != null && !snapshot.devices().isEmpty();
   }

   private static boolean probeAlreadyResolved() {
      VulkanRuntime.AvailabilitySnapshot snapshot = VulkanRuntime.cachedSnapshot();
      return snapshot != null && (snapshot.available() || isolatedExecutionReady(snapshot));
   }

   private static final class InProcessVulkan {
      static void notePending(String reason) {
         VulkanManager.notePending(reason);
      }

      static boolean isProbeRunning() {
         return VulkanManager.isProbeRunning();
      }

      static CompletableFuture<Boolean> forceProbe() {
         return VulkanManager.forceProbe();
      }

      static String deviceName() {
         return VulkanManager.deviceName();
      }

      static String failureReason() {
         return VulkanManager.runtimeStatus().failureReason();
      }
   }
}
