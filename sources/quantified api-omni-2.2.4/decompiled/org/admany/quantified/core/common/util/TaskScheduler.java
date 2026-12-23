package org.admany.quantified.core.common.util;

import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.admany.quantified.api.QuantifiedAPI;
import org.admany.quantified.api.compute.GpuBackendPreference;
import org.admany.quantified.api.compute.GpuBackendType;
import org.admany.quantified.api.opencl.QuantifiedOpenCL;
import org.admany.quantified.api.vulkan.QuantifiedVulkan;
import org.admany.quantified.core.common.async.core.AsyncManager;
import org.admany.quantified.core.common.async.core.PriorityScheduler;
import org.admany.quantified.core.common.async.gpu.GpuWorkloadRegistry;
import org.admany.quantified.core.common.async.gpu.OpenClBatchWorkload;
import org.admany.quantified.core.common.async.gpu.OpenClIsolatedBatchWorkload;
import org.admany.quantified.core.common.async.gpu.VulkanBatchWorkload;
import org.admany.quantified.core.common.async.gpu.VulkanIsolatedBatchWorkload;
import org.admany.quantified.core.common.async.task.PriorityTaskType;
import org.admany.quantified.core.common.async.task.TaskMetadata;
import org.admany.quantified.core.common.config.MultithreadingConfig;
import org.admany.quantified.core.common.gpu.backend.GpuBackendRouter;
import org.admany.quantified.core.common.gpu.backend.VulkanExecutionSupport;
import org.admany.quantified.core.common.gpu.backend.VulkanRuntime;
import org.admany.quantified.core.common.opencl.cache.TieredGpuCache;
import org.admany.quantified.core.common.opencl.core.ApiOpenClTaskWrapper;
import org.admany.quantified.core.common.opencl.core.CacheableOpenCLTask;
import org.admany.quantified.core.common.opencl.core.OpenCLIsolatedExecutor;
import org.admany.quantified.core.common.opencl.core.OpenCLManager;
import org.admany.quantified.core.common.opencl.core.OpenCLTask;
import org.admany.quantified.core.common.opencl.gpu.GPUMonitor;
import org.admany.quantified.core.common.vulkan.core.ApiVulkanTaskWrapper;
import org.admany.quantified.core.common.vulkan.core.VulkanIsolatedExecutor;
import org.admany.quantified.core.common.vulkan.core.VulkanManager;
import org.admany.quantified.core.common.vulkan.core.VulkanTask;

public final class TaskScheduler {
   private static final Logger LOGGER = Logger.getLogger(TaskScheduler.class.getName());
   private static final long MIN_GPU_DATA_SIZE = 4096L;
   private static final long OPTIMAL_GPU_DATA_SIZE = 52428800L;
   private static final int MIN_PARALLEL_UNITS = 256;
   private static final double GPU_SPEEDUP_THRESHOLD = 1.05;
   private static final long GPU_AGGRESSIVE_MIN_BYTES = 1024L;
   private static final double DEFAULT_GPU_AGGRESSIVE_UTIL_LIMIT = 0.7;
   private static final long DEFAULT_GPU_BATCH_TARGET_NANOS = 2000000L;
   private static final double GPU_BATCH_EMA_ALPHA = 0.2;
   private static final double LATENCY_EMA_ALPHA = 0.15;
   private static final AtomicLong totalTasksScheduled = new AtomicLong(0L);
   private static final AtomicLong gpuTasksExecuted = new AtomicLong(0L);
   private static final AtomicLong cpuTasksExecuted = new AtomicLong(0L);
   private static final AtomicLong emaCpuNanos = new AtomicLong(0L);
   private static final AtomicLong emaGpuNanos = new AtomicLong(0L);
   private static volatile double runtimeGpuAggressiveUtilLimit = 0.7;
   private static volatile long runtimeGpuBatchTargetNanos = 2000000L;
   private static TaskMetadata.GpuBatchWorkload gpuBatchWorkload = OpenClBatchWorkload.INSTANCE;

   private TaskScheduler() {
   }

   public static <T> CompletableFuture<T> submitComputeTask(
      String modId,
      String taskName,
      long taskKey,
      Supplier<T> cpuImplementation,
      Object gpuTask,
      long dataSizeBytes,
      int parallelUnits,
      TaskScheduler.TaskComplexity complexity,
      TaskScheduler.TaskType type,
      Duration timeout,
      boolean allowMainThreadRerouting
   ) {
      return submitComputeTask(
         modId,
         taskName,
         taskKey,
         cpuImplementation,
         gpuTask,
         dataSizeBytes,
         parallelUnits,
         complexity,
         type,
         timeout,
         allowMainThreadRerouting,
         GpuBackendPreference.AUTO
      );
   }

   public static <T> CompletableFuture<T> submitComputeTask(
      String modId,
      String taskName,
      long taskKey,
      Supplier<T> cpuImplementation,
      Object gpuTask,
      long dataSizeBytes,
      int parallelUnits,
      TaskScheduler.TaskComplexity complexity,
      TaskScheduler.TaskType type,
      Duration timeout,
      boolean allowMainThreadRerouting,
      GpuBackendPreference backendPreference
   ) {
      return submitComputeTask(
         modId,
         taskName,
         taskKey,
         cpuImplementation,
         gpuTask,
         dataSizeBytes,
         parallelUnits,
         complexity,
         type,
         timeout,
         allowMainThreadRerouting,
         backendPreference,
         true
      );
   }

   public static <T> CompletableFuture<T> submitComputeTask(
      String modId,
      String taskName,
      long taskKey,
      Supplier<T> cpuImplementation,
      Object gpuTask,
      long dataSizeBytes,
      int parallelUnits,
      TaskScheduler.TaskComplexity complexity,
      TaskScheduler.TaskType type,
      Duration timeout,
      boolean allowMainThreadRerouting,
      GpuBackendPreference backendPreference,
      boolean threadSafe
   ) {
      OpenCLTask<T> effectiveOpenClTask = null;
      VulkanTask<T> effectiveVulkanTask = null;
      QuantifiedOpenCL.ApiOpenClTask<T> apiOpenClTask = null;
      QuantifiedVulkan.ApiVulkanTask<T> apiVulkanTask = null;
      if (gpuTask instanceof OpenCLTask) {
         effectiveOpenClTask = (OpenCLTask<T>)gpuTask;
      } else if (gpuTask instanceof QuantifiedOpenCL.ApiOpenClTask) {
         apiOpenClTask = (QuantifiedOpenCL.ApiOpenClTask<T>)gpuTask;
         effectiveOpenClTask = new ApiOpenClTaskWrapper<>(apiOpenClTask);
      } else if (gpuTask instanceof VulkanTask) {
         effectiveVulkanTask = (VulkanTask<T>)gpuTask;
      } else if (gpuTask instanceof QuantifiedVulkan.ApiVulkanTask) {
         apiVulkanTask = (QuantifiedVulkan.ApiVulkanTask<T>)gpuTask;
         effectiveVulkanTask = new ApiVulkanTaskWrapper<>(apiVulkanTask);
      }

      if (effectiveOpenClTask instanceof CacheableOpenCLTask<?> cacheableTask) {
         String cacheKey = cacheableTask.cacheKey();
         if (cacheKey != null && !cacheKey.isBlank()) {
            TieredGpuCache.CacheHit hit = OpenCLManager.cacheGet(modId, cacheKey);
            if (hit.present() && hit.data() != null) {
               try {
                  T cached = (T)cacheableTask.decodeResult(hit.data());
                  if (cached != null) {
                     return CompletableFuture.completedFuture(cached);
                  }
               } catch (Throwable var28) {
               }
            }
         }
      }

      boolean isolatedOpenClEligible = apiOpenClTask != null && !OpenCLManager.isAvailable() && OpenCLManager.hasExecutableRuntime();
      boolean isolatedVulkanEligible = apiVulkanTask != null && !VulkanExecutionSupport.inProcessAvailable() && VulkanExecutionSupport.hasExecutableRuntime();
      TaskScheduler.TaskAnalysis analysis = analyzeTask(dataSizeBytes, parallelUnits, complexity, type);
      GpuBackendPreference effectivePreference = normalizeBackendPreference(modId, backendPreference);
      GpuBackendRouter.Selection backendSelection = GpuBackendRouter.selectBackend(
         modId,
         effectivePreference,
         effectiveOpenClTask != null,
         OpenCLManager.isAvailable() || isolatedOpenClEligible,
         effectiveVulkanTask != null,
         VulkanRuntime.isAvailable() || isolatedVulkanEligible
      );
      TaskScheduler.ExecutionPlatform platform = decidePlatform(
         analysis,
         effectiveOpenClTask,
         effectiveVulkanTask,
         backendSelection.backendType(),
         effectivePreference,
         isolatedOpenClEligible,
         isolatedVulkanEligible
      );
      LOGGER.fine(
         () -> String.format(
            "Task '%s' scheduled for %s (data: %d bytes, parallel: %d, complexity: %s)", taskName, platform, dataSizeBytes, parallelUnits, complexity
         )
      );
      boolean gpuSelected = platform == TaskScheduler.ExecutionPlatform.GPU
         && (
            backendSelection.backendType() == GpuBackendType.OPENCL && effectiveOpenClTask != null
               || backendSelection.backendType() == GpuBackendType.VULKAN && effectiveVulkanTask != null
         );
      if (gpuSelected) {
         recordGpuTaskScheduled();
         if (backendSelection.backendType() == GpuBackendType.VULKAN) {
            GpuWorkloadRegistry.register(taskKey, effectiveVulkanTask);
         } else {
            GpuWorkloadRegistry.register(taskKey, effectiveOpenClTask);
         }
      } else {
         recordCpuTaskScheduled();
      }

      TaskMetadata metadata = buildMetadata(
         analysis,
         gpuSelected,
         backendSelection.backendType(),
         effectivePreference,
         modId,
         taskName,
         dataSizeBytes,
         parallelUnits,
         complexity,
         type,
         isolatedOpenClEligible,
         isolatedVulkanEligible
      );
      if (QuantifiedAPI.isPrintDebugLogs()) {
         LOGGER.fine("[DEBUG] TaskScheduler: Routing task " + taskKey + " via AsyncManager (gpuSelected=" + gpuSelected + ")");
      }

      if (gpuSelected) {
         Supplier<CompletableFuture<T>> asyncSupplier = () -> resolveGpuOrCpu(taskKey, cpuImplementation);
         return AsyncManager.submitAsync(
            taskKey, PriorityTaskType.BUILDING, PriorityTaskType.BUILDING.defaultScore(), asyncSupplier, timeout, threadSafe, modId, metadata
         );
      } else {
         Supplier<T> measuredCpu = () -> executeMeasuredCpu(cpuImplementation);
         return AsyncManager.submitSync(
            taskKey, PriorityTaskType.BUILDING, PriorityTaskType.BUILDING.defaultScore(), measuredCpu, timeout, threadSafe, modId, metadata
         );
      }
   }

   public static <T> CompletableFuture<T> submitComputeTask(
      String modId, String taskName, long taskKey, Supplier<T> cpuImplementation, Object gpuTask, long dataSizeBytes, int parallelUnits
   ) {
      return submitComputeTask(
         modId,
         taskName,
         taskKey,
         cpuImplementation,
         gpuTask,
         dataSizeBytes,
         parallelUnits,
         TaskScheduler.TaskComplexity.MODERATE,
         TaskScheduler.TaskType.GENERAL,
         null,
         true
      );
   }

   public static <T> CompletableFuture<T> submitCpuTask(String modId, String taskName, long taskKey, Supplier<T> implementation, Duration timeout) {
      recordCpuTaskScheduled();
      return AsyncManager.submitSync(taskKey, PriorityTaskType.BUILDING, PriorityTaskType.BUILDING.defaultScore(), implementation, timeout, true, modId);
   }

   public static <T> CompletableFuture<T> submitSpatialAnalysisTask(
      String modId, String taskName, long taskKey, Supplier<T> cpuImplementation, Object gpuTask, long dataSizeBytes, int parallelUnits
   ) {
      return submitComputeTask(
         modId,
         taskName,
         taskKey,
         cpuImplementation,
         gpuTask,
         dataSizeBytes,
         parallelUnits,
         TaskScheduler.TaskComplexity.COMPLEX,
         TaskScheduler.TaskType.SPATIAL_ANALYSIS,
         null,
         true
      );
   }

   public static <T> CompletableFuture<T> submitMassiveDataTask(
      String modId, String taskName, long taskKey, Supplier<T> cpuImplementation, Object gpuTask, long dataSizeBytes, int parallelUnits
   ) {
      return submitComputeTask(
         modId,
         taskName,
         taskKey,
         cpuImplementation,
         gpuTask,
         dataSizeBytes,
         parallelUnits,
         TaskScheduler.TaskComplexity.MASSIVE,
         TaskScheduler.TaskType.GENERAL,
         null,
         true
      );
   }

   private static TaskScheduler.TaskAnalysis analyzeTask(
      long dataSizeBytes, int parallelUnits, TaskScheduler.TaskComplexity complexity, TaskScheduler.TaskType type
   ) {
      double parallelismRatio = (double)parallelUnits / Math.max(1L, dataSizeBytes / 1024L);
      double transferCostMs = dataSizeBytes / 1048576.0 * 10.0;
      double expectedSpeedup = calculateExpectedSpeedup(complexity, type, dataSizeBytes, parallelUnits);
      boolean dataSizeEfficient = dataSizeBytes >= 4096L;
      boolean dataSizeOptimal = dataSizeBytes >= 52428800L;
      return new TaskScheduler.TaskAnalysis(
         dataSizeBytes, parallelUnits, complexity, type, parallelismRatio, transferCostMs, expectedSpeedup, dataSizeEfficient, dataSizeOptimal
      );
   }

   private static TaskMetadata buildMetadata(
      TaskScheduler.TaskAnalysis analysis,
      boolean gpuSelected,
      GpuBackendType backendType,
      GpuBackendPreference backendPreference,
      String modId,
      String taskName,
      long dataSizeBytes,
      int parallelUnits,
      TaskScheduler.TaskComplexity complexity,
      TaskScheduler.TaskType type,
      boolean isolatedOpenClEligible,
      boolean isolatedVulkanEligible
   ) {
      TaskMetadata.Builder builder = TaskMetadata.builder();
      double estimatedCost = Math.max(1.0, dataSizeBytes / 4096.0);
      builder.estimatedCost(estimatedCost);
      if (taskName != null && !taskName.isBlank()) {
         builder.affinityKey(taskName);
      } else {
         builder.affinityKey(modId + ":" + type.name());
      }

      int preferredBatch = Math.max(4, Math.min(64, Math.max(1, parallelUnits / 64)));
      if (gpuSelected) {
         preferredBatch = adjustGpuPreferredBatch(preferredBatch);
      }

      int preferred = Math.max(1, preferredBatch);
      builder.preferredBatchSize(preferred);
      builder.maximumBatchSize(Math.max(preferred, preferred * 2));
      if (gpuSelected) {
         builder.gpuPreferred(true);
         TaskMetadata.GpuBatchWorkload workload = resolveGpuBatchWorkload(backendType, isolatedOpenClEligible, isolatedVulkanEligible);
         builder.batchable(workload != null);
         if (workload != null) {
            builder.gpuWorkload(workload);
         }

         if (backendPreference != null && (backendPreference.requiresOpenCL() || backendPreference.requiresVulkan())
            || analysis.dataSizeOptimal()
            || complexity == TaskScheduler.TaskComplexity.MASSIVE) {
            builder.gpuRequired(true);
         }
      } else {
         builder.batchable(false);
      }

      return builder.build();
   }

   private static TaskMetadata.GpuBatchWorkload resolveGpuBatchWorkload(
      GpuBackendType backendType, boolean isolatedOpenClEligible, boolean isolatedVulkanEligible
   ) {
      if (backendType != GpuBackendType.VULKAN) {
         return backendType == GpuBackendType.OPENCL && isolatedOpenClEligible && !OpenCLManager.isAvailable()
            ? OpenClIsolatedBatchWorkload.INSTANCE
            : gpuBatchWorkload;
      } else if (VulkanExecutionSupport.inProcessAvailable()) {
         return VulkanBatchWorkload.INSTANCE;
      } else {
         return isolatedVulkanEligible ? VulkanIsolatedBatchWorkload.INSTANCE : null;
      }
   }

   private static TaskScheduler.ExecutionPlatform decidePlatform(
      TaskScheduler.TaskAnalysis analysis,
      OpenCLTask<?> openClTask,
      VulkanTask<?> vulkanTask,
      GpuBackendType backendType,
      GpuBackendPreference backendPreference,
      boolean isolatedOpenClEligible,
      boolean isolatedVulkanEligible
   ) {
      if (backendType == GpuBackendType.VULKAN) {
         return decideVulkanPlatform(analysis, vulkanTask, backendPreference, isolatedVulkanEligible);
      } else {
         return backendType == GpuBackendType.OPENCL
            ? decideOpenClPlatform(analysis, openClTask, backendPreference, isolatedOpenClEligible)
            : TaskScheduler.ExecutionPlatform.CPU;
      }
   }

   private static GpuBackendPreference normalizeBackendPreference(String modId, GpuBackendPreference backendPreference) {
      return GpuBackendRouter.resolvePreference(modId, backendPreference);
   }

   private static TaskScheduler.ExecutionPlatform decideOpenClPlatform(
      TaskScheduler.TaskAnalysis analysis, OpenCLTask<?> gpuTask, GpuBackendPreference backendPreference, boolean isolatedOpenClEligible
   ) {
      if (gpuTask != null && (OpenCLManager.isAvailable() || isolatedOpenClEligible)) {
         boolean forceOpenCl = MultithreadingConfig.CONFIG != null
            && MultithreadingConfig.CONFIG.enableGpuAcceleration
            && MultithreadingConfig.CONFIG.openclForced;
         boolean capacityOk = canGpuAcceptTask(analysis, gpuTask, isolatedOpenClEligible);
         if (!capacityOk) {
            if (forceOpenCl) {
               LOGGER.fine(() -> "GPU capacity limit reached while OpenCL forcing enabled; routing task to CPU to avoid VRAM exhaustion.");
            }

            return TaskScheduler.ExecutionPlatform.CPU;
         } else if (backendPreference != null && backendPreference.requiresOpenCL()) {
            return TaskScheduler.ExecutionPlatform.GPU;
         } else {
            return !forceOpenCl && !shouldPreferGpu(analysis) ? decideGpuByAnalysis(analysis) : TaskScheduler.ExecutionPlatform.GPU;
         }
      } else {
         return TaskScheduler.ExecutionPlatform.CPU;
      }
   }

   private static TaskScheduler.ExecutionPlatform decideVulkanPlatform(
      TaskScheduler.TaskAnalysis analysis, VulkanTask<?> gpuTask, GpuBackendPreference backendPreference, boolean isolatedVulkanEligible
   ) {
      if (gpuTask != null && (VulkanRuntime.isAvailable() || isolatedVulkanEligible)) {
         boolean required = backendPreference != null && backendPreference.requiresVulkan();
         if (!canGpuAcceptTask(analysis, gpuTask, isolatedVulkanEligible, required)) {
            return TaskScheduler.ExecutionPlatform.CPU;
         } else {
            return required ? TaskScheduler.ExecutionPlatform.GPU : decideGpuByAnalysis(analysis);
         }
      } else {
         return TaskScheduler.ExecutionPlatform.CPU;
      }
   }

   private static TaskScheduler.ExecutionPlatform decideGpuByAnalysis(TaskScheduler.TaskAnalysis analysis) {
      if (!analysis.dataSizeEfficient) {
         return TaskScheduler.ExecutionPlatform.CPU;
      } else if ((
            analysis.complexity == TaskScheduler.TaskComplexity.MODERATE
               || analysis.complexity == TaskScheduler.TaskComplexity.COMPLEX
               || analysis.complexity == TaskScheduler.TaskComplexity.MASSIVE
         )
         && analysis.expectedSpeedup >= 1.05) {
         return TaskScheduler.ExecutionPlatform.GPU;
      } else if (analysis.dataSizeOptimal && analysis.parallelUnits >= 256) {
         return TaskScheduler.ExecutionPlatform.GPU;
      } else {
         return analysis.parallelismRatio > 0.1 && analysis.expectedSpeedup >= 1.05 ? TaskScheduler.ExecutionPlatform.GPU : TaskScheduler.ExecutionPlatform.CPU;
      }
   }

   private static boolean shouldPreferGpu(TaskScheduler.TaskAnalysis analysis) {
      if (analysis == null) {
         return false;
      }

      if (analysis.dataSizeBytes() < 1024L) {
         return false;
      }

      if (analysis.expectedSpeedup() < 1.0) {
         return false;
      }

      GPUMonitor.GPUStatus status = OpenCLManager.getGPUStatus();
      if (status == null) {
         return false;
      }

      double adaptiveUtilLimit = resolveAdaptiveGpuUtilLimit();
      return status.computeUtilization() > adaptiveUtilLimit ? false : !(status.memoryUtilization() > adaptiveUtilLimit);
   }

   private static boolean canGpuAcceptTask(TaskScheduler.TaskAnalysis analysis, OpenCLTask<?> gpuTask, boolean isolatedOpenClEligible) {
      if (gpuTask == null) {
         return false;
      }

      if (!OpenCLManager.isAvailable()) {
         return isolatedOpenClEligible;
      }

      try {
         PriorityScheduler.SchedulerSnapshot schedulerSnapshot = AsyncManager.schedulerSnapshot();
         int queueDepth = Math.max(0, schedulerSnapshot.foregroundQueue() + schedulerSnapshot.backgroundQueue());
         if (queueDepth > 0 && shouldTemporarilyPreferCpu(queueDepth)) {
            if (LOGGER.isLoggable(Level.FINE)) {
               LOGGER.fine("Preferring CPU due to adaptive latency signal (queueDepth=" + queueDepth + ")");
            }

            return false;
         }
      } catch (Throwable var14) {
      }

      if (OpenCLManager.isInVramPressureCooldown()) {
         if (LOGGER.isLoggable(Level.FINE)) {
            LOGGER.fine("Skipping GPU execution due to recent VRAM saturation cooldown");
         }

         return false;
      } else {
         GPUMonitor.GPUStatus status = OpenCLManager.getGPUStatus();
         if (status != null && status.totalVramBytes() > 0L) {
            boolean accepted = OpenCLManager.canAcceptTask(gpuTask);
            if (!accepted && LOGGER.isLoggable(Level.FINE)) {
               long estimatedVram = Math.max(0L, gpuTask.estimatedVramBytes());
               int estimatedCompute = Math.max(0, gpuTask.estimatedComputeUnits());
               long totalVram = status.totalVramBytes();
               long usedVram = status.usedVramBytes();
               double memoryUtil = status.memoryUtilization() * 100.0;
               LOGGER.fine(
                  String.format(
                     "GPU capacity rejection (estimated VRAM=%d bytes, compute=%d units, dataSize=%d bytes, status=%d/%d bytes %.1f%%)",
                     estimatedVram,
                     estimatedCompute,
                     analysis != null ? analysis.dataSizeBytes() : -1L,
                     usedVram,
                     totalVram,
                     memoryUtil
                  )
               );
            }

            return accepted;
         } else {
            return true;
         }
      }
   }

   private static boolean canGpuAcceptTask(TaskScheduler.TaskAnalysis analysis, VulkanTask<?> gpuTask, boolean isolatedVulkanEligible, boolean required) {
      if (gpuTask == null) {
         return false;
      }

      if (!VulkanExecutionSupport.inProcessAvailable()) {
         return isolatedVulkanEligible;
      }

      try {
         PriorityScheduler.SchedulerSnapshot schedulerSnapshot = AsyncManager.schedulerSnapshot();
         int queueDepth = Math.max(0, schedulerSnapshot.foregroundQueue() + schedulerSnapshot.backgroundQueue());
         if (shouldAdaptivelyRerouteVulkanToCpu(required, queueDepth)) {
            return false;
         }
      } catch (Throwable var6) {
      }

      return VulkanManager.canAcceptTask(gpuTask);
   }

   static boolean shouldAdaptivelyRerouteVulkanToCpu(boolean required, int queueDepth) {
      return !required && queueDepth > 0 && shouldTemporarilyPreferCpu(queueDepth);
   }

   private static double calculateExpectedSpeedup(TaskScheduler.TaskComplexity complexity, TaskScheduler.TaskType type, long dataSizeBytes, int parallelUnits) {
      double baseSpeedup = 1.0;
      switch (complexity) {
         case SIMPLE:
            baseSpeedup = 0.8;
            break;
         case MODERATE:
            baseSpeedup = 2.0;
            break;
         case COMPLEX:
            baseSpeedup = 5.0;
            break;
         case MASSIVE:
            baseSpeedup = 10.0;
      }

      switch (type) {
         case VECTOR_MATH:
         case MATRIX_MATH:
            baseSpeedup *= 1.5;
            break;
         case STATISTICAL:
            baseSpeedup *= 1.1;
            break;
         case SIMULATION:
            baseSpeedup *= 1.3;
            break;
         case SIGNAL_PROCESSING:
         case SPATIAL_ANALYSIS:
            baseSpeedup *= 1.4;
         case GENERAL:
      }

      double sizeMultiplier = Math.min(2.0, dataSizeBytes / 1048576.0);
      baseSpeedup *= Math.max(0.5, sizeMultiplier);
      double parallelMultiplier = Math.min(2.0, parallelUnits / 1000.0);
      return baseSpeedup * Math.max(0.5, parallelMultiplier);
   }

   public static TaskScheduler.SchedulingStats getStats() {
      long total = totalTasksScheduled.get();
      long gpu = gpuTasksExecuted.get();
      long cpu = cpuTasksExecuted.get();
      double gpuRatio = total > 0L ? (double)gpu / total : 0.0;
      return new TaskScheduler.SchedulingStats(total, gpu, cpu, gpuRatio);
   }

   public static <R> CompletableFuture<List<R>> submitBatch(
      String modId, String batchName, List<TaskScheduler.TaskBatchItem<R>> tasks, Function<TaskScheduler.TaskBatchItem<R>, TaskScheduler.ResourceHint> groupBy
   ) {
      if (tasks != null && !tasks.isEmpty()) {
         Map<TaskScheduler.ResourceHint, List<TaskScheduler.IndexedTask<R>>> groupedTasks = new EnumMap<>(TaskScheduler.ResourceHint.class);

         for (int i = 0; i < tasks.size(); i++) {
            TaskScheduler.TaskBatchItem<R> task = tasks.get(i);
            TaskScheduler.ResourceHint hint = groupBy.apply(task);
            if (hint == null) {
               hint = TaskScheduler.ResourceHint.CPU;
            }

            groupedTasks.computeIfAbsent(hint, k -> new ArrayList<>()).add(new TaskScheduler.IndexedTask<>(i, task));
         }

         Object[] orderedResults = new Object[tasks.size()];
         List<CompletableFuture<Void>> groupFutures = new ArrayList<>(groupedTasks.size());

         for (Entry<TaskScheduler.ResourceHint, List<TaskScheduler.IndexedTask<R>>> entry : groupedTasks.entrySet()) {
            TaskScheduler.ResourceHint hint = entry.getKey();
            List<TaskScheduler.IndexedTask<R>> group = entry.getValue();
            List<TaskScheduler.TaskBatchItem<R>> groupTasks = new ArrayList<>(group.size());

            for (TaskScheduler.IndexedTask<R> indexed : group) {
               groupTasks.add(indexed.task);
            }

            CompletableFuture<List<R>> groupFuture = submitTaskGroup(modId, batchName, groupTasks, hint);
            CompletableFuture<Void> fillFuture = groupFuture.thenAccept(results -> {
               for (int i = 0; i < results.size(); i++) {
                  orderedResults[group.get(i).index] = results.get(i);
               }
            });
            groupFutures.add(fillFuture);
         }

         return CompletableFuture.allOf(groupFutures.toArray(new CompletableFuture[0])).thenApply(v -> {
            List<R> results = new ArrayList<>(tasks.size());

            for (Object value : orderedResults) {
               R cast = (R)value;
               results.add(cast);
            }

            return results;
         });
      } else {
         return CompletableFuture.completedFuture(List.of());
      }
   }

   private static <R> CompletableFuture<List<R>> submitTaskGroup(
      String modId, String batchName, List<TaskScheduler.TaskBatchItem<R>> tasks, TaskScheduler.ResourceHint hint
   ) {
      List<CompletableFuture<R>> futures = new ArrayList<>();

      for (TaskScheduler.TaskBatchItem<R> task : tasks) {
         long taskKey = modId.hashCode() * 31L + task.name().hashCode() & Long.MAX_VALUE;
         CompletableFuture<R> future;
         if (hint == TaskScheduler.ResourceHint.GPU && task.gpuTask() != null) {
            future = submitComputeTask(
               modId,
               task.name(),
               taskKey,
               task.cpuImplementation(),
               task.gpuTask(),
               task.dataSizeBytes(),
               task.parallelUnits(),
               TaskScheduler.TaskComplexity.COMPLEX,
               TaskScheduler.TaskType.GENERAL,
               null,
               true
            );
         } else {
            future = submitCpuTask(modId, task.name(), taskKey, task.cpuImplementation(), null);
         }

         futures.add(future);
      }

      return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).thenApply(v -> futures.stream().map(CompletableFuture::join).toList());
   }

   public static void resetStats() {
      totalTasksScheduled.set(0L);
      gpuTasksExecuted.set(0L);
      cpuTasksExecuted.set(0L);
   }

   public static void recordExternalCpuTask() {
      recordCpuTasksScheduled(1L);
   }

   public static void recordExternalGpuTask() {
      recordGpuTasksScheduled(1L);
   }

   public static void recordExternalCpuTasks(long count) {
      recordCpuTasksScheduled(count);
   }

   public static void recordExternalGpuTasks(long count) {
      recordGpuTasksScheduled(count);
   }

   public static void recordGpuKernelDuration(long durationNanos) {
      updateLatencyEma(emaGpuNanos, durationNanos, 0.15);
      TaskScheduler.AdaptiveGpuBatchSizer.record(durationNanos);
   }

   private static void recordCpuTaskScheduled() {
      recordCpuTasksScheduled(1L);
   }

   private static void recordGpuTaskScheduled() {
      recordGpuTasksScheduled(1L);
   }

   private static void recordCpuTasksScheduled(long count) {
      if (count > 0L) {
         totalTasksScheduled.addAndGet(count);
         cpuTasksExecuted.addAndGet(count);
      }
   }

   private static void recordGpuTasksScheduled(long count) {
      if (count > 0L) {
         totalTasksScheduled.addAndGet(count);
         gpuTasksExecuted.addAndGet(count);
      }
   }

   private static <T> CompletableFuture<T> resolveGpuOrCpu(long taskKey, Supplier<T> cpuImplementation) {
      CompletableFuture<Object> gpuFuture = GpuWorkloadRegistry.result(taskKey);
      if (gpuFuture == null) {
         try {
            return CompletableFuture.completedFuture(executeMeasuredCpu(cpuImplementation));
         } finally {
            GpuWorkloadRegistry.cancel(taskKey);
         }
      } else {
         CompletableFuture<T> resolved = new CompletableFuture<>();
         gpuFuture.whenComplete((value, error) -> {
            try {
               if (error != null) {
                  LOGGER.fine(() -> "GPU result unavailable for task " + taskKey + ": " + error.getMessage());
                  resolved.complete(executeMeasuredCpu(cpuImplementation));
                  return;
               }

               T cast = (T)value;
               resolved.complete(cast);
            } catch (Throwable fallbackError) {
               resolved.completeExceptionally(fallbackError);
               return;
            } finally {
               GpuWorkloadRegistry.cancel(taskKey);
            }
         });
         return resolved;
      }
   }

   private static <T> T executeMeasuredCpu(Supplier<T> supplier) {
      long start = System.nanoTime();

      try {
         return supplier.get();
      } finally {
         long duration = Math.max(0L, System.nanoTime() - start);
         updateLatencyEma(emaCpuNanos, duration, 0.15);
      }
   }

   private static <T> CompletableFuture<T> executeIsolatedOpenCl(QuantifiedOpenCL.ApiOpenClTask<T> apiTask, Supplier<T> cpuImplementation) {
      try {
         T result = OpenCLIsolatedExecutor.executeApiTask(apiTask);
         return CompletableFuture.completedFuture(result);
      } catch (Throwable ignored) {
         try {
            return CompletableFuture.completedFuture(executeMeasuredCpu(cpuImplementation));
         } catch (Throwable cpuThrowable) {
            CompletableFuture<T> failed = new CompletableFuture<>();
            failed.completeExceptionally(cpuThrowable);
            return failed;
         }
      }
   }

   private static <T> CompletableFuture<T> executeIsolatedVulkan(QuantifiedVulkan.ApiVulkanTask<T> apiTask, Supplier<T> cpuImplementation) {
      try {
         T result = VulkanIsolatedExecutor.executeApiTask(apiTask);
         return CompletableFuture.completedFuture(result);
      } catch (Throwable ignored) {
         try {
            return CompletableFuture.completedFuture(executeMeasuredCpu(cpuImplementation));
         } catch (Throwable cpuThrowable) {
            CompletableFuture<T> failed = new CompletableFuture<>();
            failed.completeExceptionally(cpuThrowable);
            return failed;
         }
      }
   }

   private static void updateLatencyEma(AtomicLong target, long sampleNanos, double alpha) {
      if (sampleNanos > 0L) {
         target.updateAndGet(current -> current == 0L ? sampleNanos : (long)(current * (1.0 - alpha) + sampleNanos * alpha));
      }
   }

   private static boolean shouldTemporarilyPreferCpu(int queueDepth) {
      long cpuAvg = emaCpuNanos.get();
      long gpuAvg = emaGpuNanos.get();
      if (cpuAvg <= 0L || gpuAvg <= 0L) {
         return false;
      } else {
         return queueDepth < 32 ? false : gpuAvg > (long)(cpuAvg * 1.1);
      }
   }

   private static double resolveAdaptiveGpuUtilLimit() {
      long cpuAvg = emaCpuNanos.get();
      long gpuAvg = emaGpuNanos.get();
      double baseline = runtimeGpuAggressiveUtilLimit;
      if (cpuAvg <= 0L || gpuAvg <= 0L) {
         return baseline;
      } else {
         return gpuAvg <= cpuAvg ? Math.min(0.85, baseline + 0.1) : Math.max(0.55, baseline - 0.08);
      }
   }

   static void setGpuWorkloadForTesting(TaskMetadata.GpuBatchWorkload workload) {
      gpuBatchWorkload = workload == null ? OpenClBatchWorkload.INSTANCE : workload;
   }

   private static int adjustGpuPreferredBatch(int base) {
      return TaskScheduler.AdaptiveGpuBatchSizer.adjust(base);
   }

   public static void applyRuntimeTuning(double gpuAggressiveUtilLimit, long gpuBatchTargetNanos) {
      double clampedUtilLimit = Math.max(0.5, Math.min(0.9, gpuAggressiveUtilLimit));
      long clampedBatchTarget = Math.max(1000000L, Math.min(5000000L, gpuBatchTargetNanos));
      runtimeGpuAggressiveUtilLimit = clampedUtilLimit;
      runtimeGpuBatchTargetNanos = clampedBatchTarget;
   }

   private static final class AdaptiveGpuBatchSizer {
      private static final AtomicLong emaNanos = new AtomicLong(0L);

      private static void record(long durationNanos) {
         if (durationNanos > 0L) {
            long current = emaNanos.get();
            long next = current == 0L ? durationNanos : (long)(current * 0.8 + durationNanos * 0.2);
            emaNanos.set(next);
         }
      }

      private static int adjust(int base) {
         long avg = emaNanos.get();
         if (avg <= 0L) {
            return base;
         }

         double ratio = TaskScheduler.runtimeGpuBatchTargetNanos / Math.max(1.0, avg);
         double scaled = base * Math.max(0.5, Math.min(4.0, ratio));
         int rounded = (int)Math.round(scaled);
         return Math.max(2, Math.min(256, rounded));
      }
   }

   private enum ExecutionPlatform {
      CPU,
      GPU;
   }

   private static final class IndexedTask<R> {
      private final int index;
      private final TaskScheduler.TaskBatchItem<R> task;

      private IndexedTask(int index, TaskScheduler.TaskBatchItem<R> task) {
         this.index = index;
         this.task = task;
      }
   }

   public enum ResourceHint {
      CPU,
      GPU;
   }

   public record SchedulingStats(long totalTasks, long gpuTasks, long cpuTasks, double gpuUtilizationRatio) {
   }

   private record TaskAnalysis(
      long dataSizeBytes,
      int parallelUnits,
      TaskScheduler.TaskComplexity complexity,
      TaskScheduler.TaskType type,
      double parallelismRatio,
      double transferCostMs,
      double expectedSpeedup,
      boolean dataSizeEfficient,
      boolean dataSizeOptimal
   ) {
   }

   public record TaskBatchItem<R>(String name, Supplier<R> cpuImplementation, Object gpuTask, long dataSizeBytes, int parallelUnits) {
      public static <R> TaskScheduler.TaskBatchItem<R> of(String name, Supplier<R> cpuImplementation, Object gpuTask, long dataSizeBytes, int parallelUnits) {
         return new TaskScheduler.TaskBatchItem<>(name, cpuImplementation, gpuTask, dataSizeBytes, parallelUnits);
      }
   }

   public enum TaskComplexity {
      SIMPLE,
      MODERATE,
      COMPLEX,
      MASSIVE;
   }

   public enum TaskType {
      VECTOR_MATH,
      MATRIX_MATH,
      STATISTICAL,
      SIMULATION,
      SIGNAL_PROCESSING,
      SPATIAL_ANALYSIS,
      GENERAL;
   }
}
