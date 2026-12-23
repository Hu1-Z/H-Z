package org.admany.quantified.core.common.gpu.backend;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.admany.quantified.api.compute.GpuBackendPreference;
import org.admany.quantified.api.compute.GpuBackendType;
import org.admany.quantified.core.common.config.MultithreadingConfig;
import org.admany.quantified.core.common.opencl.core.OpenCLManager;

public final class GpuBackendRouter {
   private static final ConcurrentMap<String, GpuBackendPreference> MOD_PREFERENCES = new ConcurrentHashMap<>();

   private GpuBackendRouter() {
   }

   public static GpuBackendPreference getDefaultPreference() {
      String configured = MultithreadingConfig.CONFIG != null ? MultithreadingConfig.CONFIG.preferredGpuBackend : null;
      return parsePreference(configured);
   }

   public static void setModPreference(String modId, GpuBackendPreference preference) {
      if (modId != null && !modId.isBlank()) {
         GpuBackendPreference safePreference = Objects.requireNonNullElse(preference, getDefaultPreference());
         if (safePreference == GpuBackendPreference.AUTO) {
            MOD_PREFERENCES.remove(modId);
         } else {
            MOD_PREFERENCES.put(modId, safePreference);
         }
      }
   }

   public static GpuBackendPreference getModPreference(String modId) {
      return modId != null && !modId.isBlank() ? MOD_PREFERENCES.getOrDefault(modId, getDefaultPreference()) : getDefaultPreference();
   }

   public static GpuBackendPreference resolvePreference(String modId, GpuBackendPreference taskPreference) {
      return taskPreference != null && taskPreference != GpuBackendPreference.AUTO ? taskPreference : getModPreference(modId);
   }

   public static GpuBackendRouter.Selection selectBackend(String modId, GpuBackendPreference taskPreference, boolean openclSupported, boolean vulkanSupported) {
      return selectBackend(modId, taskPreference, openclSupported, OpenCLManager.isAvailable(), vulkanSupported, VulkanRuntime.isAvailable());
   }

   public static GpuBackendRouter.Selection selectBackend(
      String modId, GpuBackendPreference taskPreference, boolean openclSupported, boolean openclAvailable, boolean vulkanSupported, boolean vulkanAvailable
   ) {
      GpuBackendPreference effective = resolvePreference(modId, taskPreference);
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         return new GpuBackendRouter.Selection(effective, GpuBackendType.CPU);
      }

      if (effective.isCpuOnly()) {
         return new GpuBackendRouter.Selection(effective, GpuBackendType.CPU);
      }

      if (effective.requiresOpenCL()) {
         return new GpuBackendRouter.Selection(effective, openclSupported && openclAvailable ? GpuBackendType.OPENCL : GpuBackendType.CPU);
      }

      if (!effective.requiresVulkan()) {
         if (effective.prefersOpenCL()) {
            if (openclSupported && openclAvailable) {
               return new GpuBackendRouter.Selection(effective, GpuBackendType.OPENCL);
            } else {
               return vulkanSupported && vulkanAvailable
                  ? new GpuBackendRouter.Selection(effective, GpuBackendType.VULKAN)
                  : new GpuBackendRouter.Selection(effective, GpuBackendType.CPU);
            }
         } else if (effective.prefersVulkan()) {
            if (vulkanSupported && vulkanAvailable) {
               return new GpuBackendRouter.Selection(effective, GpuBackendType.VULKAN);
            } else {
               return openclSupported && openclAvailable
                  ? new GpuBackendRouter.Selection(effective, GpuBackendType.OPENCL)
                  : new GpuBackendRouter.Selection(effective, GpuBackendType.CPU);
            }
         } else if (vulkanSupported && vulkanAvailable) {
            return new GpuBackendRouter.Selection(effective, GpuBackendType.VULKAN);
         } else {
            return openclSupported && openclAvailable
               ? new GpuBackendRouter.Selection(effective, GpuBackendType.OPENCL)
               : new GpuBackendRouter.Selection(effective, GpuBackendType.CPU);
         }
      } else {
         return new GpuBackendRouter.Selection(effective, vulkanSupported && vulkanAvailable ? GpuBackendType.VULKAN : GpuBackendType.CPU);
      }
   }

   public static void resetForTesting() {
      MOD_PREFERENCES.clear();
   }

   private static GpuBackendPreference parsePreference(String configured) {
      if (configured != null && !configured.isBlank()) {
         String normalized = configured.trim().toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');

         return switch (normalized) {
            case "AUTO", "VULKAN", "VULKAN_PREFERRED" -> {
               GpuBackendPreference var12 = GpuBackendPreference.VULKAN_PREFERRED;
               yield var12;
            }
            case "OPENCL", "OPENCL_PREFERRED" -> {
               GpuBackendPreference var11 = GpuBackendPreference.OPENCL_PREFERRED;
               yield var11;
            }
            case "VULKAN_ONLY", "VULKAN_REQUIRED" -> {
               GpuBackendPreference var10 = GpuBackendPreference.VULKAN_REQUIRED;
               yield var10;
            }
            case "OPENCL_ONLY", "OPENCL_REQUIRED" -> {
               GpuBackendPreference var9 = GpuBackendPreference.OPENCL_REQUIRED;
               yield var9;
            }
            case "CPU", "CPU_ONLY" -> {
               GpuBackendPreference var8 = GpuBackendPreference.CPU_ONLY;
               yield var8;
            }
            default -> {
               label57: {
                  GpuBackendPreference var7;
                  try {
                     var7 = GpuBackendPreference.valueOf(normalized);
                  } catch (IllegalArgumentException ignored) {
                     var7 = GpuBackendPreference.VULKAN_PREFERRED;
                     yield var7;
                     break label57;
                  }

                  yield var7;
               }
            }
         };
      } else {
         return GpuBackendPreference.VULKAN_PREFERRED;
      }
   }

   public record Selection(GpuBackendPreference effectivePreference, GpuBackendType backendType) {
   }
}
