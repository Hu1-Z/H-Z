package org.admany.quantified.core.common.async.gpu;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Logger;
import org.admany.quantified.core.common.async.task.PriorityTask;
import org.admany.quantified.core.common.async.task.TaskMetadata;
import org.admany.quantified.core.common.gpu.backend.VulkanExecutionSupport;
import org.admany.quantified.core.common.vulkan.core.VulkanContext;
import org.admany.quantified.core.common.vulkan.core.VulkanManager;
import org.admany.quantified.core.common.vulkan.core.VulkanTask;

public final class VulkanBatchWorkload implements TaskMetadata.GpuBatchWorkload {
   private static final Logger LOGGER = Logger.getLogger(VulkanBatchWorkload.class.getName());
   private static final AtomicLong BATCH_KEY_SEQUENCE = new AtomicLong();
   public static final VulkanBatchWorkload INSTANCE = new VulkanBatchWorkload();

   private VulkanBatchWorkload() {
   }

   @Override
   public CompletableFuture<Void> submit(String modId, List<PriorityTask> tasks, TaskMetadata metadata) {
      Objects.requireNonNull(tasks, "tasks");
      if (!VulkanExecutionSupport.inProcessAvailable()) {
         return null;
      }

      List<VulkanTask<?>> gpuTasks = GpuWorkloadRegistry.peekVulkan(tasks);
      if (gpuTasks.isEmpty()) {
         return null;
      }

      VulkanTask<Void> batchTask = VulkanBatchWorkload.CompositeVulkanBatchTask.create(modId, gpuTasks, BATCH_KEY_SEQUENCE.incrementAndGet());
      if (batchTask != null && VulkanManager.canAcceptTask(batchTask)) {
         gpuTasks = GpuWorkloadRegistry.claimVulkan(tasks);
         if (gpuTasks.isEmpty()) {
            return null;
         }

         batchTask = VulkanBatchWorkload.CompositeVulkanBatchTask.create(modId, gpuTasks, BATCH_KEY_SEQUENCE.incrementAndGet());
         return batchTask == null ? null : VulkanManager.executeOnGpu(batchTask).exceptionally(throwable -> {
            LOGGER.warning("Composite Vulkan batch failed for mod " + modId + ": " + throwable.getMessage());
            return null;
         });
      } else {
         return null;
      }
   }

   private static final class CompositeVulkanBatchTask extends VulkanTask<Void> {
      private final List<VulkanTask<?>> tasks;
      private final long estimatedVram;
      private final int estimatedUnits;

      private CompositeVulkanBatchTask(VulkanBatchWorkload.CompositeVulkanBatchTask.Builder builder, List<VulkanTask<?>> tasks) {
         super(builder);
         this.tasks = tasks;
         this.estimatedVram = tasks.stream().mapToLong(VulkanTask::estimatedVramBytes).sum();
         this.estimatedUnits = tasks.stream().mapToInt(VulkanTask::estimatedComputeUnits).sum();
      }

      static VulkanTask<Void> create(String modId, List<VulkanTask<?>> tasks, long sequence) {
         if (tasks.isEmpty()) {
            return null;
         }

         String name = "Vulkan-Batch-" + sequence;
         long key = modId.hashCode() * 31L + sequence & Long.MAX_VALUE;
         return new VulkanBatchWorkload.CompositeVulkanBatchTask.Builder(modId, name, key, tasks).build();
      }

      @Override
      public long estimatedVramBytes() {
         return this.estimatedVram;
      }

      @Override
      public int estimatedComputeUnits() {
         return this.estimatedUnits;
      }

      public Void executeOnGPU(VulkanContext context) {
         RuntimeException firstFailure = null;

         for (VulkanTask<?> task : this.tasks) {
            try {
               Object result = task.executeOnGPU(context);
               GpuWorkloadRegistry.complete(task.taskKey(), result);
            } catch (Throwable throwable) {
               GpuWorkloadRegistry.completeExceptionally(task.taskKey(), throwable);
               if (firstFailure == null) {
                  firstFailure = new RuntimeException("Vulkan subtask failed: " + task.name(), throwable);
               }
            }
         }

         if (firstFailure != null) {
            throw firstFailure;
         } else {
            return null;
         }
      }

      private static final class Builder extends VulkanTask.Builder<Void> {
         private final List<VulkanTask<?>> tasks;

         private Builder(String modId, String name, long taskKey, List<VulkanTask<?>> tasks) {
            super(modId, name, taskKey, () -> {
               throw new IllegalStateException("Composite Vulkan batch routed to CPU unexpectedly");
            });
            this.tasks = tasks;
         }

         @Override
         public VulkanTask<Void> build() {
            return new VulkanBatchWorkload.CompositeVulkanBatchTask(this, this.tasks);
         }
      }
   }
}
