package org.admany.quantified.core.neoforge.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import org.admany.quantified.api.compute.GpuBackendPreference;
import org.admany.quantified.api.compute.GpuBackendType;
import org.admany.quantified.core.common.commands.QuantifiedCommandService;
import org.admany.quantified.core.common.config.MultithreadingConfig;
import org.admany.quantified.core.common.dev.DeveloperFeatures;
import org.admany.quantified.core.common.gpu.backend.GpuBackendRouter;
import org.admany.quantified.core.common.gpu.backend.VulkanExecutionSupport;
import org.admany.quantified.core.common.gpu.backend.VulkanRuntime;
import org.admany.quantified.core.common.opencl.core.OpenCLManager;
import org.admany.quantified.core.common.opencl.gpu.GPUMonitor;
import org.admany.quantified.core.common.opencl.gpu.HardwareDetector;
import org.admany.quantified.core.common.platform.QuantifiedCoreRuntime;
import org.admany.quantified.core.common.telemetry.Metrics;
import org.admany.quantified.core.common.telemetry.TelemetryService;
import org.admany.quantified.core.neoforge.wide.NeoForgeCommandDevAccess;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class QuantifiedNeoForgeCommand {
   private static final Logger LOGGER = LoggerFactory.getLogger(QuantifiedNeoForgeCommand.class);
   private static final int COLOR_PREFIX = 11141290;
   private static final int COLOR_PRIMARY = 14315734;
   private static final int COLOR_SUCCESS = 6942894;
   private static final int COLOR_WARN = 16762967;
   private static final int COLOR_ERROR = 16740193;

   private QuantifiedNeoForgeCommand() {
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      try {
         dispatcher.register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)literal(
                                 "quantified"
                              )
                              .then(
                                 ((LiteralArgumentBuilder)literal("webpanel").executes(QuantifiedNeoForgeCommand::webPanel))
                                    .then(
                                       argument("state", StringArgumentType.word()).executes(ctx -> webPanel(ctx, StringArgumentType.getString(ctx, "state")))
                                    )
                              ))
                           .then(literal("stats").executes(QuantifiedNeoForgeCommand::stats)))
                        .then(literal("config").then(literal("reload").executes(QuantifiedNeoForgeCommand::reloadConfig))))
                     .then(literal("mods").executes(QuantifiedNeoForgeCommand::mods)))
                  .then(literal("gpu").executes(QuantifiedNeoForgeCommand::gpuStatus)))
               .then(
                  ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)literal("dev")
                              .then(
                                 ((LiteralArgumentBuilder)literal("spotlight")
                                       .executes(
                                          ctx -> toggleDeveloper(
                                             ctx, QuantifiedNeoForgeCommand.DeveloperToggle.SPOTLIGHT, QuantifiedNeoForgeCommand.ToggleAction.TOGGLE
                                          )
                                       ))
                                    .then(
                                       argument("state", StringArgumentType.word())
                                          .executes(
                                             ctx -> toggleDeveloper(
                                                ctx, QuantifiedNeoForgeCommand.DeveloperToggle.SPOTLIGHT, QuantifiedNeoForgeCommand.ToggleAction.EXPLICIT
                                             )
                                          )
                                    )
                              ))
                           .then(literal("status").executes(QuantifiedNeoForgeCommand::developerStatus)))
                        .then(literal("opencl-probe").executes(QuantifiedNeoForgeCommand::developerOpenCLProbe)))
                     .then(literal("vulkan-probe").executes(QuantifiedNeoForgeCommand::developerVulkanProbe))
               )
         );
         LOGGER.info("Quantified command tree registered for NeoForge omni bootstrap");
      } catch (Throwable t) {
         LOGGER.error("Failed to register Quantified NeoForge commands - skipping registration to avoid game crash", t);
      }
   }

   private static LiteralArgumentBuilder<CommandSourceStack> literal(String name) {
      return LiteralArgumentBuilder.literal(name);
   }

   private static <T> RequiredArgumentBuilder<CommandSourceStack, T> argument(String name, ArgumentType<T> type) {
      return RequiredArgumentBuilder.argument(name, type);
   }

   private static MutableComponent prefixed(MutableComponent content) {
      return Component.literal("[Quantified] ").withStyle(style -> style.withColor(11141290).withBold(true)).append(content);
   }

   private static MutableComponent colored(String text, int color) {
      return Component.literal(text).withStyle(Style.EMPTY.withColor(color));
   }

   private static void sendInfo(CommandSourceStack source, String message) {
      deliver(source, prefixed(colored(message, 14315734)), false);
   }

   private static void sendSuccess(CommandSourceStack source, String message) {
      deliver(source, prefixed(colored(message, 6942894)), false);
   }

   private static void sendWarn(CommandSourceStack source, String message) {
      deliver(source, prefixed(colored(message, 16762967)), false);
   }

   private static void sendError(CommandSourceStack source, String message) {
      deliver(source, prefixed(colored(message, 16740193)), true);
   }

   private static MutableComponent link(String url) {
      Style style = Style.EMPTY.withColor(14315734).withUnderlined(true);
      ClickEvent clickEvent = openUrlClickEvent(url);
      if (clickEvent != null) {
         style = styleWithClickEvent(style, clickEvent);
      }

      return Component.literal(url).setStyle(style);
   }

   private static ClickEvent openUrlClickEvent(String url) {
      URI uri = URI.create(url);

      try {
         Class<?> openUrlClass = Class.forName("net.minecraft.network.chat.ClickEvent$OpenUrl");
         Constructor<?> constructor = openUrlClass.getConstructor(URI.class);
         return (ClickEvent)constructor.newInstance(uri);
      } catch (ClassNotFoundException var6) {
      } catch (Throwable t) {
         LOGGER.debug("ClickEvent.OpenUrl unavailable; trying legacy ClickEvent constructor", t);
      }

      try {
         Class<?> actionClass = Class.forName("net.minecraft.network.chat.ClickEvent$Action");
         Object openUrlAction = Enum.valueOf(actionClass, "OPEN_URL");
         Constructor<?> constructor = ClickEvent.class.getConstructor(actionClass, String.class);
         return (ClickEvent)constructor.newInstance(openUrlAction, url);
      } catch (Throwable t) {
         LOGGER.warn("Unable to create clickable URL event for {}; sending plain URL instead", url, t);
         return null;
      }
   }

   private static Style styleWithClickEvent(Style base, ClickEvent event) {
      try {
         Method preferred = findMethod(base.getClass(), "withClickEvent", ClickEvent.class);
         if (preferred != null && preferred.getReturnType() == Style.class && preferred.invoke(base, event) instanceof Style style) {
            return style;
         }

         for (Method method : base.getClass().getMethods()) {
            if (method.getParameterCount() == 1
               && method.getReturnType() == Style.class
               && ClickEvent.class.isAssignableFrom(method.getParameterTypes()[0])
               && method.invoke(base, event) instanceof Style style) {
               return style;
            }
         }
      } catch (Throwable t) {
         LOGGER.warn("Failed to apply clickable URL style; sending plain URL instead", t);
      }

      return base;
   }

   private static Method findMethod(Class<?> type, String name, Class<?>... parameterTypes) {
      try {
         return type.getMethod(name, parameterTypes);
      } catch (NoSuchMethodException ignored) {
         for (Method method : type.getMethods()) {
            if (name.equals(method.getName()) && method.getParameterCount() == parameterTypes.length) {
               boolean matches = true;

               for (int i = 0; i < parameterTypes.length; i++) {
                  if (method.getParameterTypes()[i] != parameterTypes[i]) {
                     matches = false;
                     break;
                  }
               }

               if (matches) {
                  return method;
               }
            }
         }

         return null;
      }
   }

   private static int webPanel(CommandContext<CommandSourceStack> context) {
      return webPanel(context, "on");
   }

   private static int webPanel(CommandContext<CommandSourceStack> context, String rawState) {
      LOGGER.info("Executing /quantified webpanel with state={}", rawState);
      if (!requireAdmin(context)) {
         return 0;
      }

      boolean enable;
      try {
         enable = parseToggle(rawState);
      } catch (IllegalArgumentException ex) {
         sendError((CommandSourceStack)context.getSource(), ex.getMessage());
         return 0;
      }

      if (enable) {
         QuantifiedCommandService.DashboardResult result = QuantifiedCommandService.enableDashboardForCommand();
         LOGGER.info(
            "NeoForge omni /quantified webpanel result: success={}, message='{}', url='{}'", new Object[]{result.success(), result.message(), result.url()}
         );
         if (!result.success()) {
            sendError((CommandSourceStack)context.getSource(), result.message());
            return 0;
         }

         MutableComponent message = colored(result.message(), 6942894);
         message.append(Component.literal(" | "));
         message.append(colored("Open UI: ", 14315734));
         message.append(link(result.url()));
         deliver((CommandSourceStack)context.getSource(), prefixed(message), false);
      } else {
         QuantifiedCommandService.DashboardResult result = QuantifiedCommandService.disableDashboard();
         sendInfo((CommandSourceStack)context.getSource(), result.message());
      }

      return 1;
   }

   private static void deliver(CommandSourceStack source, MutableComponent message, boolean failure) {
      try {
         ServerPlayer player = source.getPlayer();
         if (player != null) {
            LOGGER.info(
               "Delivering Quantified NeoForge command message directly to player via sendSystemMessage: failure={}, text={}", failure, message.getString()
            );
            player.sendSystemMessage(message);
            return;
         }
      } catch (Throwable ignored) {
         LOGGER.warn("Direct NeoForge player delivery lookup failed for Quantified command message", ignored);
      }

      try {
         if (failure) {
            LOGGER.info("Delivering Quantified NeoForge command failure via source.sendFailure: text={}", message.getString());
            source.sendFailure(message);
         } else {
            LOGGER.info("Delivering Quantified NeoForge command success via source.sendSuccess: text={}", message.getString());
            source.sendSuccess(() -> message, false);
         }
      } catch (Throwable primaryFailure) {
         LOGGER.warn("Primary NeoForge command delivery failed, falling back to source.sendSystemMessage", primaryFailure);
         source.sendSystemMessage(message);
      }
   }

   private static int stats(CommandContext<CommandSourceStack> context) {
      sendInfo((CommandSourceStack)context.getSource(), "Performance Statistics");
      TelemetryService.SchedulerSnapshot snap = TelemetryService.getLatest();
      if (snap != null) {
         sendInfo(
            (CommandSourceStack)context.getSource(), String.format("Tasks: %d submitted, %d executed (%.1f/s)", snap.submitted, snap.executed, snap.execRate)
         );
         sendInfo(
            (CommandSourceStack)context.getSource(),
            String.format("Queue: %d | Workers: %d foreground, %d background", snap.queueSize, snap.foregroundWorkers, snap.backgroundWorkers)
         );
      } else {
         sendWarn((CommandSourceStack)context.getSource(), "No telemetry data available");
      }

      long requests = Metrics.get("async_requests");
      long cacheHits = Metrics.get("cache_hits");
      long cacheMisses = Metrics.get("cache_misses");
      long networkPackets = Metrics.get("network_packets");
      sendInfo(
         (CommandSourceStack)context.getSource(),
         String.format(
            "Requests: %d | Cache: %d/%d hits (%.1f%%)",
            requests,
            cacheHits,
            cacheHits + cacheMisses,
            cacheHits + cacheMisses > 0L ? cacheHits * 100.0 / (cacheHits + cacheMisses) : 0.0
         )
      );
      sendInfo((CommandSourceStack)context.getSource(), String.format("Network: %d packets", networkPackets));
      return 1;
   }

   private static int reloadConfig(CommandContext<CommandSourceStack> context) {
      MultithreadingConfig.initializeGlobals(MultithreadingConfig.LOGGER);
      sendSuccess((CommandSourceStack)context.getSource(), "Configuration reloaded successfully");
      return 1;
   }

   private static int mods(CommandContext<CommandSourceStack> context) {
      ConcurrentHashMap<String, QuantifiedCoreRuntime.ModInfo> registeredMods = QuantifiedCoreRuntime.getRegisteredMods();
      sendInfo((CommandSourceStack)context.getSource(), "Registered Mods");
      if (registeredMods.isEmpty()) {
         sendWarn((CommandSourceStack)context.getSource(), "No mods registered with Quantified API");
         return 1;
      }

      sendInfo((CommandSourceStack)context.getSource(), String.format("Total: %d mods", registeredMods.size()));

      for (Entry<String, QuantifiedCoreRuntime.ModInfo> entry : registeredMods.entrySet()) {
         QuantifiedCoreRuntime.ModInfo info = entry.getValue();
         String status = info.active ? "Active" : "Inactive";
         long age = System.currentTimeMillis() - info.lastActivity;
         String ageStr = age < 60000L ? age / 1000L + "s ago" : age / 60000L + "m ago";
         sendInfo((CommandSourceStack)context.getSource(), info.modId + " v" + info.version + " | " + status + " | Last: " + ageStr);
      }

      return 1;
   }

   private static int gpuStatus(CommandContext<CommandSourceStack> context) {
      OpenCLManager.RuntimeStatus openclStatus = OpenCLManager.runtimeStatus();
      boolean vulkanBindingsPresent = VulkanRuntime.hasBindings();
      boolean vulkanRuntimeInitialized = VulkanExecutionSupport.hasExecutableRuntime();
      String vulkanFailureReason = vulkanBindingsPresent
         ? VulkanExecutionSupport.failureReason()
         : "Using isolated bundled Vulkan runtime for this Minecraft version";
      boolean vulkanProbeAvailable = VulkanRuntime.isAvailable() || VulkanRuntime.runtimeMode() == VulkanRuntime.RuntimeMode.ISOLATED;
      GpuBackendType activeBackend = GpuBackendRouter.selectBackend(
            "dashboard", null, true, OpenCLManager.hasExecutableRuntime(), true, VulkanExecutionSupport.hasExecutableRuntime()
         )
         .backendType();
      GpuBackendPreference preferredBackend = GpuBackendRouter.getDefaultPreference();
      sendInfo((CommandSourceStack)context.getSource(), "GPU Acceleration Status");
      sendInfo((CommandSourceStack)context.getSource(), "Preferred: " + preferredBackend.displayLabel() + " | Active: " + backendLabel(activeBackend));
      if (vulkanProbeAvailable) {
         sendSuccess((CommandSourceStack)context.getSource(), "Vulkan: Probe Succeeded");
         sendInfo((CommandSourceStack)context.getSource(), "Vulkan device: " + VulkanExecutionSupport.deviceName());
         sendInfo((CommandSourceStack)context.getSource(), "Vulkan runtime: " + (vulkanRuntimeInitialized ? "Initialized" : "Deferred until first use"));
      } else {
         sendWarn((CommandSourceStack)context.getSource(), "Vulkan: Not Available");
         sendWarn((CommandSourceStack)context.getSource(), "Vulkan reason: " + fallbackReason(vulkanFailureReason));
      }

      if (OpenCLManager.isAvailable()) {
         sendSuccess((CommandSourceStack)context.getSource(), "OpenCL: Available");
         GPUMonitor.GPUStatus status = OpenCLManager.getGPUStatus();
         if (status != null) {
            long cacheUsedMb = Math.max(0L, status.usedVramBytes()) / 1048576L;
            long cacheBudgetMb = Math.max(1L, status.totalVramBytes()) / 1048576L;
            double vramUsage = status.memoryUtilization() * 100.0;
            double systemUsage = status.systemUsageRatio() * 100.0;
            double computeUsage = status.computeUtilization() * 100.0;
            double temperature = status.temperatureC();
            sendInfo(
               (CommandSourceStack)context.getSource(),
               String.format(
                  "OpenCL cache: %d/%d MB (%.1f%%) | System VRAM: %.1f%% | Compute: %.1f%% | Temp: %.1fC",
                  cacheUsedMb,
                  cacheBudgetMb,
                  vramUsage,
                  systemUsage,
                  computeUsage,
                  temperature
               )
            );
         } else {
            sendWarn((CommandSourceStack)context.getSource(), "OpenCL monitoring: Unavailable");
         }
      } else {
         sendWarn((CommandSourceStack)context.getSource(), "OpenCL: Not Available");
         sendWarn((CommandSourceStack)context.getSource(), "OpenCL reason: " + fallbackReason(openclStatus.failureReason()));
         HardwareDetector.HardwareStatus hwStatus = HardwareDetector.detailedDetect();
         sendInfo(
            (CommandSourceStack)context.getSource(),
            String.format("OpenCL confidence: %.0f%% | GPU confidence: %.0f%%", hwStatus.getOpenCLConfidence() * 100.0, hwStatus.getGPUConfidence() * 100.0)
         );
         boolean contextOk = hwStatus.getDetectionResults().isContextCreationSuccessful();
         sendInfo((CommandSourceStack)context.getSource(), "OpenCL context test: " + (contextOk ? "PASS" : "FAIL"));
      }

      return 1;
   }

   private static int toggleDeveloper(
      CommandContext<CommandSourceStack> context, QuantifiedNeoForgeCommand.DeveloperToggle toggle, QuantifiedNeoForgeCommand.ToggleAction action
   ) {
      if (!requireAdmin(context)) {
         return 0;
      }

      boolean enable;
      if (action == QuantifiedNeoForgeCommand.ToggleAction.TOGGLE) {
         enable = !currentDeveloperState(toggle);
      } else {
         try {
            enable = parseToggle(StringArgumentType.getString(context, "state"));
         } catch (IllegalArgumentException ex) {
            sendError((CommandSourceStack)context.getSource(), ex.getMessage());
            return 0;
         }
      }

      if (toggle == QuantifiedNeoForgeCommand.DeveloperToggle.SPOTLIGHT) {
         DeveloperFeatures.setModSpotlightEnabled(enable, true);
      }

      sendInfo((CommandSourceStack)context.getSource(), "Developer " + toggle.displayName + " " + (enable ? "enabled" : "disabled"));
      return 1;
   }

   private static String backendLabel(GpuBackendType backendType) {
      return switch (backendType) {
         case CPU -> "CPU";
         case OPENCL -> "OpenCL";
         case VULKAN -> "Vulkan";
      };
   }

   private static int developerStatus(CommandContext<CommandSourceStack> context) {
      if (!requireAdmin(context)) {
         return 0;
      }

      sendInfo((CommandSourceStack)context.getSource(), "Developer Features");
      sendInfo((CommandSourceStack)context.getSource(), "Mode: " + flag(DeveloperFeatures.isDeveloperModeEnabled()));
      sendInfo((CommandSourceStack)context.getSource(), "Hints: ALWAYS ON | Spotlight: " + flag(DeveloperFeatures.isModSpotlightEnabled()));
      return 1;
   }

   private static int developerOpenCLProbe(CommandContext<CommandSourceStack> context) {
      if (!requireAdmin(context)) {
         return 0;
      } else if (!DeveloperFeatures.isDeveloperModeEnabled()) {
         sendError((CommandSourceStack)context.getSource(), "Developer mode is not enabled");
         return 0;
      } else {
         sendInfo((CommandSourceStack)context.getSource(), "Starting OpenCL probe in background...");
         DeveloperFeatures.runOpenCLProbe().whenComplete((success, ex) -> {
            if (ex != null) {
               sendError((CommandSourceStack)context.getSource(), "OpenCL probe failed: " + ex.getMessage());
            } else {
               if (Boolean.TRUE.equals(success)) {
                  sendSuccess((CommandSourceStack)context.getSource(), "OpenCL acceleration initialized successfully");
               } else {
                  String reason = fallbackReason(OpenCLManager.runtimeStatus().failureReason());
                  sendWarn((CommandSourceStack)context.getSource(), "OpenCL acceleration is not available on this system: " + reason);
               }
            }
         });
         return 1;
      }
   }

   private static int developerVulkanProbe(CommandContext<CommandSourceStack> context) {
      if (!requireAdmin(context)) {
         return 0;
      } else if (!DeveloperFeatures.isDeveloperModeEnabled()) {
         sendError((CommandSourceStack)context.getSource(), "Developer mode is not enabled");
         return 0;
      } else {
         sendInfo((CommandSourceStack)context.getSource(), "Starting Vulkan probe in background...");
         DeveloperFeatures.runVulkanProbe().whenComplete((success, ex) -> {
            if (ex != null) {
               sendError((CommandSourceStack)context.getSource(), "Vulkan probe failed: " + ex.getMessage());
            } else {
               if (Boolean.TRUE.equals(success)) {
                  sendSuccess((CommandSourceStack)context.getSource(), "Vulkan probe succeeded on " + VulkanExecutionSupport.deviceName());
                  sendInfo((CommandSourceStack)context.getSource(), "Vulkan runtime will initialize on first use");
               } else {
                  String reason = fallbackReason(VulkanExecutionSupport.failureReason());
                  sendWarn((CommandSourceStack)context.getSource(), "Vulkan acceleration is not available on this system: " + reason);
               }
            }
         });
         return 1;
      }
   }

   private static boolean requireAdmin(CommandContext<CommandSourceStack> context) {
      if (!NeoForgeCommandDevAccess.hasDevAccess((CommandSourceStack)context.getSource())) {
         sendError((CommandSourceStack)context.getSource(), "Developer features require operator permission (level 2+)");
         return false;
      } else {
         return true;
      }
   }

   private static boolean parseToggle(String state) {
      return switch (state.toLowerCase()) {
         case "on", "true", "enable", "enabled" -> true;
         case "off", "false", "disable", "disabled" -> false;
         default -> throw new IllegalArgumentException("Unknown state: " + state);
      };
   }

   private static String flag(boolean value) {
      return value ? "ON" : "OFF";
   }

   private static String fallbackReason(String reason) {
      return reason != null && !reason.isBlank() ? reason : "Unknown reason";
   }

   private static boolean currentDeveloperState(QuantifiedNeoForgeCommand.DeveloperToggle toggle) {
      return toggle == QuantifiedNeoForgeCommand.DeveloperToggle.SPOTLIGHT && DeveloperFeatures.isModSpotlightEnabled();
   }

   private enum DeveloperToggle {
      SPOTLIGHT("mod spotlight");

      private final String displayName;

      DeveloperToggle(String displayName) {
         this.displayName = displayName;
      }
   }

   private enum ToggleAction {
      TOGGLE,
      EXPLICIT;
   }
}
