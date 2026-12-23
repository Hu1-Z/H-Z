package org.admany.quantified.core.common.opencl.gpu.synthetic;

import java.time.Instant;
import org.admany.quantified.core.common.opencl.gpu.GPUMonitor;
import org.admany.quantified.core.common.opencl.gpu.memory.GPUMemoryManager;
import org.admany.quantified.core.common.opencl.gpu.task.GPUTaskTracker;
import org.admany.quantified.core.common.opencl.gpu.thermal.ThermalManager;
import org.admany.quantified.core.common.telemetry.TelemetryService;

public final class SyntheticGPUMonitor {
   private static final double BASE_MEMORY_FOOTPRINT = 0.0;
   private static final double BASE_TEMPERATURE = 40.0;
   private static final double MAX_TEMPERATURE_C = 90.0;
   private volatile double smoothedMemory = 0.0;
   private volatile double smoothedCompute = 0.0;
   private volatile double smoothedTemperature = 40.0;
   private final GPUMemoryManager memoryManager;
   private final GPUTaskTracker taskTracker;
   private final ThermalManager thermalManager;

   public SyntheticGPUMonitor(GPUMemoryManager memoryManager, GPUTaskTracker taskTracker, ThermalManager thermalManager) {
      this.memoryManager = memoryManager;
      this.taskTracker = taskTracker;
      this.thermalManager = thermalManager;
   }

   public void clearSyntheticState() {
      this.smoothedMemory = 0.0;
      this.smoothedCompute = 0.0;
      this.smoothedTemperature = 40.0;
   }

   public GPUMonitor.GPUStatus generateSyntheticStatus(int totalComputeUnits, String deviceName) {
      long nowMs = System.currentTimeMillis();
      int activeCompute = totalComputeUnits > 0 ? (int)clamp((double)this.taskTracker.getActiveComputeUnits() / totalComputeUnits, 0.0, 1.2) : 0;
      TelemetryService.SchedulerSnapshot scheduler = TelemetryService.getLatest();
      if (scheduler != null) {
         double queueFactor = clamp(scheduler.queueSize / 384.0, 0.0, 1.0);
         double execFactor = clamp(scheduler.execRate / 180.0, 0.0, 1.0);
         activeCompute = (int)clamp(activeCompute + queueFactor * 0.35 + execFactor * 0.25, 0.0, 1.2);
      }

      this.smoothedCompute = smooth(this.smoothedCompute * 0.96, activeCompute, 0.32);
      long activeBytes = Math.max(0L, this.taskTracker.getActiveVramBytes());
      double activeMemory = this.memoryManager.getTotalVramBytes() > 0L ? clamp((double)activeBytes / this.memoryManager.getTotalVramBytes(), 0.0, 0.95) : 0.0;
      double targetMemory = clamp(0.0 + activeMemory, 0.0, 0.97);
      this.smoothedMemory = smooth(this.smoothedMemory, targetMemory, 0.28);
      if (activeBytes == 0L) {
         this.smoothedMemory = clamp(this.smoothedMemory - 0.01, 0.0, 0.97);
      }

      int fallbackPulse = this.taskTracker.getFallbackHeat();
      double fallbackBoost = fallbackPulse * 1.6;
      boolean recentlyActive = nowMs - this.taskTracker.getLastTaskActivityMs() < 3500L;
      double tempTarget = clamp(40.0 + this.smoothedCompute * 32.0 + this.smoothedMemory * 18.0 + fallbackBoost, 40.0, 90.0);
      double alpha = recentlyActive ? 0.3 : 0.18;
      this.smoothedTemperature = smooth(this.smoothedTemperature, tempTarget, alpha);
      if (!recentlyActive) {
         this.smoothedTemperature = clamp(this.smoothedTemperature - 0.18, 38.0, 90.0);
      }

      this.thermalManager.updateThermalLimiter(this.smoothedTemperature);
      long usedBytes = Math.min(this.memoryManager.getTotalVramBytes(), Math.max(0L, Math.round(this.smoothedMemory * this.memoryManager.getTotalVramBytes())));
      double computeUtil = clamp(this.smoothedCompute, 0.0, 1.0);
      double temperature = clamp(this.smoothedTemperature, 36.0, 90.0);
      return new GPUMonitor.GPUStatus(
         Instant.now(),
         this.memoryManager.getTotalVramBytes(),
         usedBytes,
         totalComputeUnits,
         computeUtil,
         temperature,
         deviceName,
         clamp(this.smoothedMemory, 0.0, 1.0)
      );
   }

   private static double smooth(double current, double target, double alpha) {
      return current + (target - current) * clamp(alpha, 0.0, 1.0);
   }

   private static double clamp(double value, double min, double max) {
      if (value < min) {
         return min;
      } else {
         return value > max ? max : value;
      }
   }
}
