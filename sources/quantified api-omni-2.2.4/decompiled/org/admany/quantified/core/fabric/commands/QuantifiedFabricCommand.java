package org.admany.quantified.core.fabric.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.lang.reflect.Method;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_2168;
import net.minecraft.class_2558;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_3222;
import net.minecraft.class_5250;
import net.minecraft.class_2558.class_2559;
import org.admany.quantified.api.compute.GpuBackendPreference;
import org.admany.quantified.api.compute.GpuBackendType;
import org.admany.quantified.core.common.commands.QuantifiedCommandService;
import org.admany.quantified.core.common.gpu.backend.GpuBackendRouter;
import org.admany.quantified.core.common.gpu.backend.VulkanExecutionSupport;
import org.admany.quantified.core.common.gpu.backend.VulkanRuntime;
import org.admany.quantified.core.common.opencl.core.OpenCLManager;
import org.admany.quantified.core.common.opencl.core.OpenCLRuntime;
import org.admany.quantified.core.common.opencl.gpu.HardwareDetector;
import org.admany.quantified.core.common.platform.QuantifiedCoreRuntime;
import org.admany.quantified.core.common.telemetry.TelemetryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class QuantifiedFabricCommand {
   private static final Logger LOGGER = LoggerFactory.getLogger(QuantifiedFabricCommand.class);
   private static final int COLOR_PREFIX = 11141290;
   private static final int COLOR_PRIMARY = 14315734;
   private static final int COLOR_SUCCESS = 6942894;
   private static final int COLOR_WARN = 16762967;
   private static final int COLOR_ERROR = 16740193;

   private QuantifiedFabricCommand() {
   }

   public static void register(CommandDispatcher dispatcher) {
      try {
         LiteralArgumentBuilder<class_2168> root = (LiteralArgumentBuilder<class_2168>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)literal(
                           "quantified"
                        )
                        .requires(QuantifiedFabricCommand::canUse))
                     .then(
                        ((LiteralArgumentBuilder)literal("webpanel").executes(ctx -> webPanel((class_2168)ctx.getSource(), "on")))
                           .then(argument("state").executes(ctx -> webPanel((class_2168)ctx.getSource(), StringArgumentType.getString(ctx, "state"))))
                     ))
                  .then(literal("stats").executes(ctx -> stats((class_2168)ctx.getSource()))))
               .then(literal("mods").executes(ctx -> mods((class_2168)ctx.getSource()))))
            .then(literal("gpu").executes(ctx -> gpuStatus((class_2168)ctx.getSource())));
         dispatcher.register(root);
      } catch (Throwable t) {
         LOGGER.error("Failed to register Quantified Fabric commands - skipping registration to avoid game crash", t);
      }
   }

   private static LiteralArgumentBuilder<class_2168> literal(String name) {
      return LiteralArgumentBuilder.literal(name);
   }

   private static RequiredArgumentBuilder<class_2168, String> argument(String name) {
      return RequiredArgumentBuilder.argument(name, StringArgumentType.word());
   }

   private static class_5250 prefixed(class_5250 content) {
      return class_2561.method_43470("[Quantified] ").method_27694(style -> style.method_36139(11141290).method_10982(true)).method_10852(content);
   }

   private static class_5250 colored(String text, int color) {
      return class_2561.method_43470(text).method_27696(class_2583.field_24360.method_36139(color));
   }

   private static void sendInfo(class_2168 source, String message) {
      deliver(source, prefixed(colored(message, 14315734)), false);
   }

   private static void sendSuccess(class_2168 source, String message) {
      deliver(source, prefixed(colored(message, 6942894)), false);
   }

   private static void sendWarn(class_2168 source, String message) {
      deliver(source, prefixed(colored(message, 16762967)), false);
   }

   private static void sendError(class_2168 source, String message) {
      deliver(source, prefixed(colored(message, 16740193)), true);
   }

   private static class_5250 link(String url) {
      class_2583 style = class_2583.field_24360.method_36139(14315734).method_30938(true).method_10958(new class_2558(class_2559.field_11749, url));
      return class_2561.method_43470(url).method_10862(style);
   }

   private static int webPanel(class_2168 source, String rawState) {
      LOGGER.info("Executing /quantified webpanel with state={}", rawState);
      if (!requireAdmin(source)) {
         return 0;
      }

      boolean enable;
      try {
         enable = parseToggle(rawState);
      } catch (IllegalArgumentException ex) {
         sendError(source, ex.getMessage());
         return 0;
      }

      if (enable) {
         QuantifiedCommandService.DashboardResult result = QuantifiedCommandService.enableDashboardForCommand();
         if (!result.success()) {
            sendError(source, result.message());
            return 0;
         }

         class_5250 message = colored(result.message(), 6942894);
         message.method_10852(class_2561.method_43470(" | "));
         message.method_10852(colored("Open UI: ", 14315734));
         message.method_10852(link(result.url()));
         deliver(source, prefixed(message), false);
      } else {
         QuantifiedCommandService.DashboardResult result = QuantifiedCommandService.disableDashboard();
         sendInfo(source, result.message());
      }

      return 1;
   }

   private static void deliver(class_2168 source, class_5250 message, boolean failure) {
      try {
         class_3222 player = source.method_44023();
         if (player != null) {
            player.method_43496(message);
            return;
         }
      } catch (Throwable var5) {
      }

      try {
         if (failure) {
            source.method_9213(message);
         } else {
            source.method_9226(() -> message, false);
         }
      } catch (Throwable primaryFailure) {
         source.method_45068(message);
      }
   }

   private static int stats(class_2168 source) {
      sendInfo(source, "Performance Statistics");
      TelemetryService.SchedulerSnapshot snap = TelemetryService.getLatest();
      if (snap != null) {
         sendInfo(source, String.format("Tasks: %d submitted, %d executed (%.1f/s)", snap.submitted, snap.executed, snap.execRate));
         sendInfo(source, String.format("Queue: %d | Workers: %d foreground, %d background", snap.queueSize, snap.foregroundWorkers, snap.backgroundWorkers));
      } else {
         sendWarn(source, "No telemetry data available");
      }

      sendInfo(source, "Registered Mods: " + QuantifiedCoreRuntime.getRegisteredMods().size());
      return 1;
   }

   private static int mods(class_2168 source) {
      ConcurrentHashMap<String, QuantifiedCoreRuntime.ModInfo> registeredMods = QuantifiedCoreRuntime.getRegisteredMods();
      sendInfo(source, "Registered Mods");
      if (registeredMods.isEmpty()) {
         sendWarn(source, "No mods registered with Quantified API");
         return 1;
      }

      sendInfo(source, String.format("Total: %d mods", registeredMods.size()));

      for (Entry<String, QuantifiedCoreRuntime.ModInfo> entry : registeredMods.entrySet()) {
         QuantifiedCoreRuntime.ModInfo info = entry.getValue();
         String status = info.active ? "active" : "inactive";
         long age = System.currentTimeMillis() - info.lastActivity;
         String ageStr = age < 60000L ? age / 1000L + "s ago" : age / 60000L + "m ago";
         sendInfo(source, info.modId + " v" + info.version + " | " + status + " | Last: " + ageStr);
      }

      return 1;
   }

   private static int gpuStatus(class_2168 source) {
      OpenCLManager.RuntimeStatus openclStatus = OpenCLManager.runtimeStatus();
      OpenCLRuntime.ProbeSnapshot openclProbeSnapshot = OpenCLRuntime.probeSnapshot();
      boolean vulkanBindingsPresent = VulkanRuntime.hasBindings();
      boolean vulkanRuntimeInitialized = VulkanExecutionSupport.hasExecutableRuntime();
      boolean vulkanProbeRuntimePresent = VulkanRuntime.hasProbeRuntime();
      VulkanRuntime.AvailabilitySnapshot vulkanSnapshot = VulkanRuntime.snapshot();
      boolean vulkanHardwareDetected = !vulkanSnapshot.devices().isEmpty();
      boolean vulkanProbeAvailable = VulkanRuntime.isAvailable() || VulkanRuntime.runtimeMode() == VulkanRuntime.RuntimeMode.ISOLATED;
      GpuBackendType activeBackend = GpuBackendRouter.selectBackend(
            "dashboard", null, true, OpenCLManager.hasExecutableRuntime(), true, VulkanExecutionSupport.hasExecutableRuntime()
         )
         .backendType();
      GpuBackendPreference preferredBackend = GpuBackendRouter.getDefaultPreference();
      sendInfo(source, "GPU Acceleration Status");
      sendInfo(source, "Preferred: " + preferredBackend.displayLabel() + " | Active: " + backendLabel(activeBackend));
      if (vulkanProbeAvailable) {
         sendSuccess(source, "Vulkan: Available");
         sendInfo(source, "Vulkan device: " + VulkanExecutionSupport.deviceName());
         sendInfo(source, "Vulkan runtime: " + (vulkanRuntimeInitialized ? "Initialized" : "Deferred until first use"));
      } else if (vulkanHardwareDetected) {
         VulkanRuntime.ProbeDeviceInfo device = vulkanSnapshot.devices().get(0);
         sendWarn(source, "Vulkan: Hardware detected, runtime execution unavailable");
         sendInfo(source, "Vulkan device: " + device.name());
      } else if (vulkanProbeRuntimePresent) {
         sendWarn(source, "Vulkan: Probe runtime bundled, no compatible device detected");
      } else {
         sendWarn(source, "Vulkan: Not Available");
      }

      if (OpenCLManager.isAvailable()) {
         sendSuccess(source, "OpenCL: Available");
      } else if (!openclProbeSnapshot.devices().isEmpty()) {
         OpenCLRuntime.ProbeDeviceInfo device = openclProbeSnapshot.devices().get(0);
         sendWarn(source, "OpenCL: Hardware detected, runtime execution unavailable");
         sendInfo(source, "OpenCL device: " + device.name() + " | Vendor: " + device.vendor() + " | Type: " + device.type());
         sendWarn(source, "OpenCL reason: " + fallbackReason(openclStatus.failureReason()));
      } else {
         sendWarn(source, "OpenCL: Not Available");
         sendWarn(source, "OpenCL reason: " + fallbackReason(openclStatus.failureReason()));
         HardwareDetector.HardwareStatus hwStatus = HardwareDetector.detailedDetect();
         sendInfo(
            source,
            String.format("OpenCL confidence: %.0f%% | GPU confidence: %.0f%%", hwStatus.getOpenCLConfidence() * 100.0, hwStatus.getGPUConfidence() * 100.0)
         );
      }

      return 1;
   }

   private static boolean requireAdmin(class_2168 source) {
      if (hasPermissionLevel(source, 2)) {
         return true;
      }

      sendError(source, "Developer features require operator permission (level 2+)");
      return false;
   }

   private static boolean canUse(class_2168 source) {
      return hasPermissionLevel(source, 2);
   }

   private static boolean hasPermissionLevel(class_2168 source, int level) {
      return invokeBooleanMethod(source, "hasPermission", level) ? true : invokeBooleanMethod(source, "method_9259", level);
   }

   private static boolean invokeBooleanMethod(Object target, String name, int level) {
      try {
         Method method = target.getClass().getMethod(name, int.class);
         return method.invoke(target, level) instanceof Boolean allowed && allowed;
      } catch (ReflectiveOperationException ignored) {
         return false;
      }
   }

   private static boolean parseToggle(String raw) {
      String normalized = raw == null ? "on" : raw.trim().toLowerCase();

      return switch (normalized) {
         case "on", "true", "enable", "enabled", "1" -> true;
         case "off", "false", "disable", "disabled", "0" -> false;
         default -> throw new IllegalArgumentException("Expected on/off, true/false, enable/disable, or 1/0");
      };
   }

   private static String backendLabel(GpuBackendType backendType) {
      return switch (backendType) {
         case CPU -> "CPU";
         case OPENCL -> "OpenCL";
         case VULKAN -> "Vulkan";
      };
   }

   private static String fallbackReason(String reason) {
      return reason != null && !reason.isBlank() ? reason : "Unknown";
   }
}
