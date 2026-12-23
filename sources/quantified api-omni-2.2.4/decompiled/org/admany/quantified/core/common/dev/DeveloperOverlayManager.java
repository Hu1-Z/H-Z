package org.admany.quantified.core.common.dev;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.admany.quantified.api.model.QuantifiedStats;
import org.admany.quantified.core.common.async.core.AsyncManager;
import org.admany.quantified.core.common.gpu.backend.VulkanExecutionSupport;
import org.admany.quantified.core.common.opencl.core.OpenCLManager;
import org.admany.quantified.core.common.opencl.gpu.GPUMonitor;
import org.admany.quantified.core.common.opencl.gpu.probe.GpuTelemetryService;
import org.admany.quantified.core.common.parallel.metrics.ParallelMetrics;
import org.admany.quantified.core.common.telemetry.TelemetryService;
import org.admany.quantified.core.common.threading.pool.ThreadPoolStats;
import org.admany.quantified.core.common.threading.scaling.SystemLoadMonitor;
import oshi.SystemInfo;
import oshi.hardware.GraphicsCard;

public final class DeveloperOverlayManager {
   private static final Logger LOGGER = Logger.getLogger(DeveloperOverlayManager.class.getName());
   private static final ScheduledExecutorService EXECUTOR = Executors.newSingleThreadScheduledExecutor(r -> {
      Thread thread = new Thread(r, "quantified-dev-overlay");
      thread.setDaemon(true);
      return thread;
   });
   private static final AtomicBoolean overlayActive = new AtomicBoolean(false);
   private static final AtomicBoolean timelineActive = new AtomicBoolean(false);
   private static final AtomicBoolean replayActive = new AtomicBoolean(false);
   private static final AtomicBoolean autoHintsActive = new AtomicBoolean(true);
   private static final AtomicBoolean modSpotlightActive = new AtomicBoolean(false);
   private static final AtomicReference<DeveloperOverlayManager.OverlaySnapshot> latestSnapshot = new AtomicReference<>(
      DeveloperOverlayManager.OverlaySnapshot.empty()
   );
   private static final AtomicReference<List<DeveloperOverlayManager.AutoTuningHint>> latestHints = new AtomicReference<>(List.of());
   private static final AtomicReference<List<DeveloperOverlayManager.ModSpotlightEntry>> latestSpotlight = new AtomicReference<>(List.of());
   private static final Deque<DeveloperOverlayManager.TimelineEvent> timeline = new ArrayDeque<>();
   private static final Deque<String> apiLogs = new ArrayDeque<>();
   private static final Deque<DeveloperOverlayManager.OverlaySnapshot> replayBuffer = new ArrayDeque<>();
   private static final AtomicLong fallbackEventsTotal = new AtomicLong();
   private static final AtomicLong fallbackEventsRecent = new AtomicLong();
   private static final AtomicLong LAST_VALID_GPU_TEMP_BITS = new AtomicLong(Double.doubleToLongBits(Double.NaN));
   private static final int TIMELINE_CAPACITY = 180;
   private static final long GPU_ACTIVITY_GRACE_MS = 3500L;
   private static final int REPLAY_CAPACITY = 120;
   private static final int API_LOG_CAPACITY = 16384;
   private static final ExecutorService LOG_WRITER = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "quantified-api-log-writer");
      t.setDaemon(true);
      return t;
   });
   private static final Path API_LOG_PATH = Paths.get(System.getProperty("user.dir"), "quantified-api.log");
   private static final long ALERT_COOLDOWN_MS = 7500L;
   private static final long QUEUE_ALERT_THRESHOLD = 1024L;
   private static final double GPU_ALERT_UTIL = 0.92;
   private static final double GPU_BUSY_UTIL = 0.97;
   private static final double GPU_WARM_TEMP = 82.0;
   private static final double GPU_ALERT_TEMP = 90.0;
   private static final long MOD_HEADROOM_TARGET = 64L;
   private static ScheduledFuture<?> samplingTask;
   private static volatile long lastQueueAlertMs = 0L;
   private static volatile DeveloperOverlayManager.GpuSafeguardState lastGpuSafeguardState = DeveloperOverlayManager.GpuSafeguardState.CLEAR;

   private DeveloperOverlayManager() {
   }

   public static synchronized void enableOverlay(boolean enable) {
      if (enable != overlayActive.get()) {
         overlayActive.set(enable);
         if (enable) {
            if (samplingTask == null || samplingTask.isCancelled()) {
               samplingTask = EXECUTOR.scheduleAtFixedRate(DeveloperOverlayManager::sample, 0L, 1L, TimeUnit.SECONDS);
               LOGGER.info("Developer overlay sampler started");
            }
         } else {
            if (samplingTask != null) {
               samplingTask.cancel(false);
               samplingTask = null;
            }

            latestSnapshot.set(DeveloperOverlayManager.OverlaySnapshot.empty());
            latestHints.set(List.of());
            latestSpotlight.set(List.of());
            synchronized (timeline) {
               timeline.clear();
            }

            synchronized (replayBuffer) {
               replayBuffer.clear();
            }

            LOGGER.info("Developer overlay sampler stopped");
         }
      }
   }

   public static void setTimelineEnabled(boolean enabled) {
      timelineActive.set(enabled);
   }

   public static void setReplayEnabled(boolean enabled) {
      replayActive.set(enabled);
      if (!enabled) {
         synchronized (replayBuffer) {
            replayBuffer.clear();
         }
      }
   }

   public static void setAutoHintsEnabled(boolean enabled) {
      autoHintsActive.set(enabled);
      if (!enabled) {
         latestHints.set(List.of());
      }
   }

   public static void setModSpotlightEnabled(boolean enabled) {
      modSpotlightActive.set(enabled);
      if (!enabled) {
         latestSpotlight.set(List.of());
      }
   }

   private static void sample() {
      if (overlayActive.get()) {
         try {
            long now = System.currentTimeMillis();
            TelemetryService.SchedulerSnapshot schedulerSnapshot = TelemetryService.getLatest();
            ThreadPoolStats threadStats = AsyncManager.threadPoolStats();
            GPUMonitor.GPUStatus gpuStatus = OpenCLManager.getGPUStatus();
            int queueDepth = 0;
            int foregroundQueue = 0;
            int backgroundQueue = 0;
            int desiredFg = 0;
            int desiredBg = 0;
            double execRate = 0.0;
            if (threadStats != null) {
               foregroundQueue = threadStats.foregroundQueue();
               backgroundQueue = threadStats.backgroundQueue();
               queueDepth = foregroundQueue + backgroundQueue;
               desiredFg = threadStats.desiredForegroundWorkers();
               desiredBg = threadStats.desiredBackgroundWorkers();
            }

            if (schedulerSnapshot != null) {
               execRate = schedulerSnapshot.execRate;
            }

            long parallelActive = 0L;

            try {
               ParallelMetrics.Snapshot parallelSnapshot = ParallelMetrics.snapshot();
               if (parallelSnapshot != null && parallelSnapshot.modActiveSlices() != null) {
                  parallelActive = parallelSnapshot.modActiveSlices().values().stream().mapToLong(Long::longValue).sum();
               }
            } catch (Throwable var63) {
            }

            int parallelActiveInt = parallelActive >= 2147483647L ? Integer.MAX_VALUE : (int)parallelActive;
            long combined = queueDepth + parallelActive;
            int totalWork = combined >= 2147483647L ? Integer.MAX_VALUE : (int)combined;
            if (DeveloperFeatures.isStressTestEnabled() && LOGGER.isLoggable(Level.FINE)) {
               String logMsg = "Stress test active: tasks="
                  + queueDepth
                  + ", slices="
                  + parallelActiveInt
                  + ", fg="
                  + foregroundQueue
                  + ", bg="
                  + backgroundQueue
                  + ", execRate="
                  + execRate;
               LOGGER.fine(logMsg);
            }

            double gpuMemoryUtil = 0.0;
            double gpuComputeUtil = 0.0;
            double gpuTemperature = 0.0;
            long gpuVramBudgetBytes = 0L;
            long gpuVramUsedBytes = 0L;
            double gpuSystemUsageRatio = 0.0;
            boolean gpuStatusPresent = gpuStatus != null;
            if (gpuStatusPresent) {
               gpuMemoryUtil = gpuStatus.memoryUtilization();
               gpuComputeUtil = gpuStatus.computeUtilization();
               gpuTemperature = gpuStatus.temperatureC();
               gpuVramBudgetBytes = Math.max(0L, gpuStatus.totalVramBytes());
               gpuVramUsedBytes = Math.max(0L, gpuStatus.usedVramBytes());
               gpuSystemUsageRatio = Math.max(0.0, gpuStatus.systemUsageRatio());
            }

            boolean openclRuntimeAvailable = OpenCLManager.hasExecutableRuntime();
            boolean vulkanRuntimeAvailable = VulkanExecutionSupport.hasExecutableRuntime();
            boolean gpuAvailable = openclRuntimeAvailable || vulkanRuntimeAvailable;
            String deviceName = gpuStatusPresent ? gpuStatus.deviceName() : OpenCLManager.executableDeviceName();
            if ((deviceName == null || deviceName.isBlank()) && vulkanRuntimeAvailable) {
               deviceName = VulkanExecutionSupport.deviceName();
            }

            if (deviceName == null || deviceName.isBlank()) {
               deviceName = "Unknown GPU";
            }

            long openclActiveGpuTaskBytes = Math.max(0L, OpenCLManager.activeTaskVramBytes());
            int openclActiveGpuComputeUnits = Math.max(0, OpenCLManager.activeTaskComputeUnits());
            long vulkanActiveGpuTaskBytes = Math.max(0L, VulkanExecutionSupport.activeTaskVramBytes());
            int vulkanActiveGpuComputeUnits = Math.max(0, VulkanExecutionSupport.activeTaskComputeUnits());
            long activeGpuTaskBytes = openclActiveGpuTaskBytes + vulkanActiveGpuTaskBytes;
            int activeGpuComputeUnits = openclActiveGpuComputeUnits + vulkanActiveGpuComputeUnits;
            long lastGpuActivityMs = Math.max(OpenCLManager.lastTaskActivityMs(), VulkanExecutionSupport.lastTaskActivityMs());
            GpuTelemetryService.TelemetrySample telemetrySample = GpuTelemetryService.getInstance().latestSample();
            if (telemetrySample != null) {
               double telemetryTemp = telemetrySample.temperatureC();
               if (!Double.isNaN(telemetryTemp) && telemetryTemp > 0.0) {
                  gpuTemperature = gpuTemperature > 0.0 ? Math.max(gpuTemperature, telemetryTemp) : telemetryTemp;
               }

               if ((deviceName == null || deviceName.isBlank()) && telemetrySample.deviceName() != null && !telemetrySample.deviceName().isBlank()) {
                  deviceName = telemetrySample.deviceName();
               }
            }

            Map<?, ?> vulkanResidency = vulkanRuntimeAvailable ? VulkanExecutionSupport.residencySnapshot() : Map.of();
            if (gpuMemoryUtil <= 0.0 && !vulkanResidency.isEmpty()) {
               long reservedBytes = mapLong(vulkanResidency, "reservedBytes");
               long hardLimitBytes = mapLong(vulkanResidency, "hardLimitBytes");
               long localMemoryBytes = mapLong(vulkanResidency, "localMemoryBytes");
               long limitBytes = hardLimitBytes > 0L ? hardLimitBytes : localMemoryBytes;
               if (reservedBytes > 0L && limitBytes > 0L) {
                  gpuMemoryUtil = Math.min(1.0, (double)reservedBytes / limitBytes);
                  gpuVramUsedBytes = Math.max(gpuVramUsedBytes, reservedBytes);
                  gpuVramBudgetBytes = Math.max(gpuVramBudgetBytes, limitBytes);
               }
            }

            if (gpuVramBudgetBytes == 0L) {
               long totalVram = approximateSystemVram();
               if (totalVram > 0L) {
                  long estimatedBudget = Math.max(67108864L, totalVram / 4L);
                  gpuVramBudgetBytes = estimatedBudget;
               }
            }

            double lastValidTemp = Double.longBitsToDouble(LAST_VALID_GPU_TEMP_BITS.get());
            if (gpuTemperature > 0.0) {
               LAST_VALID_GPU_TEMP_BITS.set(Double.doubleToLongBits(gpuTemperature));
            } else if (!Double.isNaN(lastValidTemp) && lastValidTemp > 0.0) {
               gpuTemperature = lastValidTemp;
            } else {
               gpuTemperature = 0.0;
            }

            double systemLoad = SystemLoadMonitor.currentSystemLoad();
            long totalFallbacks = fallbackEventsTotal.get();
            long recentFallbacks = fallbackEventsRecent.getAndSet(0L);
            boolean qapiGpuActive = activeGpuTaskBytes > 0L || activeGpuComputeUnits > 0 || recentFallbacks > 0L;
            double telemetryUtil = telemetrySample != null ? normalizeGpuRatio(telemetrySample.computeUtilization()) : 0.0;
            gpuComputeUtil = normalizeDashboardGpuComputeUtil(
               gpuComputeUtil, telemetryUtil, qapiGpuActive, lastGpuActivityMs, openclRuntimeAvailable, vulkanRuntimeAvailable
            );
            if (timelineActive.get()) {
               maybeEmitAutomaticAlerts(now, totalWork, gpuMemoryUtil, gpuComputeUtil, gpuTemperature, qapiGpuActive);
            }

            List<DeveloperOverlayManager.TimelineEvent> timelineSnapshot = timelineActive.get() ? snapshotTimeline() : List.of();
            List<DeveloperOverlayManager.AutoTuningHint> hints = autoHintsActive.get()
               ? computeHints(
                  totalWork,
                  execRate,
                  gpuMemoryUtil,
                  gpuComputeUtil,
                  gpuTemperature,
                  recentFallbacks,
                  desiredFg,
                  desiredBg,
                  systemLoad,
                  gpuAvailable,
                  qapiGpuActive
               )
               : List.of();
            latestHints.set(hints);
            List<DeveloperOverlayManager.ModSpotlightEntry> spotlight = modSpotlightActive.get() ? computeModSpotlight() : List.of();
            latestSpotlight.set(spotlight);
            DeveloperOverlayManager.OverlaySnapshot snapshot = new DeveloperOverlayManager.OverlaySnapshot(
               now,
               gpuAvailable,
               gpuMemoryUtil,
               gpuComputeUtil,
               gpuTemperature,
               gpuVramBudgetBytes,
               gpuVramUsedBytes,
               gpuSystemUsageRatio,
               deviceName,
               queueDepth,
               foregroundQueue,
               backgroundQueue,
               parallelActiveInt,
               totalWork,
               desiredFg,
               desiredBg,
               execRate,
               systemLoad,
               totalFallbacks,
               recentFallbacks,
               timelineSnapshot,
               hints,
               spotlight
            );
            latestSnapshot.set(snapshot);
            if (replayActive.get()) {
               appendReplayFrame(snapshot);
            }
         } catch (Throwable throwable) {
            LOGGER.log(Level.WARNING, "Developer overlay sampling failed", throwable);
         }
      }
   }

   private static void maybeEmitAutomaticAlerts(
      long now, int queueDepth, double gpuMemoryUtil, double gpuComputeUtil, double gpuTemperature, boolean qapiGpuActive
   ) {
      if (queueDepth > 1024L && now - lastQueueAlertMs > 7500L) {
         lastQueueAlertMs = now;
         recordTimelineEvent(
            new DeveloperOverlayManager.TimelineEvent(
               now,
               DeveloperOverlayManager.TimelineEventType.BACKPRESSURE,
               "Async queues exceeded 1024",
               queueDepth,
               gpuMemoryUtil,
               gpuComputeUtil,
               gpuTemperature,
               null
            )
         );
      }

      if (!qapiGpuActive) {
         lastGpuSafeguardState = DeveloperOverlayManager.GpuSafeguardState.CLEAR;
      } else {
         DeveloperOverlayManager.GpuSafeguardState safeguardState = classifyGpuSafeguard(gpuMemoryUtil, gpuComputeUtil, gpuTemperature);
         DeveloperOverlayManager.GpuSafeguardState previousState = lastGpuSafeguardState;
         if (safeguardState == DeveloperOverlayManager.GpuSafeguardState.CLEAR) {
            lastGpuSafeguardState = DeveloperOverlayManager.GpuSafeguardState.CLEAR;
         } else {
            boolean stateChanged = safeguardState != previousState;
            boolean escalated = safeguardState.severity() > previousState.severity();
            if (stateChanged || escalated) {
               lastGpuSafeguardState = safeguardState;
               recordTimelineEvent(
                  new DeveloperOverlayManager.TimelineEvent(
                     now,
                     DeveloperOverlayManager.TimelineEventType.GPU_SAFEGUARD,
                     safeguardState.message(),
                     queueDepth,
                     gpuMemoryUtil,
                     gpuComputeUtil,
                     gpuTemperature,
                     null
                  )
               );
            }
         }
      }
   }

   private static double normalizeDashboardGpuComputeUtil(
      double currentUtil, double telemetryUtil, boolean qapiGpuActive, long lastGpuActivityMs, boolean openclRuntimeAvailable, boolean vulkanRuntimeAvailable
   ) {
      double normalizedCurrent = normalizeGpuRatio(currentUtil);
      double normalizedTelemetry = normalizeGpuRatio(telemetryUtil);
      if (qapiGpuActive) {
         if (normalizedCurrent > 0.0) {
            return Math.max(normalizedCurrent, normalizedTelemetry);
         } else {
            return !openclRuntimeAvailable && !vulkanRuntimeAvailable ? 0.0 : normalizedTelemetry;
         }
      } else {
         long now = System.currentTimeMillis();
         boolean recentlyActive = lastGpuActivityMs > 0L && now - lastGpuActivityMs < 3500L;
         return recentlyActive ? Math.min(Math.max(normalizedCurrent, normalizedTelemetry), 0.35) : 0.0;
      }
   }

   private static double normalizeGpuRatio(double value) {
      if (!Double.isFinite(value) || value <= 0.0) {
         return 0.0;
      } else {
         return value > 1.5 ? Math.min(1.0, value / 100.0) : Math.min(1.0, value);
      }
   }

   private static long mapLong(Map<?, ?> values, String key) {
      return values.get(key) instanceof Number number ? number.longValue() : 0L;
   }

   private static DeveloperOverlayManager.GpuSafeguardState classifyGpuSafeguard(double gpuMemoryUtil, double gpuComputeUtil, double gpuTemperature) {
      if (gpuTemperature > 90.0) {
         return DeveloperOverlayManager.GpuSafeguardState.THERMAL;
      } else if (gpuMemoryUtil > 0.92) {
         return DeveloperOverlayManager.GpuSafeguardState.VRAM_PRESSURE;
      } else {
         return gpuComputeUtil > 0.97 && gpuTemperature >= 82.0
            ? DeveloperOverlayManager.GpuSafeguardState.SATURATED
            : DeveloperOverlayManager.GpuSafeguardState.CLEAR;
      }
   }

   private static List<DeveloperOverlayManager.TimelineEvent> snapshotTimeline() {
      synchronized (timeline) {
         return timeline.isEmpty() ? List.of() : List.copyOf(timeline);
      }
   }

   private static void appendReplayFrame(DeveloperOverlayManager.OverlaySnapshot snapshot) {
      synchronized (replayBuffer) {
         if (replayBuffer.size() >= 120) {
            replayBuffer.pollFirst();
         }

         replayBuffer.addLast(snapshot);
      }
   }

   private static List<DeveloperOverlayManager.AutoTuningHint> computeHints(
      int queueDepth,
      double execRate,
      double gpuMemoryUtil,
      double gpuComputeUtil,
      double gpuTemperature,
      long recentFallbacks,
      int desiredFg,
      int desiredBg,
      double systemLoad,
      boolean gpuAvailable,
      boolean qapiGpuActive
   ) {
      List<DeveloperOverlayManager.AutoTuningHint> hints = new ArrayList<>();
      if (queueDepth > 512) {
         hints.add(
            new DeveloperOverlayManager.AutoTuningHint(
               DeveloperOverlayManager.HintSeverity.WARNING, "Queue depth above 512 - increase worker threads or reduce submission volume."
            )
         );
      } else if (queueDepth > 256) {
         hints.add(
            new DeveloperOverlayManager.AutoTuningHint(
               DeveloperOverlayManager.HintSeverity.INFO, "Queue depth above 256 - investigate recent submission spikes or backlog sources."
            )
         );
      }

      if (execRate < 5.0 && queueDepth > 64) {
         hints.add(
            new DeveloperOverlayManager.AutoTuningHint(
               DeveloperOverlayManager.HintSeverity.WARNING, "Low execution rate despite queued work - workers may be saturated or blocked."
            )
         );
      }

      if (qapiGpuActive && (gpuMemoryUtil > 0.85 || gpuComputeUtil > 0.85 || gpuTemperature > 90.0)) {
         hints.add(
            new DeveloperOverlayManager.AutoTuningHint(
               DeveloperOverlayManager.HintSeverity.WARNING, "GPU is under heavy load. Increased fallbacks to CPU are likely."
            )
         );
      }

      if (recentFallbacks > 0L) {
         hints.add(
            new DeveloperOverlayManager.AutoTuningHint(
               DeveloperOverlayManager.HintSeverity.INFO, recentFallbacks + " GPU task(s) fell back to CPU in the last interval."
            )
         );
      }

      if (queueDepth == 0 && execRate > 0.0) {
         hints.add(
            new DeveloperOverlayManager.AutoTuningHint(DeveloperOverlayManager.HintSeverity.OK, "Queues are clear - system is processing tasks efficiently.")
         );
      }

      if (execRate > 50.0) {
         hints.add(
            new DeveloperOverlayManager.AutoTuningHint(
               DeveloperOverlayManager.HintSeverity.INFO, "High execution rate detected - async scheduler is highly active."
            )
         );
      }

      if (qapiGpuActive && gpuTemperature > 75.0 && gpuTemperature <= 90.0 && execRate == 0.0) {
         hints.add(
            new DeveloperOverlayManager.AutoTuningHint(
               DeveloperOverlayManager.HintSeverity.WARNING,
               "Tasks are queuing but not being processed - verify worker threads are active and not blocked by long operations or deadlocks."
            )
         );
      }

      if (systemLoad > 0.8) {
         hints.add(new DeveloperOverlayManager.AutoTuningHint(DeveloperOverlayManager.HintSeverity.WARNING, "System CPU load > 80%!"));
      }

      if (desiredFg + desiredBg >= Runtime.getRuntime().availableProcessors()) {
         hints.add(
            new DeveloperOverlayManager.AutoTuningHint(
               DeveloperOverlayManager.HintSeverity.INFO,
               "Async workers are near the available CPU core count - profile and shorten CPU-heavy tasks or reduce worker concurrency."
            )
         );
      }

      boolean stressActive = DeveloperFeatures.isStressTestEnabled();
      StressTestController.StressTestProfile activeProfile = DeveloperFeatures.getStressTestProfile();
      boolean isGpuTestActive = stressActive && activeProfile == StressTestController.StressTestProfile.GPU_TEST;
      if (!isGpuTestActive && (stressActive || queueDepth > 100) && gpuAvailable && gpuComputeUtil < 0.5 && execRate < 20.0) {
         String reason = stressActive ? "Stress test active" : "High queue depth";
         hints.add(
            new DeveloperOverlayManager.AutoTuningHint(
               DeveloperOverlayManager.HintSeverity.INFO,
               reason + " with heavy CPU load - enable GPU (OpenCL) acceleration where supported to reduce CPU pressure."
            )
         );
      }

      if (hints.isEmpty()) {
         hints.add(new DeveloperOverlayManager.AutoTuningHint(DeveloperOverlayManager.HintSeverity.OK, "System stable - no tuning suggestions at the moment."));
      }

      return hints;
   }

   private static List<DeveloperOverlayManager.ModSpotlightEntry> computeModSpotlight() {
      try {
         QuantifiedStats.GlobalStats global = QuantifiedStats.getGlobalStats();
         return global.modStats.isEmpty()
            ? List.of()
            : global.modStats
               .values()
               .stream()
               .sorted((a, b) -> Long.compare(b.tasksInFlight(), a.tasksInFlight()))
               .limit(3L)
               .map(
                  mod -> new DeveloperOverlayManager.ModSpotlightEntry(
                     mod.modId, mod.version, mod.tasksInFlight(), Math.max(0L, 64L - mod.tasksInFlight()), mod.cacheHitRate()
                  )
               )
               .toList();
      } catch (Throwable throwable) {
         LOGGER.log(Level.FINE, "Failed to compute mod spotlight", throwable);
         return List.of();
      }
   }

   public static void recordTimelineEvent(DeveloperOverlayManager.TimelineEvent event) {
      Objects.requireNonNull(event, "event");
      if (overlayActive.get() && timelineActive.get()) {
         synchronized (timeline) {
            if (timeline.size() >= 180) {
               timeline.pollFirst();
            }

            timeline.addLast(event);
         }
      }
   }

   public static void recordFallbackEvent(String reason, String modId) {
      fallbackEventsTotal.incrementAndGet();
      fallbackEventsRecent.incrementAndGet();
      if (timelineActive.get()) {
         long now = System.currentTimeMillis();
         recordTimelineEvent(
            new DeveloperOverlayManager.TimelineEvent(now, DeveloperOverlayManager.TimelineEventType.GPU_FALLBACK, reason, 0, 0.0, 0.0, 0.0, modId)
         );
      }
   }

   public static void recordApiLog(String line) {
      if (line != null) {
         if (!line.startsWith("[Quantified]")) {
            line = "[Quantified] " + line;
         }

         synchronized (apiLogs) {
            if (apiLogs.size() >= 16384) {
               apiLogs.pollFirst();
            }

            apiLogs.addLast(line);
         }

         String toWrite = line + System.lineSeparator();
         LOG_WRITER.submit(() -> {
            try {
               Files.writeString(API_LOG_PATH, toWrite, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (Throwable t) {
               LOGGER.log(Level.FINE, "Failed to persist API log line", t);
            }
         });
      }
   }

   public static void addApiLog(String line) {
      if (line != null) {
         if (!line.startsWith("[Quantified]")) {
            line = "[Quantified] " + line;
         }

         synchronized (apiLogs) {
            if (apiLogs.size() >= 16384) {
               apiLogs.pollFirst();
            }

            apiLogs.addLast(line);
         }
      }
   }

   public static DeveloperOverlayManager.OverlaySnapshot latestSnapshot() {
      return latestSnapshot.get();
   }

   public static List<DeveloperOverlayManager.TimelineEvent> timelineEvents() {
      return !timelineActive.get() ? List.of() : snapshotTimeline();
   }

   public static List<String> apiLogLines() {
      synchronized (apiLogs) {
         return apiLogs.isEmpty() ? List.of() : List.copyOf(apiLogs);
      }
   }

   public static List<DeveloperOverlayManager.OverlaySnapshot> replayFrames() {
      if (!replayActive.get()) {
         return List.of();
      }

      synchronized (replayBuffer) {
         return replayBuffer.isEmpty() ? List.of() : List.copyOf(replayBuffer);
      }
   }

   public static List<DeveloperOverlayManager.AutoTuningHint> autoTuningHints() {
      return latestHints.get();
   }

   public static List<DeveloperOverlayManager.ModSpotlightEntry> modSpotlight() {
      return latestSpotlight.get();
   }

   public static long fallbackEventsTotal() {
      return fallbackEventsTotal.get();
   }

   public static DeveloperOverlayManager.DeveloperDiagnosticsView diagnosticsView() {
      return new DeveloperOverlayManager.DeveloperDiagnosticsView(latestSnapshot.get(), autoTuningHints(), modSpotlight(), timelineEvents(), replayFrames());
   }

   private static long approximateSystemVram() {
      try {
         SystemInfo info = new SystemInfo();
         List<GraphicsCard> cards = info.getHardware().getGraphicsCards();
         if (cards != null) {
            for (GraphicsCard card : cards) {
               if (card != null && card.getVRam() > 0L) {
                  return card.getVRam();
               }
            }
         }
      } catch (Throwable var4) {
      }

      return 0L;
   }

   public record AutoTuningHint(DeveloperOverlayManager.HintSeverity severity, String message) {
   }

   public record DeveloperDiagnosticsView(
      DeveloperOverlayManager.OverlaySnapshot snapshot,
      List<DeveloperOverlayManager.AutoTuningHint> hints,
      List<DeveloperOverlayManager.ModSpotlightEntry> spotlight,
      List<DeveloperOverlayManager.TimelineEvent> timeline,
      List<DeveloperOverlayManager.OverlaySnapshot> replayFrames
   ) {
   }

   private enum GpuSafeguardState {
      CLEAR(0, ""),
      SATURATED(1, "GPU is heavily saturated and warming up"),
      VRAM_PRESSURE(2, "GPU VRAM pressure is high"),
      THERMAL(3, "GPU temperature exceeds 90C");

      private final int severity;
      private final String message;

      GpuSafeguardState(int severity, String message) {
         this.severity = severity;
         this.message = message;
      }

      public int severity() {
         return this.severity;
      }

      public String message() {
         return this.message;
      }
   }

   public enum HintSeverity {
      OK,
      INFO,
      WARNING;
   }

   public record ModSpotlightEntry(String modId, String version, long tasksInFlight, long estimatedHeadroom, double cacheHitRate) {
   }

   public record OverlaySnapshot(
      long timestamp,
      boolean gpuAvailable,
      double gpuMemoryUtil,
      double gpuComputeUtil,
      double gpuTemperature,
      long gpuVramBudgetBytes,
      long gpuVramUsedBytes,
      double gpuSystemUsageRatio,
      String deviceName,
      int queueDepth,
      int foregroundQueue,
      int backgroundQueue,
      int parallelActiveSlices,
      int totalWork,
      int desiredForegroundWorkers,
      int desiredBackgroundWorkers,
      double schedulerExecRate,
      double cpuSystemLoad,
      long fallbackTotal,
      long fallbackRecent,
      List<DeveloperOverlayManager.TimelineEvent> timeline,
      List<DeveloperOverlayManager.AutoTuningHint> hints,
      List<DeveloperOverlayManager.ModSpotlightEntry> spotlight
   ) {
      public static DeveloperOverlayManager.OverlaySnapshot empty() {
         return new DeveloperOverlayManager.OverlaySnapshot(
            System.currentTimeMillis(),
            false,
            0.0,
            0.0,
            0.0,
            0L,
            0L,
            0.0,
            "Unknown GPU",
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            0.0,
            0.0,
            0L,
            0L,
            List.of(),
            List.of(),
            List.of()
         );
      }
   }

   public record TimelineEvent(
      long timestamp,
      DeveloperOverlayManager.TimelineEventType type,
      String message,
      int queueDepth,
      double gpuMemoryUtil,
      double gpuComputeUtil,
      double gpuTemperature,
      String modId
   ) {
   }

   public enum TimelineEventType {
      GPU_FALLBACK,
      GPU_SAFEGUARD,
      BACKPRESSURE,
      STRESS_TEST,
      CUSTOM;
   }
}
