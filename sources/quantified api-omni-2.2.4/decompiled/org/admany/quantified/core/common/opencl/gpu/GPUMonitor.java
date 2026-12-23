package org.admany.quantified.core.common.opencl.gpu;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.admany.quantified.core.common.config.MultithreadingConfig;
import org.admany.quantified.core.common.dev.DeveloperOverlayManager;
import org.admany.quantified.core.common.opencl.core.OpenCLRuntime;
import org.admany.quantified.core.common.opencl.gpu.memory.GPUMemoryManager;
import org.admany.quantified.core.common.opencl.gpu.probe.GpuTelemetryService;
import org.admany.quantified.core.common.opencl.gpu.probe.HardwareProbeService;
import org.admany.quantified.core.common.opencl.gpu.synthetic.SyntheticGPUMonitor;
import org.admany.quantified.core.common.opencl.gpu.task.GPUTaskTracker;
import org.admany.quantified.core.common.opencl.gpu.thermal.ThermalManager;
import org.apache.logging.log4j.LogManager;

public final class GPUMonitor {
   private static final Logger JUL_LOGGER = Logger.getLogger(GPUMonitor.class.getName());
   private static final org.apache.logging.log4j.Logger LOG4J_LOGGER = LogManager.getLogger(GPUMonitor.class);
   private static final Handler BRIDGE = new Handler() {
      @Override
      public void publish(LogRecord record) {
         if (this.isLoggable(record)) {
            String msg = record.getMessage();
            Throwable thrown = record.getThrown();
            Level lvl = record.getLevel();
            if (lvl.intValue() >= Level.SEVERE.intValue()) {
               GPUMonitor.LOG4J_LOGGER.error(msg, thrown);
            } else if (lvl.intValue() >= Level.WARNING.intValue()) {
               GPUMonitor.LOG4J_LOGGER.warn(msg, thrown);
            } else if (lvl.intValue() >= Level.INFO.intValue()) {
               GPUMonitor.LOG4J_LOGGER.info(msg, thrown);
            } else {
               GPUMonitor.LOG4J_LOGGER.debug(msg, thrown);
            }
         }
      }

      @Override
      public void flush() {
      }

      @Override
      public void close() {
      }
   };
   private static final Logger LOGGER = JUL_LOGGER;
   private static final long MONITORING_INTERVAL_MS = 1000L;
   private static final double MEMORY_ACCEPTANCE_LIMIT = 0.95;
   private static final double COMPUTE_ACCEPTANCE_LIMIT = 0.99;
   private static final long MIN_SAFETY_BYTES = 67108864L;
   private static final long API_ACTIVITY_GRACE_MS = 3500L;
   private final AtomicReference<GPUMonitor.GPUStatus> lastStatus = new AtomicReference<>();
   private final AtomicBoolean gpuStatusLogged = new AtomicBoolean();
   private volatile double lastLoggedTemp = Double.NaN;
   private volatile double lastLoggedUtil = Double.NaN;
   private volatile double lastLoggedSystemUsage = Double.NaN;
   private volatile long lastLoggedVramUsed = -1L;
   private volatile boolean monitoring;
   private Thread monitorThread;
   private volatile int totalComputeUnits = 64;
   private volatile String deviceName = "Unknown GPU";
   private final GPUMemoryManager memoryManager = new GPUMemoryManager();
   private final GPUTaskTracker taskTracker = new GPUTaskTracker();
   private final ThermalManager thermalManager = new ThermalManager();
   private final SyntheticGPUMonitor syntheticMonitor = new SyntheticGPUMonitor(this.memoryManager, this.taskTracker, this.thermalManager);

   private GPUMonitor() {
   }

   public static GPUMonitor getInstance() {
      return GPUMonitor.Holder.INSTANCE;
   }

   public long estimatedActiveVramBytes() {
      return getInstance().taskTracker.estimatedActiveVramBytes();
   }

   public int activeComputeUnits() {
      return getInstance().taskTracker.getActiveComputeUnits();
   }

   public long lastTaskActivityMs() {
      return getInstance().taskTracker.getLastTaskActivityMs();
   }

   public synchronized void configure(long detectedVramBytes, int detectedComputeUnits, String deviceName) {
      this.memoryManager.configureVram(detectedVramBytes);
      if (detectedComputeUnits > 0) {
         this.totalComputeUnits = detectedComputeUnits;
      }

      String systemName = HardwareProbeService.getGPUNameFromSystem();
      this.deviceName = !systemName.equals("Unknown GPU") ? systemName : (deviceName != null && !deviceName.isBlank() ? deviceName : "Unknown GPU");
      GpuTelemetryService.getInstance().setPreferredDeviceName(this.deviceName);
      this.syntheticMonitor.clearSyntheticState();
      this.taskTracker.clearTracking();
   }

   public GPUMonitor.TaskSample beginTask(long estimatedVramBytes, int estimatedComputeUnits) {
      return this.taskTracker.beginTask(estimatedVramBytes, estimatedComputeUnits);
   }

   public void endTask(GPUMonitor.TaskSample sample) {
      this.taskTracker.endTask(sample);
   }

   public void recordFallback() {
      this.taskTracker.recordFallback();
   }

   public void start() {
      if (!this.monitoring) {
         this.monitoring = true;
         this.monitorThread = new Thread(this::monitorLoop, "gpu-monitor");
         this.monitorThread.setDaemon(true);
         this.monitorThread.start();
         LOGGER.info("GPU monitoring synthesiser started");
      }
   }

   public void stop() {
      this.monitoring = false;
      if (this.monitorThread != null) {
         this.monitorThread.interrupt();

         try {
            this.monitorThread.join(1000L);
         } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
         }

         this.monitorThread = null;
      }

      this.taskTracker.clearTracking();
      this.lastStatus.set(null);
      LOGGER.info("GPU monitoring synthesiser stopped");
   }

   public synchronized void clearMemoryTracking() {
      this.taskTracker.clearTracking();
      this.syntheticMonitor.clearSyntheticState();
      this.memoryManager.resetBaseline();
      DeveloperOverlayManager.recordApiLog("[OpenCL] GPU memory tracking forcibly cleared");
   }

   public boolean canAcceptTask(long estimatedVramBytes, int estimatedComputeUnits) {
      GPUMonitor.GPUStatus status = this.lastStatus.get();
      if (status == null) {
         return true;
      }

      long totalBytes = Math.max(0L, status.totalVramBytes());
      long usedBytes = Math.max(0L, status.usedVramBytes());
      long availableVram = Math.max(0L, totalBytes - usedBytes);
      long safetyHeadroom = Math.max(67108864L, totalBytes / 12L);
      long adjustedEstimate = Math.max(estimatedVramBytes, 33554432L);
      long requiredHeadroom = Math.max(safetyHeadroom, adjustedEstimate / 2L);
      if (availableVram <= 0L) {
         return false;
      }

      double memoryUtil = status.memoryUtilization();
      if (availableVram < requiredHeadroom) {
         if (memoryUtil >= 0.995) {
            return false;
         }

         if (availableVram + requiredHeadroom < adjustedEstimate) {
            return false;
         }
      }

      if (memoryUtil > 0.95 && availableVram < safetyHeadroom) {
         return false;
      } else {
         double remainingCompute = Math.max(0.0, 1.0 - status.computeUtilization());
         double requestedCompute = (double)estimatedComputeUnits / Math.max(1, status.totalComputeUnits());
         if (remainingCompute < requestedCompute * 0.9 && status.computeUtilization() >= 0.995) {
            return false;
         } else {
            return status.temperatureC() > 95.0 ? false : !(status.computeUtilization() > 0.99) || !(remainingCompute < 0.05);
         }
      }
   }

   public GPUMonitor.GPUStatus getStatus() {
      GPUMonitor.GPUStatus status = this.lastStatus.get();
      return status == null
         ? new GPUMonitor.GPUStatus(Instant.now(), this.memoryManager.getTotalVramBytes(), 0L, this.totalComputeUnits, 0.0, 40.0, this.deviceName, 0.0)
         : status;
   }

   public boolean isThermallyLimited() {
      return this.thermalManager.isThermallyLimited();
   }

   public synchronized void refreshNow() {
      try {
         GPUMonitor.GPUStatus status = this.queryGPUStatus();
         this.lastStatus.set(status);
      } catch (Throwable t) {
         DeveloperOverlayManager.recordApiLog("[OpenCL] Synchronous GPU refresh failed: " + t.getMessage());
      }
   }

   public synchronized void updateDeviceName(String newName) {
      if (newName != null && !newName.isBlank()) {
         this.deviceName = newName;
      }
   }

   private void monitorLoop() {
      while (this.monitoring && !Thread.currentThread().isInterrupted()) {
         try {
            GPUMonitor.GPUStatus status = this.queryGPUStatus();
            this.lastStatus.set(status);
            Thread.sleep(1000L);
         } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            break;
         } catch (Exception exception) {
            try {
               Thread.sleep(1000L);
            } catch (InterruptedException interrupted) {
               Thread.currentThread().interrupt();
               break;
            }
         }
      }
   }

   private GPUMonitor.GPUStatus queryGPUStatus() {
      OpenCLRuntime.snapshot();
      GpuTelemetryService telemetryService = GpuTelemetryService.getInstance();
      GpuTelemetryService.TelemetrySample telemetrySample = telemetryService.latestSample();
      double telemetryTemp = telemetrySample != null ? telemetrySample.temperatureC() : Double.NaN;
      double resolvedTemp = Double.NaN;
      if (!Double.isNaN(telemetryTemp) && telemetryTemp > 0.0) {
         resolvedTemp = telemetryTemp;
      }

      if (!Double.isNaN(resolvedTemp) && resolvedTemp > 0.0) {
         this.thermalManager.updateThermalLimiter(resolvedTemp);
      }

      if (telemetrySample == null) {
         return this.syntheticMonitor.generateSyntheticStatus(this.totalComputeUnits, this.deviceName);
      }

      String reportedName = telemetrySample.deviceName() != null && !telemetrySample.deviceName().isBlank() ? telemetrySample.deviceName() : this.deviceName;
      long totalMemoryBytes = telemetrySample.totalMemoryBytes() > 0L ? telemetrySample.totalMemoryBytes() : this.memoryManager.getConfiguredVramBytes();
      if (totalMemoryBytes > 0L) {
         long configured = this.memoryManager.getConfiguredVramBytes();
         long tolerance = Math.max(33554432L, configured > 0L ? configured / 10L : 0L);
         if (configured <= 0L || Math.abs(totalMemoryBytes - configured) > tolerance) {
            this.memoryManager.configureVram(totalMemoryBytes);
         }
      }

      long configuredTotal = this.memoryManager.getConfiguredVramBytes() > 0L ? this.memoryManager.getConfiguredVramBytes() : totalMemoryBytes;
      long usedBytes = telemetrySample.usedMemoryBytes();
      long activeVramBytes = Math.max(0L, this.taskTracker.getActiveVramBytes());
      if (usedBytes <= 0L && activeVramBytes > 0L) {
         usedBytes = activeVramBytes;
      }

      if (configuredTotal > 0L) {
         usedBytes = Math.max(0L, Math.min(usedBytes, configuredTotal));
      } else {
         usedBytes = Math.max(0L, usedBytes);
      }

      this.memoryManager.updateBaseline(usedBytes);
      long apiUsageBytes = this.memoryManager.getAdjustedUsed(usedBytes);
      GPUMemoryManager.BudgetSnapshot budget = this.memoryManager.evaluate(usedBytes);
      long apiBudgetBytes = Math.max(1L, budget.apiBudgetBytes());
      long cappedUsage = Math.min(apiUsageBytes, apiBudgetBytes);
      int activeCompute = Math.max(0, this.taskTracker.getActiveComputeUnits());
      double telemetryComputeUtil = normalizeRatio(telemetrySample.computeUtilization());
      double activeComputeUtil = normalizeRatio((double)activeCompute / Math.max(1, this.totalComputeUnits));
      long nowMs = System.currentTimeMillis();
      boolean recentlyActive = nowMs - this.taskTracker.getLastTaskActivityMs() < 3500L;
      double computeUtil;
      if (activeCompute > 0) {
         computeUtil = Math.max(activeComputeUtil, telemetryComputeUtil);
      } else if (recentlyActive) {
         computeUtil = Math.min(Math.max(activeComputeUtil, telemetryComputeUtil), 0.35);
      } else {
         computeUtil = 0.0;
      }

      double finalTemperature = !Double.isNaN(resolvedTemp) ? resolvedTemp : 0.0;
      GPUMonitor.GPUStatus status = new GPUMonitor.GPUStatus(
         Instant.now(), apiBudgetBytes, cappedUsage, this.totalComputeUnits, computeUtil, finalTemperature, reportedName, budget.systemUsageRatio()
      );
      boolean shouldLog = !this.gpuStatusLogged.get()
         && (
            Double.isNaN(this.lastLoggedTemp)
               || Math.abs(finalTemperature - this.lastLoggedTemp) >= 0.5
               || Double.isNaN(this.lastLoggedUtil)
               || Math.abs(computeUtil * 100.0 - this.lastLoggedUtil) >= 1.0
               || Math.abs(cappedUsage - this.lastLoggedVramUsed) >= 52428800L
               || Double.isNaN(this.lastLoggedSystemUsage)
               || Math.abs(budget.systemUsageRatio() * 100.0 - this.lastLoggedSystemUsage) >= 2.0
         );
      if (shouldLog) {
         DeveloperOverlayManager.recordApiLog(
            String.format(
               "[OpenCL] GPU - Temp: %.1fC | Util: %.0f%% | VRAM cache: %d/%d MB (system %.0f%% used)",
               finalTemperature,
               computeUtil * 100.0,
               Math.max(0L, cappedUsage) / 1048576L,
               Math.max(1L, apiBudgetBytes) / 1048576L,
               budget.systemUsageRatio() * 100.0
            )
         );
         this.lastLoggedTemp = finalTemperature;
         this.lastLoggedUtil = computeUtil * 100.0;
         this.lastLoggedVramUsed = cappedUsage;
         this.lastLoggedSystemUsage = budget.systemUsageRatio() * 100.0;
         this.gpuStatusLogged.set(true);
      }

      return status;
   }

   private static double normalizeRatio(double value) {
      if (!Double.isFinite(value) || value <= 0.0) {
         return 0.0;
      } else {
         return value > 1.5 ? Math.min(1.0, value / 100.0) : Math.min(1.0, value);
      }
   }

   static {
      JUL_LOGGER.setUseParentHandlers(false);

      for (Handler h : JUL_LOGGER.getHandlers()) {
         JUL_LOGGER.removeHandler(h);
      }

      JUL_LOGGER.addHandler(BRIDGE);
      Level configured = Level.ALL;
      if (MultithreadingConfig.CONFIG != null) {
         MultithreadingConfig.Config config = MultithreadingConfig.CONFIG;
         if (!config.logToConsole) {
            configured = Level.OFF;
         } else if ("TRACE".equalsIgnoreCase(config.logLevel)) {
            configured = Level.FINEST;
         } else if ("DEBUG".equalsIgnoreCase(config.logLevel)) {
            configured = Level.FINE;
         } else if ("WARN".equalsIgnoreCase(config.logLevel) || "WARNING".equalsIgnoreCase(config.logLevel)) {
            configured = Level.WARNING;
         } else if ("ERROR".equalsIgnoreCase(config.logLevel)) {
            configured = Level.SEVERE;
         } else {
            configured = Level.INFO;
         }
      }

      BRIDGE.setLevel(configured);
      JUL_LOGGER.setLevel(configured);
   }

   public record GPUStatus(
      Instant timestamp,
      long totalVramBytes,
      long usedVramBytes,
      int totalComputeUnits,
      double computeUtilization,
      double temperatureC,
      String deviceName,
      double systemUsageRatio
   ) {
      public double memoryUtilization() {
         return this.totalVramBytes == 0L ? 0.0 : (double)this.usedVramBytes / this.totalVramBytes;
      }
   }

   private static final class Holder {
      static final GPUMonitor INSTANCE = new GPUMonitor();
   }

   public record TaskSample(long estimatedVramBytes, int estimatedComputeUnits, long startedNanos) {
   }
}
