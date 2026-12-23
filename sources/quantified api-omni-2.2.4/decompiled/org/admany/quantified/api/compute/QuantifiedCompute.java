package org.admany.quantified.api.compute;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import org.admany.quantified.api.opencl.QuantifiedOpenCL;
import org.admany.quantified.api.vulkan.QuantifiedVulkan;
import org.admany.quantified.core.common.util.TaskScheduler;

public final class QuantifiedCompute {
   private QuantifiedCompute() {
   }

   public static <T> QuantifiedCompute.Builder<T> builder(String modId, String taskName, long taskKey) {
      return new QuantifiedCompute.Builder<>(modId, taskName, taskKey);
   }

   private static QuantifiedOpenCL.Complexity mapComplexity(QuantifiedCompute.Complexity complexity) {
      return switch (complexity) {
         case SIMPLE -> QuantifiedOpenCL.Complexity.SIMPLE;
         case MODERATE -> QuantifiedOpenCL.Complexity.MODERATE;
         case COMPLEX -> QuantifiedOpenCL.Complexity.COMPLEX;
         case MASSIVE -> QuantifiedOpenCL.Complexity.MASSIVE;
      };
   }

   private static QuantifiedOpenCL.WorkloadKind mapKind(QuantifiedCompute.WorkloadKind kind) {
      return switch (kind) {
         case GENERAL -> QuantifiedOpenCL.WorkloadKind.GENERAL;
         case VECTOR_MATH -> QuantifiedOpenCL.WorkloadKind.VECTOR_MATH;
         case MATRIX_MATH -> QuantifiedOpenCL.WorkloadKind.MATRIX_MATH;
         case STATISTICAL -> QuantifiedOpenCL.WorkloadKind.STATISTICAL;
         case SIMULATION -> QuantifiedOpenCL.WorkloadKind.SIMULATION;
         case SIGNAL_PROCESSING -> QuantifiedOpenCL.WorkloadKind.SIGNAL_PROCESSING;
         case SPATIAL_ANALYSIS -> QuantifiedOpenCL.WorkloadKind.SPATIAL_ANALYSIS;
      };
   }

   private static TaskScheduler.TaskComplexity mapSchedulerComplexity(QuantifiedCompute.Complexity complexity) {
      return switch (complexity) {
         case SIMPLE -> TaskScheduler.TaskComplexity.SIMPLE;
         case MODERATE -> TaskScheduler.TaskComplexity.MODERATE;
         case COMPLEX -> TaskScheduler.TaskComplexity.COMPLEX;
         case MASSIVE -> TaskScheduler.TaskComplexity.MASSIVE;
      };
   }

   private static TaskScheduler.TaskType mapSchedulerKind(QuantifiedCompute.WorkloadKind kind) {
      return switch (kind) {
         case GENERAL -> TaskScheduler.TaskType.GENERAL;
         case VECTOR_MATH -> TaskScheduler.TaskType.VECTOR_MATH;
         case MATRIX_MATH -> TaskScheduler.TaskType.MATRIX_MATH;
         case STATISTICAL -> TaskScheduler.TaskType.STATISTICAL;
         case SIMULATION -> TaskScheduler.TaskType.SIMULATION;
         case SIGNAL_PROCESSING -> TaskScheduler.TaskType.SIGNAL_PROCESSING;
         case SPATIAL_ANALYSIS -> TaskScheduler.TaskType.SPATIAL_ANALYSIS;
      };
   }

   private static QuantifiedVulkan.Complexity mapVulkanComplexity(QuantifiedCompute.Complexity complexity) {
      return switch (complexity) {
         case SIMPLE -> QuantifiedVulkan.Complexity.SIMPLE;
         case MODERATE -> QuantifiedVulkan.Complexity.MODERATE;
         case COMPLEX -> QuantifiedVulkan.Complexity.COMPLEX;
         case MASSIVE -> QuantifiedVulkan.Complexity.MASSIVE;
      };
   }

   private static QuantifiedVulkan.WorkloadKind mapVulkanKind(QuantifiedCompute.WorkloadKind kind) {
      return switch (kind) {
         case GENERAL -> QuantifiedVulkan.WorkloadKind.GENERAL;
         case VECTOR_MATH -> QuantifiedVulkan.WorkloadKind.VECTOR_MATH;
         case MATRIX_MATH -> QuantifiedVulkan.WorkloadKind.MATRIX_MATH;
         case STATISTICAL -> QuantifiedVulkan.WorkloadKind.STATISTICAL;
         case SIMULATION -> QuantifiedVulkan.WorkloadKind.SIMULATION;
         case SIGNAL_PROCESSING -> QuantifiedVulkan.WorkloadKind.SIGNAL_PROCESSING;
         case SPATIAL_ANALYSIS -> QuantifiedVulkan.WorkloadKind.SPATIAL_ANALYSIS;
      };
   }

   public static final class Builder<T> {
      private final String modId;
      private final String taskName;
      private final long taskKey;
      private Supplier<T> cpuFallback;
      private QuantifiedOpenCL.Workload<T> openclWorkload;
      private QuantifiedVulkan.Workload<T> vulkanWorkload;
      private long dataSizeBytes = 4096L;
      private int parallelUnits = 256;
      private QuantifiedCompute.Complexity complexity = QuantifiedCompute.Complexity.MODERATE;
      private QuantifiedCompute.WorkloadKind kind = QuantifiedCompute.WorkloadKind.GENERAL;
      private Duration timeout;
      private boolean threadSafe = true;
      private boolean allowMainThreadRerouting = true;
      private GpuBackendPreference backendPreference = GpuBackendPreference.AUTO;

      private Builder(String modId, String taskName, long taskKey) {
         this.modId = Objects.requireNonNull(modId, "modId");
         this.taskName = Objects.requireNonNull(taskName, "taskName");
         this.taskKey = taskKey;
      }

      public QuantifiedCompute.Builder<T> cpuFallback(Supplier<T> cpuFallback) {
         this.cpuFallback = Objects.requireNonNull(cpuFallback, "cpuFallback");
         return this;
      }

      public QuantifiedCompute.Builder<T> openclWorkload(QuantifiedOpenCL.Workload<T> openclWorkload) {
         this.openclWorkload = Objects.requireNonNull(openclWorkload, "openclWorkload");
         return this;
      }

      public QuantifiedCompute.Builder<T> vulkanWorkload(QuantifiedVulkan.Workload<T> vulkanWorkload) {
         this.vulkanWorkload = Objects.requireNonNull(vulkanWorkload, "vulkanWorkload");
         return this;
      }

      public QuantifiedCompute.Builder<T> dataSizeBytes(long dataSizeBytes) {
         if (dataSizeBytes > 0L) {
            this.dataSizeBytes = dataSizeBytes;
         }

         return this;
      }

      public QuantifiedCompute.Builder<T> parallelUnits(int parallelUnits) {
         if (parallelUnits > 0) {
            this.parallelUnits = parallelUnits;
         }

         return this;
      }

      public QuantifiedCompute.Builder<T> complexity(QuantifiedCompute.Complexity complexity) {
         this.complexity = Objects.requireNonNull(complexity, "complexity");
         return this;
      }

      public QuantifiedCompute.Builder<T> kind(QuantifiedCompute.WorkloadKind kind) {
         this.kind = Objects.requireNonNull(kind, "kind");
         return this;
      }

      public QuantifiedCompute.Builder<T> timeout(Duration timeout) {
         this.timeout = timeout;
         return this;
      }

      public QuantifiedCompute.Builder<T> threadSafe() {
         return this.threadSafe(true);
      }

      public QuantifiedCompute.Builder<T> notThreadSafe() {
         return this.threadSafe(false);
      }

      public QuantifiedCompute.Builder<T> threadSafe(boolean threadSafe) {
         this.threadSafe = threadSafe;
         return this;
      }

      public QuantifiedCompute.Builder<T> allowMainThreadRerouting(boolean allowMainThreadRerouting) {
         this.allowMainThreadRerouting = allowMainThreadRerouting;
         return this;
      }

      public QuantifiedCompute.Builder<T> backendPreference(GpuBackendPreference backendPreference) {
         this.backendPreference = Objects.requireNonNullElse(backendPreference, GpuBackendPreference.AUTO);
         return this;
      }

      public QuantifiedCompute.Builder<T> preferVulkan() {
         return this.backendPreference(GpuBackendPreference.VULKAN_PREFERRED);
      }

      public QuantifiedCompute.Builder<T> preferOpenCL() {
         return this.backendPreference(GpuBackendPreference.OPENCL_PREFERRED);
      }

      public QuantifiedCompute.Builder<T> requireVulkan() {
         return this.backendPreference(GpuBackendPreference.VULKAN_REQUIRED);
      }

      public QuantifiedCompute.Builder<T> requireOpenCL() {
         return this.backendPreference(GpuBackendPreference.OPENCL_REQUIRED);
      }

      public QuantifiedCompute.Builder<T> cpuOnly() {
         return this.backendPreference(GpuBackendPreference.CPU_ONLY);
      }

      public CompletableFuture<T> submit() {
         this.validate();
         Object gpuTask = null;
         if (this.vulkanWorkload != null) {
            gpuTask = QuantifiedVulkan.<T>builder(this.modId, this.taskName, this.taskKey)
               .cpuFallback(this.cpuFallback)
               .workload(this.vulkanWorkload)
               .dataSizeBytes(this.dataSizeBytes)
               .parallelUnits(this.parallelUnits)
               .complexity(QuantifiedCompute.mapVulkanComplexity(this.complexity))
               .kind(QuantifiedCompute.mapVulkanKind(this.kind))
               .timeout(this.timeout)
               .allowMainThreadRerouting(this.allowMainThreadRerouting)
               .buildTask();
         } else if (this.openclWorkload != null) {
            gpuTask = QuantifiedOpenCL.<T>builder(this.modId, this.taskName, this.taskKey)
               .cpuFallback(this.cpuFallback)
               .workload(this.openclWorkload)
               .dataSizeBytes(this.dataSizeBytes)
               .parallelUnits(this.parallelUnits)
               .complexity(QuantifiedCompute.mapComplexity(this.complexity))
               .kind(QuantifiedCompute.mapKind(this.kind))
               .timeout(this.timeout)
               .allowMainThreadRerouting(this.allowMainThreadRerouting)
               .buildTask();
         }

         return TaskScheduler.submitComputeTask(
            this.modId,
            this.taskName,
            this.taskKey,
            this.cpuFallback,
            gpuTask,
            this.dataSizeBytes,
            this.parallelUnits,
            QuantifiedCompute.mapSchedulerComplexity(this.complexity),
            QuantifiedCompute.mapSchedulerKind(this.kind),
            this.timeout,
            this.allowMainThreadRerouting,
            this.backendPreference,
            this.threadSafe
         );
      }

      private void validate() {
         Objects.requireNonNull(this.cpuFallback, "cpuFallback");
         if (this.openclWorkload != null && this.vulkanWorkload != null) {
            throw new IllegalStateException("QuantifiedCompute.Builder only accepts one GPU workload at a time");
         }
      }
   }

   public enum Complexity {
      SIMPLE,
      MODERATE,
      COMPLEX,
      MASSIVE;
   }

   public enum WorkloadKind {
      GENERAL,
      VECTOR_MATH,
      MATRIX_MATH,
      STATISTICAL,
      SIMULATION,
      SIGNAL_PROCESSING,
      SPATIAL_ANALYSIS;
   }
}
