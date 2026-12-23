package org.admany.quantified.core.common.vulkan.core;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.admany.quantified.core.common.gpu.backend.VulkanExecutionSupport;
import org.admany.quantified.core.common.gpu.backend.VulkanRuntime;

public final class VulkanManager {
   private VulkanManager() {
   }

   public static boolean isAvailable() {
      return VulkanExecutionSupport.hasExecutableRuntime();
   }

   public static boolean hasExecutableRuntime() {
      return VulkanExecutionSupport.hasExecutableRuntime();
   }

   public static VulkanManager.RuntimeStatus runtimeStatus() {
      return isAvailable() ? VulkanManager.RuntimeStatus.available() : VulkanManager.RuntimeStatus.failed(VulkanExecutionSupport.failureReason());
   }

   public static void notePending(String reason) {
      if (VulkanExecutionSupport.canUseInProcessManager()) {
         VulkanInProcessManager.notePending(reason);
      }
   }

   public static boolean isProbeRunning() {
      return VulkanExecutionSupport.isProbeRunning();
   }

   public static boolean isRuntimeWarmupRunning() {
      return VulkanExecutionSupport.isRuntimeWarmupRunning();
   }

   public static CompletableFuture<Boolean> forceProbe() {
      return VulkanExecutionSupport.canUseInProcessManager()
         ? VulkanInProcessManager.forceProbe()
         : CompletableFuture.completedFuture(VulkanExecutionSupport.hasExecutableRuntime());
   }

   public static boolean forceProbeSynchronous() {
      return VulkanExecutionSupport.canUseInProcessManager() ? VulkanInProcessManager.forceProbeSynchronous() : VulkanExecutionSupport.hasExecutableRuntime();
   }

   public static CompletableFuture<Boolean> warmupAsync() {
      return warmupAsync("legacy-api");
   }

   public static CompletableFuture<Boolean> warmupAsync(String reason) {
      return VulkanExecutionSupport.canUseInProcessManager()
         ? VulkanInProcessManager.warmupAsync(reason)
         : CompletableFuture.completedFuture(VulkanExecutionSupport.hasExecutableRuntime());
   }

   public static boolean ensureInitialised() {
      return VulkanExecutionSupport.canUseInProcessManager() ? VulkanInProcessManager.ensureInitialised() : VulkanExecutionSupport.hasExecutableRuntime();
   }

   public static void setPreferredDevice(String preferredDevice) {
      if (VulkanExecutionSupport.canUseInProcessManager()) {
         VulkanInProcessManager.setPreferredDevice(preferredDevice);
      }
   }

   public static void clearPreferredDevice() {
      if (VulkanExecutionSupport.canUseInProcessManager()) {
         VulkanInProcessManager.clearPreferredDevice();
      }
   }

   public static List<VulkanManager.VulkanDeviceInfo> listDevices() {
      return VulkanExecutionSupport.canUseInProcessManager()
         ? VulkanInProcessManager.listDevices()
            .stream()
            .map(
               device -> new VulkanManager.VulkanDeviceInfo(
                  device.id(), device.name(), device.vendor(), device.localMemoryBytes(), device.deviceType(), device.softwareAdapter()
               )
            )
            .toList()
         : VulkanRuntime.snapshot()
            .devices()
            .stream()
            .map(
               device -> new VulkanManager.VulkanDeviceInfo(
                  device.id(), device.name(), device.vendor(), device.localMemoryBytes(), device.deviceType(), device.softwareAdapter()
               )
            )
            .toList();
   }

   public static <T> CompletableFuture<T> executeOnGpu(VulkanTask<T> task) {
      return VulkanExecutionSupport.canUseInProcessManager()
         ? VulkanInProcessManager.executeOnGpu(task)
         : CompletableFuture.failedFuture(
            new IllegalStateException(
               "Legacy VulkanTask execution requires the in-process Vulkan runtime; use QuantifiedVulkan.Builder for isolated Vulkan execution"
            )
         );
   }

   public static boolean canAcceptTask(VulkanTask<?> task) {
      return VulkanExecutionSupport.canUseInProcessManager() && VulkanInProcessManager.canAcceptTask(task);
   }

   public static String deviceName() {
      return VulkanExecutionSupport.deviceName();
   }

   public static void shutdown() {
      if (VulkanExecutionSupport.canUseInProcessManager()) {
         VulkanInProcessManager.shutdown();
      }
   }

   static VulkanContext sharedContext() {
      if (!VulkanExecutionSupport.canUseInProcessManager()) {
         throw new IllegalStateException("VulkanContext requires the in-process Vulkan runtime");
      } else {
         return VulkanInProcessManager.sharedContext();
      }
   }

   public static final class RuntimeStatus {
      private final boolean available;
      private final String failureReason;

      private RuntimeStatus(boolean available, String failureReason) {
         this.available = available;
         this.failureReason = failureReason;
      }

      public boolean isAvailable() {
         return this.available;
      }

      public String failureReason() {
         return this.failureReason;
      }

      public static VulkanManager.RuntimeStatus available() {
         return new VulkanManager.RuntimeStatus(true, null);
      }

      public static VulkanManager.RuntimeStatus failed(String reason) {
         return new VulkanManager.RuntimeStatus(false, reason);
      }
   }

   public record VulkanDeviceInfo(String id, String name, String vendor, long localMemoryBytes, int deviceType, boolean softwareAdapter) {
   }
}
