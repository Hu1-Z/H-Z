package org.admany.quantified.core.common.gpu.backend;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import org.admany.quantified.core.common.vulkan.core.VulkanIsolatedExecutor;
import org.admany.quantified.core.common.vulkan.core.VulkanRuntimeActivityTracker;

public final class VulkanExecutionSupport {
   private static final String VULKAN_MANAGER = "org.admany.quantified.core.common.vulkan.core.VulkanInProcessManager";

   private VulkanExecutionSupport() {
   }

   public static boolean inProcessAvailable() {
      return !canUseInProcessManager() ? false : invokeBoolean("isAvailable", false);
   }

   public static boolean hasExecutableRuntime() {
      return inProcessAvailable() || VulkanIsolatedExecutor.canExecute();
   }

   public static boolean isRuntimeReady() {
      return inProcessAvailable() || VulkanIsolatedExecutor.isRuntimeReady();
   }

   public static String deviceName() {
      if (inProcessAvailable()) {
         String device = invokeString("deviceName", "");
         if (device != null && !device.isBlank()) {
            return device;
         }
      }

      VulkanRuntime.AvailabilitySnapshot snapshot = VulkanRuntime.snapshot();
      if (!snapshot.devices().isEmpty()) {
         return snapshot.devices().get(0).name();
      } else {
         return VulkanIsolatedExecutor.canExecute() ? "Isolated bundled Vulkan runtime" : "";
      }
   }

   public static String failureReason() {
      if (canUseInProcessManager()) {
         Object status = invoke("runtimeStatus");
         if (status != null) {
            try {
               Method method = status.getClass().getMethod("failureReason");
               if (method.invoke(status) instanceof String reason && !reason.isBlank()) {
                  return reason;
               }
            } catch (ReflectiveOperationException var4) {
            }
         }
      }

      String isolatedFailure = VulkanIsolatedExecutor.failureReason();
      if (isolatedFailure != null && !isolatedFailure.isBlank()) {
         return isolatedFailure;
      } else {
         VulkanRuntime.AvailabilitySnapshot snapshot = VulkanRuntime.snapshot();
         if (snapshot.failureReason() != null && !snapshot.failureReason().isBlank()) {
            return snapshot.failureReason();
         } else {
            return VulkanIsolatedExecutor.canExecute()
               ? "Native in-process LWJGL Vulkan classes are absent; using isolated bundled Vulkan runtime"
               : "Vulkan runtime unavailable";
         }
      }
   }

   public static boolean isProbeRunning() {
      return canUseInProcessManager() && invokeBoolean("isProbeRunning", false);
   }

   public static boolean isRuntimeWarmupRunning() {
      return canUseInProcessManager() ? invokeBoolean("isRuntimeWarmupRunning", false) : VulkanIsolatedExecutor.isWarmupRunning();
   }

   public static List<?> listInProcessDevices() {
      if (!canUseInProcessManager()) {
         return List.of();
      } else {
         return invoke("listDevices") instanceof List<?> list ? list : List.of();
      }
   }

   public static void shutdownInProcess() {
      if (canUseInProcessManager()) {
         invoke("shutdown");
      }
   }

   public static void setPreferredInProcessDevice(String deviceId) {
      if (canUseInProcessManager()) {
         try {
            Class<?> manager = Class.forName(
               "org.admany.quantified.core.common.vulkan.core.VulkanInProcessManager", false, VulkanExecutionSupport.class.getClassLoader()
            );
            manager.getMethod("setPreferredDevice", String.class).invoke(null, deviceId);
         } catch (ReflectiveOperationException | LinkageError var2) {
         }
      }
   }

   public static void warmupInProcessAsync(String reason) {
      if (canUseInProcessManager()) {
         try {
            Class<?> manager = Class.forName(
               "org.admany.quantified.core.common.vulkan.core.VulkanInProcessManager", false, VulkanExecutionSupport.class.getClassLoader()
            );
            manager.getMethod("warmupAsync", String.class).invoke(null, reason);
         } catch (ReflectiveOperationException | LinkageError var2) {
         }
      }
   }

   public static void trimInProcessResources(String reason, boolean aggressive) {
      if (canUseInProcessManager()) {
         try {
            Class<?> manager = Class.forName(
               "org.admany.quantified.core.common.vulkan.core.VulkanInProcessManager", false, VulkanExecutionSupport.class.getClassLoader()
            );
            manager.getMethod("trimIdleResources", String.class, boolean.class).invoke(null, reason, aggressive);
         } catch (ReflectiveOperationException | LinkageError var3) {
         }
      }
   }

   public static Map<?, ?> residencySnapshot() {
      if (canUseInProcessManager()) {
         return invoke("residencySnapshot") instanceof Map<?, ?> map ? map : Map.of();
      } else {
         return VulkanIsolatedExecutor.residencySnapshot();
      }
   }

   public static long activeTaskVramBytes() {
      return !hasExecutableRuntime() ? 0L : VulkanRuntimeActivityTracker.activeVramBytes();
   }

   public static int activeTaskComputeUnits() {
      return !hasExecutableRuntime() ? 0 : VulkanRuntimeActivityTracker.activeComputeUnits();
   }

   public static long lastTaskActivityMs() {
      return !hasExecutableRuntime() ? 0L : VulkanRuntimeActivityTracker.lastTaskActivityMs();
   }

   public static boolean canUseInProcessManager() {
      try {
         return VulkanRuntime.runtimeMode() == VulkanRuntime.RuntimeMode.IN_PROCESS;
      } catch (Throwable ignored) {
         return false;
      }
   }

   private static boolean invokeBoolean(String method, boolean fallback) {
      return invoke(method) instanceof Boolean bool ? bool : fallback;
   }

   private static String invokeString(String method, String fallback) {
      return invoke(method) instanceof String string ? string : fallback;
   }

   private static long invokeLong(String method, long fallback) {
      return invoke(method) instanceof Number number ? number.longValue() : fallback;
   }

   private static Object invoke(String method) {
      try {
         Class<?> manager = Class.forName(
            "org.admany.quantified.core.common.vulkan.core.VulkanInProcessManager", false, VulkanExecutionSupport.class.getClassLoader()
         );
         return manager.getMethod(method).invoke(null);
      } catch (ReflectiveOperationException | LinkageError ignored) {
         return null;
      }
   }
}
