package org.admany.quantified.core.common.vulkan.core;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.admany.quantified.core.common.config.MultithreadingConfig;
import org.admany.quantified.core.common.dev.DeveloperOverlayManager;
import org.admany.quantified.core.common.gpu.backend.VulkanRuntime;
import org.admany.quantified.core.common.util.LwjglRuntimeTuning;
import org.admany.quantified.core.common.util.VulkanLoaderIsolation;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VK11;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkApplicationInfo;
import org.lwjgl.vulkan.VkBufferCopy;
import org.lwjgl.vulkan.VkBufferCreateInfo;
import org.lwjgl.vulkan.VkBufferMemoryBarrier;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkCommandBufferAllocateInfo;
import org.lwjgl.vulkan.VkCommandBufferBeginInfo;
import org.lwjgl.vulkan.VkCommandPoolCreateInfo;
import org.lwjgl.vulkan.VkComputePipelineCreateInfo;
import org.lwjgl.vulkan.VkDescriptorBufferInfo;
import org.lwjgl.vulkan.VkDescriptorPoolCreateInfo;
import org.lwjgl.vulkan.VkDescriptorPoolSize;
import org.lwjgl.vulkan.VkDescriptorSetAllocateInfo;
import org.lwjgl.vulkan.VkDescriptorSetLayoutBinding;
import org.lwjgl.vulkan.VkDescriptorSetLayoutCreateInfo;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkDeviceCreateInfo;
import org.lwjgl.vulkan.VkDeviceQueueCreateInfo;
import org.lwjgl.vulkan.VkFenceCreateInfo;
import org.lwjgl.vulkan.VkInstance;
import org.lwjgl.vulkan.VkInstanceCreateInfo;
import org.lwjgl.vulkan.VkMemoryAllocateInfo;
import org.lwjgl.vulkan.VkMemoryRequirements;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceFeatures2;
import org.lwjgl.vulkan.VkPhysicalDeviceFloatControlsProperties;
import org.lwjgl.vulkan.VkPhysicalDeviceMemoryProperties;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties2;
import org.lwjgl.vulkan.VkPhysicalDeviceVulkan12Features;
import org.lwjgl.vulkan.VkPipelineLayoutCreateInfo;
import org.lwjgl.vulkan.VkPipelineShaderStageCreateInfo;
import org.lwjgl.vulkan.VkPushConstantRange;
import org.lwjgl.vulkan.VkQueue;
import org.lwjgl.vulkan.VkQueueFamilyProperties;
import org.lwjgl.vulkan.VkSemaphoreCreateInfo;
import org.lwjgl.vulkan.VkSemaphoreTypeCreateInfo;
import org.lwjgl.vulkan.VkSemaphoreWaitInfo;
import org.lwjgl.vulkan.VkShaderModuleCreateInfo;
import org.lwjgl.vulkan.VkSubmitInfo;
import org.lwjgl.vulkan.VkTimelineSemaphoreSubmitInfo;
import org.lwjgl.vulkan.VkWriteDescriptorSet;
import org.lwjgl.vulkan.VkDeviceQueueCreateInfo.Buffer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VulkanInProcessManager {
   private static final Logger LOGGER = LoggerFactory.getLogger(VulkanInProcessManager.class);
   private static final long EXECUTION_TIMEOUT_NANOS = 30000000000L;
   private static final int MAX_PENDING_TASKS = 256;
   private static final int MAX_IN_FLIGHT_WORKSPACES = 3;
   private static final int MAX_CUSTOM_PROGRAMS = 64;
   private static final long MAX_ACCEPTED_VRAM_BYTES = 536870912L;
   private static final long INLINE_VRAM_BYTES_LIMIT = 33554432L;
   private static final int INLINE_COMPUTE_UNITS_LIMIT = 1500000;
   private static final long INIT_RETRY_COOLDOWN_MS = 30000L;
   private static final long DEVICE_LOCAL_TRANSFER_THRESHOLD_BYTES = 262144L;
   private static final long DEFAULT_SLAB_BYTES = 268435456L;
   private static final long MIN_SLAB_BYTES = 16777216L;
   private static final String SLAB_BYTES_PROPERTY = "quantified.vulkan.slabBytes";
   private static final String INLINE_EXECUTION_PROPERTY = "quantified.vulkan.allowInlineExecution";
   private static final int VECTOR_LOCAL_SIZE_X = 256;
   private static final int VECTOR_ELEMENTS_PER_INVOCATION = 8;
   private static final int MONTE_CARLO_SAMPLES_PER_INVOCATION = 32;
   private static final int TERRAIN_LOCAL_SIZE_X = 256;
   private static final int TERRAIN_OUTPUT_COMPONENTS = 4;
   private static final String VECTOR_ADD_SHADER_RESOURCE = "/quantified/shaders/vulkan/vector_add.comp.spv";
   private static final String MATRIX_MULTIPLY_SHADER_RESOURCE = "/quantified/shaders/vulkan/matrix_multiply.comp.spv";
   private static final String MONTE_CARLO_PI_SHADER_RESOURCE = "/quantified/shaders/vulkan/monte_carlo_pi.comp.spv";
   private static final String TERRAIN_GENERATION_SHADER_RESOURCE = "/quantified/shaders/vulkan/terrain_generation.comp.spv";
   private static final String TERRAIN_GENERATION_LEGACY_SHADER_RESOURCE = "/quantified/shaders/vulkan/terrain_generation_legacy.comp.spv";
   private static final String AUTO_RUNTIME_INIT_PROPERTY = "quantified.vulkan.autoRuntimeInit";
   private static final String PROBE_ONLY_PROPERTY = "quantified.vulkan.probeOnly";
   private static final String TIMELINE_SEMAPHORES_PROPERTY = "quantified.vulkan.timelineSemaphores";
   private static final String REQUIRE_DETERMINISTIC_FLOAT32_PROPERTY = "quantified.vulkan.requireDeterministicFloat32";
   private static final boolean REQUIRE_DETERMINISTIC_FLOAT32 = Boolean.parseBoolean(
      System.getProperty("quantified.vulkan.requireDeterministicFloat32", "true")
   );
   private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
   private static final Object INIT_MUTEX = new Object();
   private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(3, new VulkanInProcessManager.VulkanThreadFactory());
   private static final ExecutorService INIT_EXECUTOR = Executors.newSingleThreadExecutor(
      runnable -> LwjglRuntimeTuning.newDaemonThread(runnable, "Quantified-Vulkan-Init", LwjglRuntimeTuning.gpuThreadStackSizeKb())
   );
   private static final ExecutorService PROBE_EXECUTOR = Executors.newSingleThreadExecutor(
      runnable -> LwjglRuntimeTuning.newDaemonThread(runnable, "Quantified-Vulkan-Probe", LwjglRuntimeTuning.probeThreadStackSizeKb())
   );
   private static final AtomicReference<String> PREFERRED_DEVICE = new AtomicReference<>();
   private static final AtomicReference<CompletableFuture<Boolean>> ACTIVE_PROBE = new AtomicReference<>();
   private static final AtomicReference<CompletableFuture<Boolean>> ACTIVE_INIT = new AtomicReference<>();
   private static final AtomicBoolean VULKAN_PROBING = new AtomicBoolean(false);
   private static final AtomicBoolean DEFERRED_RUNTIME_INIT_LOGGED = new AtomicBoolean(false);
   private static final AtomicLong VRAM_PRESSURE_COOLDOWN_UNTIL_MS = new AtomicLong(0L);
   private static final AtomicLong LAST_PRESSURE_LOG_MS = new AtomicLong(0L);
   private static volatile VulkanInProcessManager.State state;
   private static volatile VulkanInProcessManager.RuntimeStatus lastStatus = VulkanInProcessManager.RuntimeStatus.failed("Vulkan not initialized");
   private static volatile long nextInitRetryMs = 0L;

   private VulkanInProcessManager() {
   }

   public static boolean isAvailable() {
      return INITIALIZED.get() && state != null;
   }

   public static boolean hasExecutableRuntime() {
      return isAvailable() || VulkanIsolatedExecutor.canExecute();
   }

   public static VulkanInProcessManager.RuntimeStatus runtimeStatus() {
      if (INITIALIZED.get() && state != null) {
         return VulkanInProcessManager.RuntimeStatus.available();
      }

      VulkanRuntime.AvailabilitySnapshot snapshot = VulkanRuntime.snapshot();
      return !snapshot.available() ? VulkanInProcessManager.RuntimeStatus.failed(snapshot.failureReason()) : lastStatus;
   }

   public static void notePending(String reason) {
      String detail = reason != null && !reason.isBlank() ? reason : "Vulkan probe pending";
      lastStatus = VulkanInProcessManager.RuntimeStatus.failed(detail);
   }

   public static boolean isProbeRunning() {
      CompletableFuture<Boolean> active = ACTIVE_PROBE.get();
      return VULKAN_PROBING.get() || active != null && !active.isDone();
   }

   public static boolean isRuntimeWarmupRunning() {
      CompletableFuture<Boolean> active = ACTIVE_INIT.get();
      return active != null && !active.isDone();
   }

   public static boolean isInVramPressureCooldown() {
      long now = System.currentTimeMillis();
      long until = VRAM_PRESSURE_COOLDOWN_UNTIL_MS.get();
      if (until <= now) {
         return false;
      }

      VulkanResidencyManager.notePressureCooldownHit();
      long lastLog = LAST_PRESSURE_LOG_MS.get();
      if (now - lastLog > VulkanResidencyManager.pressureLogIntervalMs() && LAST_PRESSURE_LOG_MS.compareAndSet(lastLog, now)) {
         long seconds = Math.max(1L, (until - now) / 1000L);
         DeveloperOverlayManager.recordApiLog("[Vulkan] VRAM spike - routing GPU work to CPU for ~" + seconds + "s");
      }

      return true;
   }

   public static Map<String, Object> residencySnapshot() {
      VulkanInProcessManager.State local = state;
      long reservedBytes = 0L;
      long localMemoryBytes = 0L;
      int slabCount = 0;
      int workspacePoolCount = 0;
      long workspacePoolBytes = 0L;
      if (local != null) {
         reservedBytes = local.memoryAllocator.reservedBytes();
         localMemoryBytes = local.localMemoryBytes;
         slabCount = local.memoryAllocator.slabCount();
         synchronized (local.workspaceMutex) {
            workspacePoolCount = local.workspaces.size();

            for (VulkanInProcessManager.DispatchWorkspacePool pool : local.workspaces.values()) {
               workspacePoolBytes += pool.totalBytes();
            }
         }
      }

      long now = System.currentTimeMillis();
      long cooldownUntil = VRAM_PRESSURE_COOLDOWN_UNTIL_MS.get();
      boolean cooldownActive = cooldownUntil > now;
      long cooldownRemainingMs = cooldownActive ? Math.max(0L, cooldownUntil - now) : 0L;
      return VulkanResidencyManager.snapshot(
            reservedBytes, localMemoryBytes, slabCount, workspacePoolCount, workspacePoolBytes, cooldownActive, cooldownRemainingMs
         )
         .toMap();
   }

   public static long activeTaskVramBytes() {
      return VulkanRuntimeActivityTracker.activeVramBytes();
   }

   public static int activeTaskComputeUnits() {
      return VulkanRuntimeActivityTracker.activeComputeUnits();
   }

   public static long lastTaskActivityMs() {
      return VulkanRuntimeActivityTracker.lastTaskActivityMs();
   }

   private static void queueAutomaticWarmup(String reason) {
      if (!INITIALIZED.get() || state == null) {
         if (!isInitRetryCoolingDown() && VulkanRuntime.isAvailable()) {
            DEFERRED_RUNTIME_INIT_LOGGED.set(false);
            warmupAsync(reason);
         }
      }
   }

   public static CompletableFuture<Boolean> forceProbe() {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         lastStatus = VulkanInProcessManager.RuntimeStatus.failed("GPU acceleration disabled in configuration");
         return CompletableFuture.completedFuture(false);
      } else {
         CompletableFuture<Boolean> existing = ACTIVE_PROBE.get();
         if (existing != null && !existing.isDone()) {
            return existing;
         } else {
            CompletableFuture<Boolean> future = new CompletableFuture<>();
            if (!ACTIVE_PROBE.compareAndSet(existing, future)) {
               CompletableFuture<Boolean> concurrent = ACTIVE_PROBE.get();
               return concurrent != null ? concurrent : future;
            } else {
               PROBE_EXECUTOR.submit(() -> {
                  try {
                     future.complete(runManagedProbe());
                  } catch (Throwable thr) {
                     future.completeExceptionally(thr);
                  } finally {
                     ACTIVE_PROBE.compareAndSet(future, null);
                  }
               });
               return future;
            }
         }
      }
   }

   private static boolean runManagedProbe() {
      if (INITIALIZED.get() && state != null) {
         return true;
      }

      VulkanRuntime.AvailabilitySnapshot cachedSnapshot = VulkanRuntime.cachedSnapshot();
      if (isUsableProbeSnapshot(cachedSnapshot)) {
         if (cachedSnapshot.available() && !Boolean.getBoolean("quantified.vulkan.probeOnly")) {
            queueAutomaticWarmup("probe-cached");
         }

         return true;
      } else {
         if (!VULKAN_PROBING.compareAndSet(false, true)) {
            LOGGER.debug("Skipping Vulkan probe because another probe is already running");
            return INITIALIZED.get() && state != null;
         }

         notePending("Vulkan probe in progress");

         try {
            VulkanRuntime.AvailabilitySnapshot snapshot = VulkanRuntime.reprobe();
            if (snapshot.available()) {
               LOGGER.info("Vulkan probe succeeded for {} device(s); queueing runtime warmup", snapshot.devices().size());
               DeveloperOverlayManager.recordApiLog("[Vulkan] Probe succeeded - " + deviceName());
               if (!Boolean.getBoolean("quantified.vulkan.probeOnly")) {
                  queueAutomaticWarmup("probe-succeeded");
               }

               return true;
            } else {
               String reason = snapshot.failureReason();
               if (reason != null && !reason.isBlank()) {
                  LOGGER.warn("Vulkan acceleration unavailable: " + reason);
                  DeveloperOverlayManager.recordApiLog("[Vulkan] Probe failed - " + reason);
               } else {
                  LOGGER.warn("Vulkan acceleration unavailable");
                  DeveloperOverlayManager.recordApiLog("[Vulkan] Probe failed - Unknown reason");
               }

               return false;
            }
         } finally {
            VULKAN_PROBING.set(false);
         }
      }
   }

   public static boolean forceProbeSynchronous() {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         lastStatus = VulkanInProcessManager.RuntimeStatus.failed("GPU acceleration disabled in configuration");
         return false;
      }

      if (INITIALIZED.get() && state != null) {
         return true;
      }

      VulkanRuntime.AvailabilitySnapshot cachedSnapshot = VulkanRuntime.cachedSnapshot();
      if (isUsableProbeSnapshot(cachedSnapshot)) {
         if (cachedSnapshot.available() && !Boolean.getBoolean("quantified.vulkan.probeOnly")) {
            queueAutomaticWarmup("probe-cached-sync");
         }

         return true;
      } else {
         Thread current = Thread.currentThread();
         LOGGER.info("[Vulkan] forceProbeSynchronous() on thread '" + current.getName() + "' (group=" + current.getThreadGroup().getName() + ")");
         notePending("Vulkan probe in progress");
         VulkanRuntime.AvailabilitySnapshot snapshot = VulkanRuntime.reprobe();
         if (snapshot.available()) {
            LOGGER.info("Vulkan probe succeeded for {} device(s); queueing runtime warmup", snapshot.devices().size());
            DeveloperOverlayManager.recordApiLog("[Vulkan] Probe succeeded - " + deviceName());
            if (!Boolean.getBoolean("quantified.vulkan.probeOnly")) {
               queueAutomaticWarmup("probe-succeeded-sync");
            }

            return true;
         } else {
            String reason = snapshot.failureReason();
            if (reason != null && !reason.isBlank()) {
               LOGGER.warn("Vulkan acceleration unavailable: " + reason);
               DeveloperOverlayManager.recordApiLog("[Vulkan] Probe failed - " + reason);
            } else {
               LOGGER.warn("Vulkan acceleration unavailable");
               DeveloperOverlayManager.recordApiLog("[Vulkan] Probe failed - Unknown reason");
            }

            return false;
         }
      }
   }

   private static boolean isUsableProbeSnapshot(VulkanRuntime.AvailabilitySnapshot snapshot) {
      return snapshot != null && (snapshot.available() || VulkanRuntime.runtimeMode() == VulkanRuntime.RuntimeMode.ISOLATED && !snapshot.devices().isEmpty());
   }

   public static CompletableFuture<Boolean> warmupAsync() {
      return warmupAsync("manual");
   }

   public static CompletableFuture<Boolean> warmupAsync(String reason) {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         lastStatus = VulkanInProcessManager.RuntimeStatus.failed("GPU acceleration disabled in configuration");
         return CompletableFuture.completedFuture(false);
      } else if (INITIALIZED.get() && state != null) {
         return CompletableFuture.completedFuture(true);
      } else if (isInitRetryCoolingDown()) {
         return CompletableFuture.completedFuture(false);
      } else {
         CompletableFuture<Boolean> existing = ACTIVE_INIT.get();
         if (existing != null && !existing.isDone()) {
            return existing;
         } else {
            CompletableFuture<Boolean> future = new CompletableFuture<>();
            if (!ACTIVE_INIT.compareAndSet(existing, future)) {
               CompletableFuture<Boolean> concurrent = ACTIVE_INIT.get();
               return concurrent != null ? concurrent : future;
            } else {
               String triggerReason = reason != null && !reason.isBlank() ? reason : "manual";
               lastStatus = VulkanInProcessManager.RuntimeStatus.failed("Vulkan runtime initialization queued (" + triggerReason + ")");
               LOGGER.info("Vulkan runtime initialization queued (" + triggerReason + ")");
               DeveloperOverlayManager.recordApiLog("[Vulkan] Runtime warmup queued (" + triggerReason + ")");
               INIT_EXECUTOR.submit(() -> {
                  try {
                     boolean initialized = ensureInitialised();
                     if (initialized) {
                        DEFERRED_RUNTIME_INIT_LOGGED.set(false);
                        DeveloperOverlayManager.recordApiLog("[Vulkan] Runtime ready - " + deviceName());
                     }

                     future.complete(initialized);
                  } catch (Throwable throwable) {
                     String detail = describeThrowable(throwable);
                     lastStatus = VulkanInProcessManager.RuntimeStatus.failed("Vulkan runtime warmup failed: " + detail);
                     LOGGER.warn("Vulkan runtime warmup failed (" + triggerReason + ")", throwable);
                     DeveloperOverlayManager.recordApiLog("[Vulkan] Runtime warmup failed (" + triggerReason + ") - " + detail);
                     future.complete(false);
                  } finally {
                     ACTIVE_INIT.compareAndSet(future, null);
                  }
               });
               return future;
            }
         }
      }
   }

   public static boolean ensureInitialised() {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         lastStatus = VulkanInProcessManager.RuntimeStatus.failed("GPU acceleration disabled in configuration");
         return false;
      }

      if (INITIALIZED.get() && state != null) {
         return true;
      }

      if (isInitRetryCoolingDown()) {
         return false;
      }

      synchronized (INIT_MUTEX) {
         if (INITIALIZED.get() && state != null) {
            return true;
         }

         if (isInitRetryCoolingDown()) {
            return false;
         }

         LwjglRuntimeTuning.ensureConfigured();
         LwjglRuntimeTuning.ensureThreadLocalStack();
         VulkanRuntime.AvailabilitySnapshot runtime = VulkanRuntime.snapshot();
         if (!runtime.available() && !isUsableProbeSnapshot(runtime)) {
            lastStatus = VulkanInProcessManager.RuntimeStatus.failed(runtime.failureReason());
            return false;
         }

         boolean var10000;
         try {
            state = createState(runtime.selectedApiVersion());
            INITIALIZED.set(true);
            nextInitRetryMs = 0L;
            lastStatus = VulkanInProcessManager.RuntimeStatus.available();
            LOGGER.info("Vulkan initialized on device: " + deviceName());
            var10000 = true;
         } catch (Throwable throwable) {
            LOGGER.warn("Vulkan initialization failed", throwable);
            cleanupState(state);
            state = null;
            INITIALIZED.set(false);
            nextInitRetryMs = System.currentTimeMillis() + 30000L;
            lastStatus = VulkanInProcessManager.RuntimeStatus.failed("Vulkan initialization failed: " + describeThrowable(throwable));
            return false;
         }

         return var10000;
      }
   }

   public static void setPreferredDevice(String preferredDevice) {
      String normalized = normalizeDevicePreference(preferredDevice);
      String previous = PREFERRED_DEVICE.getAndSet(normalized);
      if (!Objects.equals(previous, normalized)) {
         shutdown();
      }
   }

   public static void clearPreferredDevice() {
      setPreferredDevice(null);
   }

   public static List<VulkanInProcessManager.VulkanDeviceInfo> listDevices() {
      LwjglRuntimeTuning.ensureConfigured();
      VulkanRuntime.AvailabilitySnapshot runtime = VulkanRuntime.snapshot();
      if (!runtime.bindingPresent()) {
         return List.of();
      }

      if (!runtime.devices().isEmpty()) {
         ArrayList<VulkanInProcessManager.VulkanDeviceInfo> devices = new ArrayList<>(runtime.devices().size());

         for (VulkanRuntime.ProbeDeviceInfo device : runtime.devices()) {
            devices.add(
               new VulkanInProcessManager.VulkanDeviceInfo(
                  device.id(), sanitizeDeviceName(device.name()), device.vendor(), device.localMemoryBytes(), device.deviceType(), device.softwareAdapter()
               )
            );
         }

         return dedupeDeviceInfos(devices);
      } else {
         int apiVersion = preferredApiVersion(runtime);
         if (apiVersion == 0) {
            return List.of();
         }

         VkInstance instance = null;

         List<VulkanInProcessManager.VulkanDeviceInfo> list;
         try {
            instance = createInstance(apiVersion);
            List<VulkanInProcessManager.PhysicalSelection> selections = enumeratePhysicalDevices(instance);
            ArrayList<VulkanInProcessManager.VulkanDeviceInfo> devices = new ArrayList<>(selections.size());

            for (VulkanInProcessManager.PhysicalSelection selection : selections) {
               devices.add(
                  new VulkanInProcessManager.VulkanDeviceInfo(
                     selection.id(),
                     selection.deviceName(),
                     selection.vendorName(),
                     selection.localMemoryBytes(),
                     selection.deviceType(),
                     selection.softwareAdapter()
                  )
               );
            }

            list = dedupeDeviceInfos(devices);
            if (instance == null) {
               return list;
            }
         } catch (Throwable var21) {
            Throwable throwable = var21;

            try {
               String reason = describeThrowable(throwable);
               lastStatus = VulkanInProcessManager.RuntimeStatus.failed(reason);
               LOGGER.debug("Failed to enumerate Vulkan devices", throwable);
               return List.of();
            } catch (Throwable throwable2) {
               throw throwable2;
            } finally {
               if (instance != null) {
                  try {
                     VK10.vkDestroyInstance(instance, null);
                  } catch (Throwable var17) {
                  }
               }
            }
         }

         try {
            VK10.vkDestroyInstance(instance, null);
            return list;
         } catch (Throwable var19) {
            return list;
         }
      }
   }

   public static <T> CompletableFuture<T> executeOnGpu(VulkanTask<T> task) {
      Objects.requireNonNull(task, "task");
      if (INITIALIZED.get() && state != null) {
         if (shouldExecuteInline(task)) {
            try {
               if (!ensureInitialised()) {
                  return CompletableFuture.completedFuture(task.cpuFallback().get());
               }

               return CompletableFuture.completedFuture(executeTracked(task, () -> task.executeOnGPU(VulkanInProcessManager.VulkanManagerHolder.CONTEXT)));
            } catch (Throwable throwable) {
               LOGGER.debug("Inline Vulkan execution failed, falling back to async for task {}", task.name(), throwable);
            }
         }

         return CompletableFuture.supplyAsync(
            () -> !ensureInitialised()
               ? task.cpuFallback().get()
               : executeTracked(task, () -> task.executeOnGPU(VulkanInProcessManager.VulkanManagerHolder.CONTEXT)),
            EXECUTOR
         );
      } else {
         if (!isInitRetryCoolingDown() && VulkanRuntime.isAvailable()) {
            queueAutomaticWarmup("execute-on-gpu");
         }

         return CompletableFuture.completedFuture(task.cpuFallback().get());
      }
   }

   private static <T> T executeTracked(VulkanTask<?> task, VulkanInProcessManager.CheckedSupplier<T> supplier) {
      VulkanRuntimeActivityTracker.TaskSample sample = VulkanRuntimeActivityTracker.beginTask(task.estimatedVramBytes(), task.estimatedComputeUnits());

      try {
         return supplier.get();
      } catch (RuntimeException runtimeException) {
         throw runtimeException;
      } catch (Error error) {
         throw error;
      } catch (Throwable throwable) {
         throw new RuntimeException("Vulkan workload execution failed", throwable);
      } finally {
         VulkanRuntimeActivityTracker.endTask(sample);
      }
   }

   private static boolean shouldExecuteInline(VulkanTask<?> task) {
      if (!Boolean.parseBoolean(System.getProperty("quantified.vulkan.allowInlineExecution", "false"))) {
         return false;
      } else if (task.timeout().isPresent()) {
         return false;
      } else if (Thread.currentThread().getName().startsWith("Quantified-Vulkan")) {
         return false;
      } else if (VulkanResidencyManager.isFrameSensitiveThread(Thread.currentThread())) {
         return false;
      } else {
         return task.estimatedVramBytes() > 33554432L ? false : task.estimatedComputeUnits() <= 1500000;
      }
   }

   public static boolean canAcceptTask(VulkanTask<?> task) {
      if (task == null) {
         return false;
      }

      if (task.estimatedVramBytes() > 536870912L) {
         return false;
      }

      if (isInVramPressureCooldown()) {
         return false;
      }

      if (INITIALIZED.get() && state != null) {
         if (!isAvailable()) {
            return false;
         } else {
            VulkanInProcessManager.State local = state;
            if (local != null && !ensureCapacityForTask(local, task)) {
               return false;
            } else {
               return EXECUTOR instanceof ThreadPoolExecutor executor ? executor.getQueue().size() < 256 : true;
            }
         }
      } else if (!isInitRetryCoolingDown() && VulkanRuntime.isAvailable()) {
         queueAutomaticWarmup("task-submission");
         if (DEFERRED_RUNTIME_INIT_LOGGED.compareAndSet(false, true)) {
            String message = "Vulkan probe found a device and runtime warmup has been queued. Tasks will fall back to the CPU until the runtime is ready.";
            LOGGER.info(message);
            DeveloperOverlayManager.recordApiLog("[Vulkan] Runtime warmup queued automatically. Batches will fall back to the CPU until runtime is ready.");
         }

         return false;
      } else {
         return false;
      }
   }

   public static String deviceName() {
      VulkanInProcessManager.State local = state;
      if (local != null) {
         return local.deviceName;
      }

      VulkanRuntime.AvailabilitySnapshot snapshot = VulkanRuntime.snapshot();
      return !snapshot.devices().isEmpty() ? snapshot.devices().get(0).name() : "Unavailable";
   }

   public static void shutdown() {
      synchronized (INIT_MUTEX) {
         cleanupState(state);
         state = null;
         INITIALIZED.set(false);
         nextInitRetryMs = 0L;
         VRAM_PRESSURE_COOLDOWN_UNTIL_MS.set(0L);
         lastStatus = VulkanInProcessManager.RuntimeStatus.failed("Vulkan shutdown");
         VulkanRuntime.invalidate();
      }
   }

   public static void trimIdleResources(String reason, boolean aggressive) {
      VulkanInProcessManager.State local = state;
      if (local != null) {
         long before = local.memoryAllocator.reservedBytes();
         VulkanResidencyManager.TrimResult trimResult;
         synchronized (INIT_MUTEX) {
            if (state != local) {
               return;
            }

            VulkanResidencyManager.TrimLevel trimLevel = VulkanResidencyManager.trimLevel(aggressive);
            trimResult = trimIdleWorkspacePools(local, trimLevel).merge(local.memoryAllocator.trimFreeSlabs(trimLevel));
         }

         long after = local.memoryAllocator.reservedBytes();
         VulkanResidencyManager.noteTrim(trimResult);
         if (after < before) {
            LOGGER.info("Trimmed Vulkan idle resources (reason={}, aggressive={}, freed={} bytes)", new Object[]{reason, aggressive, before - after});
            DeveloperOverlayManager.recordApiLog("[Vulkan] Trimmed idle resources (" + reason + "), freed " + (before - after) / 1048576L + " MiB");
         }
      }
   }

   float[] executeVectorAdd(float[] a, float[] b) {
      Objects.requireNonNull(a, "a");
      Objects.requireNonNull(b, "b");
      if (a.length != b.length) {
         throw new IllegalArgumentException("Vector lengths must match");
      }

      VulkanInProcessManager.State local = this.requireState();
      VulkanInProcessManager.Program program = local.programs.get("vector_add");

      try (VulkanInProcessManager.WorkspaceLease lease = acquireWorkspace(
            local,
            program,
            "vector_add:" + a.length,
            VulkanInProcessManager.WorkloadProfile.BANDWIDTH,
            groupCount(a.length, 2048),
            1,
            1,
            2,
            new int[]{a.length},
            a.length * 4L,
            b.length * 4L,
            a.length * 4L
         )) {
         VulkanInProcessManager.DispatchWorkspace workspace = lease.workspace();
         writeFloatArray(workspace.buffers[0], a);
         writeFloatArray(workspace.buffers[1], b);
         dispatch(local, workspace);
         return readFloatArray(workspace.buffers[2], a.length);
      }
   }

   float[][] executeMatrixMultiply(float[][] a, float[][] b) {
      Objects.requireNonNull(a, "a");
      Objects.requireNonNull(b, "b");
      if (a.length != 0 && b.length != 0 && a[0].length == b.length) {
         int m = a.length;
         int p = a[0].length;
         int n = b[0].length;
         float[] flatA = flattenMatrix(a);
         float[] flatB = flattenMatrix(b);
         VulkanInProcessManager.State local = this.requireState();
         VulkanInProcessManager.Program program = local.programs.get("matrix_multiply");

         try (VulkanInProcessManager.WorkspaceLease lease = acquireWorkspace(
               local,
               program,
               "matrix_multiply:" + m + ":" + n + ":" + p,
               VulkanInProcessManager.WorkloadProfile.COMPUTE_DENSE,
               groupCount(n, 16),
               groupCount(m, 16),
               1,
               2,
               new int[]{m, n, p},
               flatA.length * 4L,
               flatB.length * 4L,
               (long)m * n * 4L
            )) {
            VulkanInProcessManager.DispatchWorkspace workspace = lease.workspace();
            writeFloatArray(workspace.buffers[0], flatA);
            writeFloatArray(workspace.buffers[1], flatB);
            dispatch(local, workspace);
            return reconstructMatrix(readFloatArray(workspace.buffers[2], m * n), m, n);
         }
      } else {
         throw new IllegalArgumentException("Invalid matrix dimensions for multiplication");
      }
   }

   double executeMonteCarloPi(int samples) {
      if (samples <= 0) {
         throw new IllegalArgumentException("Samples must be positive");
      }

      VulkanInProcessManager.State local = this.requireState();
      VulkanInProcessManager.Program program = local.programs.get("monte_carlo_pi");

      try (VulkanInProcessManager.WorkspaceLease lease = acquireWorkspace(
            local,
            program,
            "monte_carlo_pi:" + samples,
            VulkanInProcessManager.WorkloadProfile.REDUCTION,
            groupCount(samples, 8192),
            1,
            1,
            0,
            new int[]{samples},
            4L
         )) {
         VulkanInProcessManager.DispatchWorkspace workspace = lease.workspace();
         writeInt(workspace.buffers[0], 0);
         dispatch(local, workspace);
         int hits = readInt(workspace.buffers[0]);
         return 4.0 * hits / samples;
      }
   }

   float[] executeTerrainGeneration(float[] inputCoords) {
      Objects.requireNonNull(inputCoords, "inputCoords");
      if (inputCoords.length == 0) {
         return new float[0];
      }

      if (isLegacyTerrainGenerationInput(inputCoords)) {
         return this.executeLegacyTerrainGeneration(inputCoords);
      }

      if (inputCoords.length % 3 != 0) {
         throw new IllegalArgumentException("Terrain generation input must be packed xyz triples or legacy 25-float LC2H region blocks");
      }

      int sampleCount = inputCoords.length / 3;
      VulkanInProcessManager.State local = this.requireState();
      VulkanInProcessManager.Program program = local.programs.get("terrain_generation");

      try (VulkanInProcessManager.WorkspaceLease lease = acquireWorkspace(
            local,
            program,
            "terrain_generation:" + sampleCount,
            VulkanInProcessManager.WorkloadProfile.COMPUTE_DENSE,
            groupCount(sampleCount, 256),
            1,
            1,
            1,
            new int[]{sampleCount},
            inputCoords.length * 4L,
            sampleCount * 4L * 4L
         )) {
         VulkanInProcessManager.DispatchWorkspace workspace = lease.workspace();
         writeFloatArray(workspace.buffers[0], inputCoords);
         dispatch(local, workspace);
         return readFloatArray(workspace.buffers[1], sampleCount * 4);
      }
   }

   private float[] executeLegacyTerrainGeneration(float[] inputCoords) {
      int sampleCount = inputCoords.length;
      VulkanInProcessManager.State local = this.requireState();
      VulkanInProcessManager.Program program = local.programs.get("terrain_generation_legacy");

      try (VulkanInProcessManager.WorkspaceLease lease = acquireWorkspace(
            local,
            program,
            "terrain_generation_legacy:" + sampleCount,
            VulkanInProcessManager.WorkloadProfile.COMPUTE_DENSE,
            groupCount(sampleCount, 256),
            1,
            1,
            1,
            new int[]{sampleCount},
            inputCoords.length * 4L,
            sampleCount * 4L * 4L
         )) {
         VulkanInProcessManager.DispatchWorkspace workspace = lease.workspace();
         writeFloatArray(workspace.buffers[0], inputCoords);
         dispatch(local, workspace);
         return readFloatArray(workspace.buffers[1], sampleCount * 4);
      }
   }

   private static boolean isLegacyTerrainGenerationInput(float[] inputCoords) {
      return inputCoords.length % 25 == 0;
   }

   private VulkanInProcessManager.State requireState() {
      VulkanInProcessManager.State local = state;
      if (local == null && !ensureInitialised()) {
         throw new IllegalStateException(runtimeStatus().failureReason());
      } else {
         return state;
      }
   }

   private static VulkanInProcessManager.State createState(int apiVersion) {
      LwjglRuntimeTuning.ensureConfigured();
      LwjglRuntimeTuning.ensureThreadLocalStack();
      VkInstance instance = createInstance(apiVersion);
      MemoryStack stack = LwjglRuntimeTuning.pushMemoryStack();

      VulkanInProcessManager.State state;
      try {
         VulkanInProcessManager.PhysicalSelection selection = pickPhysicalDevice(instance);
         VkPhysicalDevice physicalDevice = new VkPhysicalDevice(selection.physicalDeviceHandle(), instance);
         VulkanInProcessManager.FloatControlSummary floatControls = queryFloatControls(physicalDevice, apiVersion, stack);
         LOGGER.info("[Vulkan] Float controls: {}", floatControls.summary());
         if (REQUIRE_DETERMINISTIC_FLOAT32 && !floatControls.deterministicFloat32()) {
            throw new IllegalStateException(
               "Vulkan device does not expose strict float32 controls required for deterministic compute: "
                  + floatControls.summary()
                  + ". Set -Dquantified.vulkan.requireDeterministicFloat32=false to allow faster-but-less-strict GPU math."
            );
         }

         boolean timelineSemaphoreSupported = Boolean.parseBoolean(System.getProperty("quantified.vulkan.timelineSemaphores", "true"))
            && supportsTimelineSemaphores(physicalDevice, apiVersion, stack);
         FloatBuffer priorities = stack.floats(1.0F);
         Buffer queueInfo = VkDeviceQueueCreateInfo.calloc(1, stack).sType(2).queueFamilyIndex(selection.computeQueueFamily).pQueuePriorities(priorities);
         VkDeviceCreateInfo deviceInfo = VkDeviceCreateInfo.calloc(stack).sType(3).pQueueCreateInfos(queueInfo);
         VkPhysicalDeviceVulkan12Features enabledVulkan12Features = null;
         if (timelineSemaphoreSupported) {
            enabledVulkan12Features = VkPhysicalDeviceVulkan12Features.calloc(stack).sType(51).timelineSemaphore(true);
            deviceInfo.pNext(enabledVulkan12Features.address());
         }

         PointerBuffer devicePtr = stack.mallocPointer(1);
         checkVk(VK10.vkCreateDevice(physicalDevice, deviceInfo, null, devicePtr), "vkCreateDevice");
         VkDevice device = new VkDevice(devicePtr.get(0), physicalDevice, deviceInfo, apiVersion);
         PointerBuffer queuePtr = stack.mallocPointer(1);
         VK10.vkGetDeviceQueue(device, selection.computeQueueFamily, 0, queuePtr);
         VkQueue queue = new VkQueue(queuePtr.get(0), device);
         LongBuffer poolPtr = stack.mallocLong(1);
         VkCommandPoolCreateInfo poolInfo = VkCommandPoolCreateInfo.calloc(stack).sType(39).queueFamilyIndex(selection.computeQueueFamily).flags(2);
         checkVk(VK10.vkCreateCommandPool(device, poolInfo, null, poolPtr), "vkCreateCommandPool");
         VulkanInProcessManager.State created = new VulkanInProcessManager.State(
            instance,
            physicalDevice,
            device,
            queue,
            poolPtr.get(0),
            selection.deviceName,
            selection.localMemoryBytes,
            selection.deviceType == 2,
            new VulkanInProcessManager.VulkanMemoryAllocator(device),
            timelineSemaphoreSupported ? createTimelineSemaphore(device, stack) : 0L
         );
         created.programs.put("vector_add", createProgram(created, "vector_add", "/quantified/shaders/vulkan/vector_add.comp.spv", 3, 4));
         created.programs.put("matrix_multiply", createProgram(created, "matrix_multiply", "/quantified/shaders/vulkan/matrix_multiply.comp.spv", 3, 12));
         created.programs.put("monte_carlo_pi", createProgram(created, "monte_carlo_pi", "/quantified/shaders/vulkan/monte_carlo_pi.comp.spv", 1, 4));
         created.programs
            .put("terrain_generation", createProgram(created, "terrain_generation", "/quantified/shaders/vulkan/terrain_generation.comp.spv", 2, 4));
         created.programs
            .put(
               "terrain_generation_legacy",
               createProgram(created, "terrain_generation_legacy", "/quantified/shaders/vulkan/terrain_generation_legacy.comp.spv", 2, 4)
            );
         state = created;
         if (stack == null) {
            return state;
         }
      } catch (Throwable var22) {
         Throwable throwable = var22;

         try {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable throwable2) {
                  throwable.addSuppressed(throwable2);
               }
            }

            throw throwable;
         } catch (Throwable throwable3) {
            try {
               VK10.vkDestroyInstance(instance, null);
            } catch (Throwable var19) {
            }

            throw throwable3;
         }
      }

      stack.close();
      return state;
   }

   private static VulkanInProcessManager.PhysicalSelection pickPhysicalDevice(VkInstance instance) {
      List<VulkanInProcessManager.PhysicalSelection> selections = enumeratePhysicalDevices(instance);
      if (selections.isEmpty()) {
         throw new IllegalStateException("No Vulkan device with a compute queue found");
      }

      String preferred = PREFERRED_DEVICE.get();
      if (preferred != null && !preferred.isBlank()) {
         for (VulkanInProcessManager.PhysicalSelection selection : selections) {
            if (matchesDevicePreference(selection, preferred)) {
               return selection;
            }
         }

         throw new IllegalStateException("Preferred Vulkan device not found: " + preferred);
      } else {
         return autoSelectCandidates(selections)
            .stream()
            .max((left, right) -> Double.compare(left.score(), right.score()))
            .orElseThrow(() -> new IllegalStateException("No Vulkan device with a compute queue found"));
      }
   }

   private static boolean supportsTimelineSemaphores(VkPhysicalDevice physicalDevice, int apiVersion, MemoryStack stack) {
      if (compareApiVersion(apiVersion, 1, 2, 0) < 0) {
         return false;
      }

      VkPhysicalDeviceVulkan12Features features12 = VkPhysicalDeviceVulkan12Features.calloc(stack).sType(51);
      VkPhysicalDeviceFeatures2 features2 = VkPhysicalDeviceFeatures2.calloc(stack).sType(1000059000).pNext(features12.address());
      VK11.vkGetPhysicalDeviceFeatures2(physicalDevice, features2);
      return features12.timelineSemaphore();
   }

   private static long createTimelineSemaphore(VkDevice device, MemoryStack stack) {
      VkSemaphoreTypeCreateInfo typeInfo = VkSemaphoreTypeCreateInfo.calloc(stack).sType(1000207002).semaphoreType(1).initialValue(0L);
      VkSemaphoreCreateInfo semaphoreInfo = VkSemaphoreCreateInfo.calloc(stack).sType(9).pNext(typeInfo.address());
      LongBuffer semaphorePtr = stack.mallocLong(1);
      checkVk(VK10.vkCreateSemaphore(device, semaphoreInfo, null, semaphorePtr), "vkCreateSemaphore");
      return semaphorePtr.get(0);
   }

   private static List<VulkanInProcessManager.PhysicalSelection> enumeratePhysicalDevices(VkInstance instance) {
      MemoryStack stack = MemoryStack.stackPush();

      ArrayList<VulkanInProcessManager.PhysicalSelection> selections;
      label55: {
         List var29;
         try {
            IntBuffer deviceCount = stack.ints(0);
            checkVk(VK10.vkEnumeratePhysicalDevices(instance, deviceCount, null), "vkEnumeratePhysicalDevices");
            if (deviceCount.get(0) <= 0) {
               List<VulkanInProcessManager.PhysicalSelection> list = List.of();
               selections = list;
               break label55;
            }

            PointerBuffer devices = stack.mallocPointer(deviceCount.get(0));
            checkVk(VK10.vkEnumeratePhysicalDevices(instance, deviceCount, devices), "vkEnumeratePhysicalDevices");
            selections = new ArrayList<>(devices.capacity());

            for (int i = 0; i < devices.capacity(); i++) {
               long physicalDeviceHandle = devices.get(i);
               VkPhysicalDevice physicalDevice = new VkPhysicalDevice(physicalDeviceHandle, instance);
               int computeQueueFamily = findComputeQueueFamily(physicalDevice, stack);
               if (computeQueueFamily >= 0) {
                  VkPhysicalDeviceProperties properties = VkPhysicalDeviceProperties.calloc(stack);
                  VK10.vkGetPhysicalDeviceProperties(physicalDevice, properties);
                  String rawDeviceName = properties.deviceNameString();
                  int deviceType = properties.deviceType();
                  int vendorId = properties.vendorID();
                  String vendorName = vendorName(vendorId, rawDeviceName);
                  long localMemoryBytes = queryDeviceLocalMemory(physicalDevice, stack);
                  int maxComputeInvocations = properties.limits().maxComputeWorkGroupInvocations();
                  int maxComputeSharedMemoryBytes = properties.limits().maxComputeSharedMemorySize();
                  boolean softwareAdapter = isSoftwareAdapter(rawDeviceName, vendorName, deviceType);
                  String deviceName = sanitizeDeviceName(rawDeviceName);
                  double score = scoreDevice(deviceType, vendorName, localMemoryBytes, maxComputeInvocations, maxComputeSharedMemoryBytes, softwareAdapter);
                  String deviceId = buildDeviceId(vendorName, deviceName);
                  selections.add(
                     new VulkanInProcessManager.PhysicalSelection(
                        physicalDeviceHandle, computeQueueFamily, deviceName, vendorName, deviceId, deviceType, localMemoryBytes, softwareAdapter, score
                     )
                  );
               }
            }

            List<VulkanInProcessManager.PhysicalSelection> list = dedupeSelections(selections);
            var29 = list;
         } catch (Throwable var25) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var24) {
                  var25.addSuppressed(var24);
               }
            }

            throw var25;
         }

         if (stack != null) {
            stack.close();
         }

         return var29;
      }

      if (stack != null) {
         stack.close();
      }

      return selections;
   }

   private static int findComputeQueueFamily(VkPhysicalDevice device, MemoryStack stack) {
      IntBuffer count = stack.ints(0);
      VK10.vkGetPhysicalDeviceQueueFamilyProperties(device, count, null);
      if (count.get(0) <= 0) {
         return -1;
      }

      org.lwjgl.vulkan.VkQueueFamilyProperties.Buffer families = VkQueueFamilyProperties.calloc(count.get(0), stack);
      VK10.vkGetPhysicalDeviceQueueFamilyProperties(device, count, families);

      for (int i = 0; i < families.capacity(); i++) {
         if ((((VkQueueFamilyProperties)families.get(i)).queueFlags() & 2) != 0) {
            return i;
         }
      }

      return -1;
   }

   private static long queryDeviceLocalMemory(VkPhysicalDevice physicalDevice, MemoryStack stack) {
      VkPhysicalDeviceMemoryProperties properties = VkPhysicalDeviceMemoryProperties.calloc(stack);
      VK10.vkGetPhysicalDeviceMemoryProperties(physicalDevice, properties);
      long bytes = 0L;

      for (int i = 0; i < properties.memoryHeapCount(); i++) {
         if ((properties.memoryHeaps(i).flags() & 1) != 0) {
            bytes += properties.memoryHeaps(i).size();
         }
      }

      return bytes;
   }

   private static VulkanInProcessManager.FloatControlSummary queryFloatControls(VkPhysicalDevice physicalDevice, int apiVersion, MemoryStack stack) {
      if (apiVersion < VK12.VK_API_VERSION_1_2) {
         return VulkanInProcessManager.FloatControlSummary.unavailable("Vulkan API < 1.2");
      }

      VkPhysicalDeviceFloatControlsProperties floatControls = VkPhysicalDeviceFloatControlsProperties.calloc(stack).sType(1000197000);
      VkPhysicalDeviceProperties2 properties2 = VkPhysicalDeviceProperties2.calloc(stack).sType(1000059001).pNext(floatControls.address());
      VK11.vkGetPhysicalDeviceProperties2(physicalDevice, properties2);
      return new VulkanInProcessManager.FloatControlSummary(
         true,
         floatControls.shaderRoundingModeRTEFloat32(),
         floatControls.shaderSignedZeroInfNanPreserveFloat32(),
         floatControls.shaderDenormPreserveFloat32(),
         floatControls.shaderDenormFlushToZeroFloat32(),
         floatControls.denormBehaviorIndependence(),
         floatControls.roundingModeIndependence(),
         null
      );
   }

   private static VkInstance createInstance(int apiVersion) {
      LwjglRuntimeTuning.ensureConfigured();
      LwjglRuntimeTuning.ensureThreadLocalStack();
      return VulkanLoaderIsolation.runWithImplicitLayersDisabled(
         LOGGER,
         "Vulkan instance creation",
         () -> {
            VkApplicationInfo appInfo = null;
            VkInstanceCreateInfo instanceInfo = null;
            ByteBuffer applicationName = null;
            ByteBuffer engineName = null;
            PointerBuffer instancePtr = null;

            VkInstance vkInstance;
            label75: {
               try {
                  applicationName = MemoryUtil.memUTF8("Quantified");
                  engineName = MemoryUtil.memUTF8("QuantifiedVulkan");
                  appInfo = VkApplicationInfo.calloc()
                     .sType(0)
                     .pApplicationName(applicationName)
                     .applicationVersion(VK10.VK_MAKE_VERSION(1, 0, 0))
                     .pEngineName(engineName)
                     .engineVersion(VK10.VK_MAKE_VERSION(1, 0, 0))
                     .apiVersion(apiVersion);
                  instanceInfo = VkInstanceCreateInfo.calloc().sType(1).pApplicationInfo(appInfo);
                  instancePtr = MemoryUtil.memAllocPointer(1);
                  checkVk(VK10.vkCreateInstance(instanceInfo, null, instancePtr), "vkCreateInstance");
                  MemoryStack ignored = LwjglRuntimeTuning.pushMemoryStack();

                  try {
                     vkInstance = new VkInstance(instancePtr.get(0), instanceInfo);
                  } catch (Throwable var11) {
                     if (ignored != null) {
                        try {
                           ignored.close();
                        } catch (Throwable var10) {
                           var11.addSuppressed(var10);
                        }
                     }

                     throw var11;
                  }

                  if (ignored != null) {
                     ignored.close();
                  }

                  if (instancePtr == null) {
                     break label75;
                  }
               } catch (Throwable throwable) {
                  if (instancePtr != null) {
                     MemoryUtil.memFree(instancePtr);
                  }

                  if (instanceInfo != null) {
                     instanceInfo.free();
                  }

                  if (appInfo != null) {
                     appInfo.free();
                  }

                  if (engineName != null) {
                     MemoryUtil.memFree(engineName);
                  }

                  if (applicationName != null) {
                     MemoryUtil.memFree(applicationName);
                  }

                  throw throwable;
               }

               MemoryUtil.memFree(instancePtr);
            }

            if (instanceInfo != null) {
               instanceInfo.free();
            }

            if (appInfo != null) {
               appInfo.free();
            }

            if (engineName != null) {
               MemoryUtil.memFree(engineName);
            }

            if (applicationName != null) {
               MemoryUtil.memFree(applicationName);
            }

            return vkInstance;
         }
      );
   }

   private static boolean isInitRetryCoolingDown() {
      long blockedUntil = nextInitRetryMs;
      if (blockedUntil <= 0L) {
         return false;
      } else if (System.currentTimeMillis() >= blockedUntil) {
         nextInitRetryMs = 0L;
         return false;
      } else {
         return true;
      }
   }

   private static int preferredApiVersion(VulkanRuntime.AvailabilitySnapshot runtime) {
      if (runtime.selectedApiVersion() != 0) {
         return runtime.selectedApiVersion();
      } else if (compareApiVersion(runtime.maxApiVersion(), 1, 3, 0) >= 0) {
         return VK10.VK_MAKE_VERSION(1, 3, 0);
      } else {
         return compareApiVersion(runtime.maxApiVersion(), 1, 2, 0) >= 0 ? VK10.VK_MAKE_VERSION(1, 2, 0) : 0;
      }
   }

   private static int compareApiVersion(int apiVersion, int major, int minor, int patch) {
      return Integer.compareUnsigned(apiVersion, VK10.VK_MAKE_VERSION(major, minor, patch));
   }

   private static String normalizeDevicePreference(String preferredDevice) {
      if (preferredDevice == null) {
         return null;
      }

      String trimmed = preferredDevice.trim();
      return trimmed.isEmpty() ? null : trimmed;
   }

   private static boolean matchesDevicePreference(VulkanInProcessManager.PhysicalSelection selection, String preference) {
      String normalizedPreference = normalizeDeviceKey(preference);
      return normalizeDeviceKey(selection.deviceName()).equals(normalizedPreference)
         || normalizeDeviceKey(selection.vendorName() + " " + selection.deviceName()).equals(normalizedPreference)
         || normalizeDeviceKey(selection.id()).equals(normalizedPreference)
         || normalizeDeviceKey(selection.deviceName()).contains(normalizedPreference)
         || normalizeDeviceKey(selection.vendorName() + " " + selection.deviceName()).contains(normalizedPreference);
   }

   private static String normalizeDeviceKey(String value) {
      return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "");
   }

   private static String buildDeviceId(String vendorName, String deviceName) {
      String combined = ((vendorName != null ? vendorName : "") + "-" + (deviceName != null ? deviceName : "")).trim();
      String normalized = normalizeDeviceKey(combined);
      return normalized.isBlank() ? "unknown-vulkan-device" : normalized;
   }

   private static String sanitizeDeviceName(String deviceName) {
      if (deviceName == null) {
         return "Unknown Vulkan Device";
      }

      String sanitized = deviceName.replaceAll("(?i)\\bDirect3D12\\b", "")
         .replaceAll("(?i)\\bD3D12\\b", "")
         .replaceAll("(?i)\\bDX12\\b", "")
         .replaceAll("\\s+", " ")
         .trim();
      return sanitized.isEmpty() ? deviceName.trim() : sanitized;
   }

   private static List<VulkanInProcessManager.PhysicalSelection> autoSelectCandidates(List<VulkanInProcessManager.PhysicalSelection> selections) {
      List<VulkanInProcessManager.PhysicalSelection> discrete = selections.stream()
         .filter(selection -> !selection.softwareAdapter())
         .filter(selection -> selection.deviceType() == 2)
         .toList();
      return discrete.isEmpty() ? selections : discrete;
   }

   private static List<VulkanInProcessManager.PhysicalSelection> dedupeSelections(List<VulkanInProcessManager.PhysicalSelection> selections) {
      LinkedHashMap<String, VulkanInProcessManager.PhysicalSelection> unique = new LinkedHashMap<>();

      for (VulkanInProcessManager.PhysicalSelection selection : selections) {
         String key = normalizeDeviceKey(selection.deviceName());
         VulkanInProcessManager.PhysicalSelection existing = unique.get(key);
         if (existing == null || preferSelection(selection, existing)) {
            unique.put(key, selection);
         }
      }

      return new ArrayList<>(unique.values());
   }

   private static List<VulkanInProcessManager.VulkanDeviceInfo> dedupeDeviceInfos(List<VulkanInProcessManager.VulkanDeviceInfo> devices) {
      LinkedHashMap<String, VulkanInProcessManager.VulkanDeviceInfo> unique = new LinkedHashMap<>();

      for (VulkanInProcessManager.VulkanDeviceInfo device : devices) {
         String key = normalizeDeviceKey(device.name());
         VulkanInProcessManager.VulkanDeviceInfo existing = unique.get(key);
         if (existing == null || preferDeviceInfo(device, existing)) {
            unique.put(key, device);
         }
      }

      return new ArrayList<>(unique.values());
   }

   private static boolean preferSelection(VulkanInProcessManager.PhysicalSelection selection, VulkanInProcessManager.PhysicalSelection existing) {
      if (selection.softwareAdapter() != existing.softwareAdapter()) {
         return !selection.softwareAdapter();
      } else if (selection.deviceType() != existing.deviceType()) {
         return deviceTypeRank(selection.deviceType()) > deviceTypeRank(existing.deviceType());
      } else {
         return selection.localMemoryBytes() != existing.localMemoryBytes()
            ? selection.localMemoryBytes() > existing.localMemoryBytes()
            : selection.score() > existing.score();
      }
   }

   private static boolean preferDeviceInfo(VulkanInProcessManager.VulkanDeviceInfo device, VulkanInProcessManager.VulkanDeviceInfo existing) {
      if (device.softwareAdapter() != existing.softwareAdapter()) {
         return !device.softwareAdapter();
      } else if (device.deviceType() != existing.deviceType()) {
         return deviceTypeRank(device.deviceType()) > deviceTypeRank(existing.deviceType());
      } else {
         return device.localMemoryBytes() != existing.localMemoryBytes()
            ? device.localMemoryBytes() > existing.localMemoryBytes()
            : device.id().compareTo(existing.id()) > 0;
      }
   }

   private static int deviceTypeRank(int deviceType) {
      return switch (deviceType) {
         case 1 -> 3;
         case 2 -> 4;
         case 3 -> 2;
         default -> 1;
      };
   }

   private static String vendorName(int vendorId, String deviceName) {
      return switch (vendorId) {
         case 4098, 4130 -> "AMD";
         case 4318 -> "NVIDIA";
         case 5140 -> "Microsoft";
         case 32902 -> "Intel";
         default -> inferVendorFromName(deviceName);
      };
   }

   private static String inferVendorFromName(String deviceName) {
      String lower = deviceName != null ? deviceName.toLowerCase(Locale.ROOT) : "";
      if (lower.contains("nvidia") || lower.contains("geforce") || lower.contains("quadro")) {
         return "NVIDIA";
      } else if (lower.contains("radeon") || lower.contains("amd")) {
         return "AMD";
      } else if (lower.contains("intel") || lower.contains("iris")) {
         return "Intel";
      } else {
         return lower.contains("microsoft") ? "Microsoft" : "Unknown";
      }
   }

   private static boolean isSoftwareAdapter(String deviceName, String vendorName, int deviceType) {
      String lowerName = deviceName != null ? deviceName.toLowerCase(Locale.ROOT) : "";
      String lowerVendor = vendorName != null ? vendorName.toLowerCase(Locale.ROOT) : "";
      return deviceType == 4
         || lowerVendor.contains("microsoft")
         || lowerName.contains("microsoft basic render")
         || lowerName.contains("direct3d12")
         || lowerName.contains("swiftshader")
         || lowerName.contains("llvmpipe")
         || lowerName.contains("lavapipe")
         || lowerName.contains("dozen")
         || lowerName.contains("d3d12");
   }

   private static double scoreDevice(
      int deviceType, String vendorName, long localMemoryBytes, int maxComputeInvocations, int maxComputeSharedMemoryBytes, boolean softwareAdapter
   ) {
      if (softwareAdapter) {
         return -1.0E15 + localMemoryBytes;
      }

      double typeScore = switch (deviceType) {
         case 1 -> 1.0E14;
         case 2 -> 1.0E15;
         case 3 -> 1.0E13;
         default -> 1.0E12;
      };
      double vendorScore = isDedicatedGpuVendor(vendorName) ? 1.0E13 : 0.0;
      double computeScore = Math.max(0, maxComputeInvocations) * 1.0E9 + Math.max(0, maxComputeSharedMemoryBytes) * 1000000.0;
      return typeScore + vendorScore + computeScore + localMemoryBytes;
   }

   private static boolean isDedicatedGpuVendor(String vendorName) {
      String vendor = vendorName != null ? vendorName.toLowerCase(Locale.ROOT) : "";
      return vendor.contains("nvidia") || vendor.contains("amd");
   }

   private static String describeThrowable(Throwable throwable) {
      if (throwable == null) {
         return "Unknown Vulkan failure";
      } else {
         String message = throwable.getMessage();
         if (message != null && !message.isBlank()) {
            return message.toLowerCase().contains("out of stack space")
               ? message + " | Increase quantified.gpuThreadStackKb if a third-party driver still needs more stack"
               : message;
         } else {
            return throwable.getClass().getSimpleName();
         }
      }
   }

   private static VulkanInProcessManager.Program createProgram(
      VulkanInProcessManager.State state, String name, String resourcePath, int storageBufferCount, int pushConstantBytes
   ) {
      ByteBuffer spirv = loadShaderBinary(name, resourcePath);

      try {
         return createProgramFromBuffer(state, name, spirv, storageBufferCount, pushConstantBytes);
      } finally {
         MemoryUtil.memFree(spirv);
      }
   }

   private static VulkanInProcessManager.Program createProgramFromBytes(
      VulkanInProcessManager.State state, String name, byte[] spirv, int storageBufferCount, int pushConstantBytes
   ) {
      ByteBuffer buffer = MemoryUtil.memAlloc(spirv.length);

      try {
         buffer.put(spirv).flip();
         return createProgramFromBuffer(state, name, buffer, storageBufferCount, pushConstantBytes);
      } finally {
         MemoryUtil.memFree(buffer);
      }
   }

   private static VulkanInProcessManager.Program createProgramFromBuffer(
      VulkanInProcessManager.State state, String name, ByteBuffer spirv, int storageBufferCount, int pushConstantBytes
   ) {
      long shaderModule = 0L;
      long descriptorSetLayout = 0L;
      long pipelineLayout = 0L;
      long pipeline = 0L;

      try {
         MemoryStack stack = LwjglRuntimeTuning.pushMemoryStack();

         VulkanInProcessManager.Program var22;
         try {
            LongBuffer handlePtr = stack.mallocLong(1);
            VkShaderModuleCreateInfo shaderInfo = VkShaderModuleCreateInfo.calloc(stack).sType(16).pCode(spirv);
            checkVk(VK10.vkCreateShaderModule(state.device, shaderInfo, null, handlePtr), "vkCreateShaderModule:" + name);
            shaderModule = handlePtr.get(0);
            org.lwjgl.vulkan.VkDescriptorSetLayoutBinding.Buffer bindings = VkDescriptorSetLayoutBinding.calloc(storageBufferCount, stack);

            for (int i = 0; i < storageBufferCount; i++) {
               ((VkDescriptorSetLayoutBinding)bindings.get(i)).binding(i).descriptorType(7).descriptorCount(1).stageFlags(32);
            }

            VkDescriptorSetLayoutCreateInfo descriptorLayoutInfo = VkDescriptorSetLayoutCreateInfo.calloc(stack).sType(32).pBindings(bindings);
            checkVk(VK10.vkCreateDescriptorSetLayout(state.device, descriptorLayoutInfo, null, handlePtr), "vkCreateDescriptorSetLayout:" + name);
            descriptorSetLayout = handlePtr.get(0);
            VkPipelineLayoutCreateInfo pipelineLayoutInfo = VkPipelineLayoutCreateInfo.calloc(stack).sType(30).pSetLayouts(stack.longs(descriptorSetLayout));
            if (pushConstantBytes > 0) {
               org.lwjgl.vulkan.VkPushConstantRange.Buffer pushRanges = VkPushConstantRange.calloc(1, stack).stageFlags(32).offset(0).size(pushConstantBytes);
               pipelineLayoutInfo.pPushConstantRanges(pushRanges);
            }

            checkVk(VK10.vkCreatePipelineLayout(state.device, pipelineLayoutInfo, null, handlePtr), "vkCreatePipelineLayout:" + name);
            pipelineLayout = handlePtr.get(0);
            VkPipelineShaderStageCreateInfo stageInfo = VkPipelineShaderStageCreateInfo.calloc(stack)
               .sType(18)
               .stage(32)
               .module(shaderModule)
               .pName(stack.UTF8("main"));
            org.lwjgl.vulkan.VkComputePipelineCreateInfo.Buffer pipelineInfos = VkComputePipelineCreateInfo.calloc(1, stack);
            ((VkComputePipelineCreateInfo)pipelineInfos.get(0)).sType(28).stage(stageInfo).layout(pipelineLayout);
            checkVk(VK10.vkCreateComputePipelines(state.device, 0L, pipelineInfos, null, handlePtr), "vkCreateComputePipelines:" + name);
            pipeline = handlePtr.get(0);
            VulkanInProcessManager.Program program = new VulkanInProcessManager.Program(
               name, pipeline, pipelineLayout, descriptorSetLayout, storageBufferCount, pushConstantBytes
            );
            VK10.vkDestroyShaderModule(state.device, shaderModule, null);
            shaderModule = 0L;
            var22 = program;
         } catch (Throwable var24) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var23) {
                  var24.addSuppressed(var23);
               }
            }

            throw var24;
         }

         if (stack != null) {
            stack.close();
         }

         return var22;
      } catch (Throwable throwable) {
         if (pipeline != 0L) {
            VK10.vkDestroyPipeline(state.device, pipeline, null);
         }

         if (pipelineLayout != 0L) {
            VK10.vkDestroyPipelineLayout(state.device, pipelineLayout, null);
         }

         if (descriptorSetLayout != 0L) {
            VK10.vkDestroyDescriptorSetLayout(state.device, descriptorSetLayout, null);
         }

         if (shaderModule != 0L) {
            VK10.vkDestroyShaderModule(state.device, shaderModule, null);
         }

         throw throwable;
      }
   }

   private static VulkanInProcessManager.WorkspaceLease acquireWorkspace(
      VulkanInProcessManager.State state,
      VulkanInProcessManager.Program program,
      String workspaceKey,
      VulkanInProcessManager.WorkloadProfile workloadProfile,
      int groupCountX,
      int groupCountY,
      int groupCountZ,
      int inputBufferCount,
      int[] pushConstants,
      long... bufferSizes
   ) {
      VulkanInProcessManager.DispatchWorkspacePool pool;
      synchronized (state.workspaceMutex) {
         pool = state.workspaces.get(workspaceKey);
         if (pool == null || pool.isClosed()) {
            pool = createWorkspacePool(state, program, workloadProfile, groupCountX, groupCountY, groupCountZ, inputBufferCount, pushConstants, bufferSizes);
            state.workspaces.put(workspaceKey, pool);
         }
      }

      return new VulkanInProcessManager.WorkspaceLease(pool, pool.borrow());
   }

   float[] executeSpirv(
      String programKey,
      byte[] spirv,
      int storageBufferCount,
      int pushConstantBytes,
      float[][] inputBuffers,
      int outputFloatCount,
      int[] pushConstants,
      int groupCountX,
      int groupCountY,
      int groupCountZ
   ) {
      Objects.requireNonNull(programKey, "programKey");
      Objects.requireNonNull(spirv, "spirv");
      Objects.requireNonNull(inputBuffers, "inputBuffers");
      Objects.requireNonNull(pushConstants, "pushConstants");
      if (programKey.isBlank()) {
         throw new IllegalArgumentException("programKey must not be blank");
      }

      if (spirv.length < 4
         || spirv.length > 16777216
         || (spirv.length & 3) != 0
         || (spirv[0] & 255) != 3
         || (spirv[1] & 255) != 2
         || (spirv[2] & 255) != 35
         || (spirv[3] & 255) != 7) {
         throw new IllegalArgumentException("spirv must contain a valid little-endian SPIR-V module");
      }

      if (storageBufferCount < 1 || storageBufferCount > 32 || storageBufferCount != inputBuffers.length + 1) {
         throw new IllegalArgumentException("storageBufferCount must equal inputBuffers.length + 1 and be between 1 and 32");
      }

      if (pushConstantBytes < 0 || pushConstantBytes > 128 || (pushConstantBytes & 3) != 0 || pushConstantBytes != pushConstants.length * 4) {
         throw new IllegalArgumentException("pushConstantBytes must match pushConstants and be 4-byte aligned");
      }

      if (outputFloatCount > 0 && groupCountX > 0 && groupCountY > 0 && groupCountZ > 0) {
         long[] bufferSizes = new long[storageBufferCount];
         long totalBytes = outputFloatCount * 4L;

         for (int i = 0; i < inputBuffers.length; i++) {
            float[] input = Objects.requireNonNull(inputBuffers[i], "inputBuffers[" + i + "]");
            if (input.length == 0) {
               throw new IllegalArgumentException("input buffers must not be empty");
            }

            bufferSizes[i] = input.length * 4L;
            totalBytes = Math.addExact(totalBytes, bufferSizes[i]);
         }

         bufferSizes[storageBufferCount - 1] = outputFloatCount * 4L;
         if (totalBytes > 536870912L) {
            throw new IllegalArgumentException("custom dispatch buffer footprint exceeds the 512 MiB safety limit");
         }

         VulkanInProcessManager.State local = this.requireState();
         String digest = sha256Hex(spirv);
         String internalProgramKey = "custom:" + programKey + ":" + digest + ":" + storageBufferCount + ":" + pushConstantBytes;
         VulkanInProcessManager.Program program;
         synchronized (local.workspaceMutex) {
            program = local.programs.get(internalProgramKey);
            if (program == null) {
               long customPrograms = local.programs.keySet().stream().filter(key -> key.startsWith("custom:")).count();
               if (customPrograms >= 64L) {
                  throw new IllegalStateException("custom SPIR-V program limit reached (64)");
               }

               program = createProgramFromBytes(local, internalProgramKey, spirv, storageBufferCount, pushConstantBytes);
               local.programs.put(internalProgramKey, program);
            }
         }

         StringBuilder workspaceKey = new StringBuilder(internalProgramKey)
            .append(':')
            .append(groupCountX)
            .append('x')
            .append(groupCountY)
            .append('x')
            .append(groupCountZ)
            .append(':')
            .append(outputFloatCount)
            .append(':')
            .append(Arrays.hashCode(pushConstants));

         for (float[] input : inputBuffers) {
            workspaceKey.append(':').append(input.length);
         }

         try (VulkanInProcessManager.WorkspaceLease lease = acquireWorkspace(
               local,
               program,
               workspaceKey.toString(),
               VulkanInProcessManager.WorkloadProfile.COMPUTE_DENSE,
               groupCountX,
               groupCountY,
               groupCountZ,
               inputBuffers.length,
               pushConstants,
               bufferSizes
            )) {
            VulkanInProcessManager.DispatchWorkspace workspace = lease.workspace();

            for (int i = 0; i < inputBuffers.length; i++) {
               writeFloatArray(workspace.buffers[i], inputBuffers[i]);
            }

            dispatch(local, workspace);
            return readFloatArray(workspace.buffers[storageBufferCount - 1], outputFloatCount);
         }
      } else {
         throw new IllegalArgumentException("outputFloatCount and dispatch group counts must be positive");
      }
   }

   private static String sha256Hex(byte[] bytes) {
      try {
         byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
         StringBuilder hex = new StringBuilder(digest.length * 2);

         for (byte value : digest) {
            hex.append(Character.forDigit(value >>> 4 & 15, 16));
            hex.append(Character.forDigit(value & 15, 16));
         }

         return hex.toString();
      } catch (NoSuchAlgorithmException impossible) {
         throw new IllegalStateException("SHA-256 is unavailable", impossible);
      }
   }

   private static VulkanInProcessManager.DispatchWorkspacePool createWorkspacePool(
      VulkanInProcessManager.State state,
      VulkanInProcessManager.Program program,
      VulkanInProcessManager.WorkloadProfile workloadProfile,
      int groupCountX,
      int groupCountY,
      int groupCountZ,
      int inputBufferCount,
      int[] pushConstants,
      long... bufferSizes
   ) {
      VulkanInProcessManager.DispatchWorkspace[] workspaces = new VulkanInProcessManager.DispatchWorkspace[3];
      long workspaceBytes = 0L;

      for (long bufferSize : bufferSizes) {
         workspaceBytes += Math.max(0L, bufferSize);
      }

      try {
         for (int i = 0; i < workspaces.length; i++) {
            workspaces[i] = createWorkspace(
               state, program, workloadProfile, groupCountX, groupCountY, groupCountZ, inputBufferCount, pushConstants, bufferSizes
            );
         }

         return new VulkanInProcessManager.DispatchWorkspacePool(workspaces, workspaceBytes * workspaces.length);
      } catch (Throwable throwable) {
         for (VulkanInProcessManager.DispatchWorkspace workspace : workspaces) {
            destroyWorkspace(state, workspace);
         }

         throw throwable;
      }
   }

   private static VulkanInProcessManager.DispatchWorkspace createWorkspace(
      VulkanInProcessManager.State state,
      VulkanInProcessManager.Program program,
      VulkanInProcessManager.WorkloadProfile workloadProfile,
      int groupCountX,
      int groupCountY,
      int groupCountZ,
      int inputBufferCount,
      int[] pushConstants,
      long... bufferSizes
   ) {
      MemoryStack stack = MemoryStack.stackPush();

      VulkanInProcessManager.DispatchWorkspace var31;
      try {
         VulkanInProcessManager.AllocatedBuffer[] buffers = new VulkanInProcessManager.AllocatedBuffer[bufferSizes.length];

         for (int i = 0; i < bufferSizes.length; i++) {
            VulkanInProcessManager.BufferRole role = i < inputBufferCount ? VulkanInProcessManager.BufferRole.INPUT : VulkanInProcessManager.BufferRole.OUTPUT;
            buffers[i] = createStorageBuffer(state, workloadProfile, role, bufferSizes[i]);
         }

         LongBuffer descriptorPoolPtr = stack.mallocLong(1);
         org.lwjgl.vulkan.VkDescriptorPoolSize.Buffer poolSize = VkDescriptorPoolSize.calloc(1, stack).type(7).descriptorCount(program.storageBufferCount);
         VkDescriptorPoolCreateInfo poolInfo = VkDescriptorPoolCreateInfo.calloc(stack).sType(33).pPoolSizes(poolSize).maxSets(1);
         checkVk(VK10.vkCreateDescriptorPool(state.device, poolInfo, null, descriptorPoolPtr), "vkCreateDescriptorPool");
         long descriptorPool = descriptorPoolPtr.get(0);

         try {
            LongBuffer descriptorSetPtr = stack.mallocLong(1);
            VkDescriptorSetAllocateInfo descriptorAlloc = VkDescriptorSetAllocateInfo.calloc(stack)
               .sType(34)
               .descriptorPool(descriptorPool)
               .pSetLayouts(stack.longs(program.descriptorSetLayout));
            checkVk(VK10.vkAllocateDescriptorSets(state.device, descriptorAlloc, descriptorSetPtr), "vkAllocateDescriptorSets");
            long descriptorSet = descriptorSetPtr.get(0);
            org.lwjgl.vulkan.VkDescriptorBufferInfo.Buffer bufferInfos = VkDescriptorBufferInfo.calloc(buffers.length, stack);
            org.lwjgl.vulkan.VkWriteDescriptorSet.Buffer writes = VkWriteDescriptorSet.calloc(buffers.length, stack);

            for (int i = 0; i < buffers.length; i++) {
               ((VkDescriptorBufferInfo)bufferInfos.get(i)).buffer(buffers[i].descriptorBuffer()).offset(0L).range(buffers[i].sizeBytes);
               ((VkWriteDescriptorSet)writes.get(i))
                  .sType(35)
                  .dstSet(descriptorSet)
                  .dstBinding(i)
                  .descriptorType(7)
                  .descriptorCount(1)
                  .pBufferInfo(
                     (org.lwjgl.vulkan.VkDescriptorBufferInfo.Buffer)VkDescriptorBufferInfo.calloc(1, stack).put(0, (VkDescriptorBufferInfo)bufferInfos.get(i))
                  );
            }

            VK10.vkUpdateDescriptorSets(state.device, writes, null);
            PointerBuffer commandBufferPtr = stack.mallocPointer(1);
            VkCommandBufferAllocateInfo commandAlloc = VkCommandBufferAllocateInfo.calloc(stack)
               .sType(40)
               .commandPool(state.commandPool)
               .level(0)
               .commandBufferCount(1);
            checkVk(VK10.vkAllocateCommandBuffers(state.device, commandAlloc, commandBufferPtr), "vkAllocateCommandBuffers");
            VkCommandBuffer commandBuffer = new VkCommandBuffer(commandBufferPtr.get(0), state.device);
            LongBuffer fencePtr = stack.mallocLong(1);
            VkFenceCreateInfo fenceInfo = VkFenceCreateInfo.calloc(stack).sType(8);
            checkVk(VK10.vkCreateFence(state.device, fenceInfo, null, fencePtr), "vkCreateFence");
            long fence = fencePtr.get(0);
            VulkanInProcessManager.DispatchWorkspace workspace = new VulkanInProcessManager.DispatchWorkspace(
               program, descriptorPool, descriptorSet, commandBuffer, fence, groupCountX, groupCountY, groupCountZ, inputBufferCount, buffers
            );
            recordWorkspaceCommandBuffer(workspace, pushConstants);
            VulkanInProcessManager.DispatchWorkspace dispatchWorkspace = workspace;
            var31 = dispatchWorkspace;
         } catch (Throwable var34) {
            Throwable throwable = var34;

            try {
               VK10.vkDestroyDescriptorPool(state.device, descriptorPool, null);
               throw throwable;
            } catch (Throwable throwable2) {
               for (VulkanInProcessManager.AllocatedBuffer buffer : buffers) {
                  destroyBuffer(state, buffer);
               }

               throw throwable2;
            }
         }
      } catch (Throwable var35) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var32) {
               var35.addSuppressed(var32);
            }
         }

         throw var35;
      }

      if (stack != null) {
         stack.close();
      }

      return var31;
   }

   private static void recordWorkspaceCommandBuffer(VulkanInProcessManager.DispatchWorkspace workspace, int[] pushConstants) {
      MemoryStack stack = MemoryStack.stackPush();

      try {
         VkCommandBufferBeginInfo beginInfo = VkCommandBufferBeginInfo.calloc(stack).sType(42);
         checkVk(VK10.vkBeginCommandBuffer(workspace.commandBuffer, beginInfo), "vkBeginCommandBuffer");
         boolean hasStagedInputs = false;

         for (int i3 = 0; i3 < workspace.inputBufferCount; i3++) {
            if (workspace.buffers[i3].staged) {
               hasStagedInputs = true;
               VK10.vkCmdCopyBuffer(
                  workspace.commandBuffer,
                  workspace.buffers[i3].hostBuffer,
                  workspace.buffers[i3].deviceBuffer,
                  VkBufferCopy.calloc(1, stack).srcOffset(0L).dstOffset(0L).size(workspace.buffers[i3].sizeBytes)
               );
            }
         }

         int stagedInputCount = 0;
         int hostInputCount = 0;

         for (int i4 = 0; i4 < workspace.inputBufferCount; i4++) {
            if (workspace.buffers[i4].staged) {
               stagedInputCount++;
            } else {
               hostInputCount++;
            }
         }

         if (hostInputCount > 0) {
            org.lwjgl.vulkan.VkBufferMemoryBarrier.Buffer hostInputBarriers = VkBufferMemoryBarrier.calloc(hostInputCount, stack);
            int barrierIndex = 0;

            for (int i2 = 0; i2 < workspace.inputBufferCount; i2++) {
               VulkanInProcessManager.AllocatedBuffer buffer2 = workspace.buffers[i2];
               if (!buffer2.staged) {
                  ((VkBufferMemoryBarrier)hostInputBarriers.get(barrierIndex++))
                     .sType(44)
                     .srcAccessMask(16384)
                     .dstAccessMask(32)
                     .srcQueueFamilyIndex(-1)
                     .dstQueueFamilyIndex(-1)
                     .buffer(buffer2.hostBuffer)
                     .offset(0L)
                     .size(buffer2.sizeBytes);
               }
            }

            VK10.vkCmdPipelineBarrier(workspace.commandBuffer, 16384, 2048, 0, null, hostInputBarriers, null);
         }

         if (stagedInputCount > 0) {
            org.lwjgl.vulkan.VkBufferMemoryBarrier.Buffer uploadBarriers = VkBufferMemoryBarrier.calloc(stagedInputCount, stack);
            int barrierIndex = 0;

            for (int i2 = 0; i2 < workspace.inputBufferCount; i2++) {
               VulkanInProcessManager.AllocatedBuffer buffer2 = workspace.buffers[i2];
               if (buffer2.staged) {
                  ((VkBufferMemoryBarrier)uploadBarriers.get(barrierIndex++))
                     .sType(44)
                     .srcAccessMask(4096)
                     .dstAccessMask(32)
                     .srcQueueFamilyIndex(-1)
                     .dstQueueFamilyIndex(-1)
                     .buffer(buffer2.deviceBuffer)
                     .offset(0L)
                     .size(buffer2.sizeBytes);
               }
            }

            VK10.vkCmdPipelineBarrier(workspace.commandBuffer, 4096, 2048, 0, null, uploadBarriers, null);
         }

         VK10.vkCmdBindPipeline(workspace.commandBuffer, 1, workspace.program.pipeline);
         VK10.vkCmdBindDescriptorSets(workspace.commandBuffer, 1, workspace.program.pipelineLayout, 0, stack.longs(workspace.descriptorSet), null);
         if (pushConstants != null && pushConstants.length > 0) {
            ByteBuffer pushBuffer = intsToBytes(pushConstants);

            try {
               VK10.vkCmdPushConstants(workspace.commandBuffer, workspace.program.pipelineLayout, 32, 0, pushBuffer);
            } finally {
               MemoryUtil.memFree(pushBuffer);
            }
         }

         VK10.vkCmdDispatch(workspace.commandBuffer, Math.max(1, workspace.groupCountX), Math.max(1, workspace.groupCountY), Math.max(1, workspace.groupCountZ));
         int stagedOutputCount = 0;
         int hostOutputCount = 0;

         for (int i2 = workspace.inputBufferCount; i2 < workspace.buffers.length; i2++) {
            if (workspace.buffers[i2].staged) {
               stagedOutputCount++;
            } else {
               hostOutputCount++;
            }
         }

         if (stagedOutputCount > 0) {
            org.lwjgl.vulkan.VkBufferMemoryBarrier.Buffer stagedOutputBarriers = VkBufferMemoryBarrier.calloc(stagedOutputCount, stack);
            int barrierIndex2 = 0;

            for (int i = workspace.inputBufferCount; i < workspace.buffers.length; i++) {
               VulkanInProcessManager.AllocatedBuffer buffer = workspace.buffers[i];
               if (buffer.staged) {
                  ((VkBufferMemoryBarrier)stagedOutputBarriers.get(barrierIndex2++))
                     .sType(44)
                     .srcAccessMask(64)
                     .dstAccessMask(2048)
                     .srcQueueFamilyIndex(-1)
                     .dstQueueFamilyIndex(-1)
                     .buffer(buffer.deviceBuffer)
                     .offset(0L)
                     .size(buffer.sizeBytes);
               }
            }

            VK10.vkCmdPipelineBarrier(workspace.commandBuffer, 2048, 4096, 0, null, stagedOutputBarriers, null);
         }

         if (hostOutputCount > 0) {
            org.lwjgl.vulkan.VkBufferMemoryBarrier.Buffer hostOutputBarriers = VkBufferMemoryBarrier.calloc(hostOutputCount, stack);
            int barrierIndex3 = 0;

            for (int i = workspace.inputBufferCount; i < workspace.buffers.length; i++) {
               VulkanInProcessManager.AllocatedBuffer buffer = workspace.buffers[i];
               if (!buffer.staged) {
                  ((VkBufferMemoryBarrier)hostOutputBarriers.get(barrierIndex3++))
                     .sType(44)
                     .srcAccessMask(64)
                     .dstAccessMask(8192)
                     .srcQueueFamilyIndex(-1)
                     .dstQueueFamilyIndex(-1)
                     .buffer(buffer.hostBuffer)
                     .offset(0L)
                     .size(buffer.sizeBytes);
               }
            }

            VK10.vkCmdPipelineBarrier(workspace.commandBuffer, 2048, 16384, 0, null, hostOutputBarriers, null);
         }

         if (stagedOutputCount > 0) {
            for (int i5 = workspace.inputBufferCount; i5 < workspace.buffers.length; i5++) {
               if (workspace.buffers[i5].staged) {
                  VK10.vkCmdCopyBuffer(
                     workspace.commandBuffer,
                     workspace.buffers[i5].deviceBuffer,
                     workspace.buffers[i5].hostBuffer,
                     VkBufferCopy.calloc(1, stack).srcOffset(0L).dstOffset(0L).size(workspace.buffers[i5].sizeBytes)
                  );
               }
            }

            org.lwjgl.vulkan.VkBufferMemoryBarrier.Buffer readbackBarriers = VkBufferMemoryBarrier.calloc(stagedOutputCount, stack);
            int barrierIndex4 = 0;

            for (int i = workspace.inputBufferCount; i < workspace.buffers.length; i++) {
               VulkanInProcessManager.AllocatedBuffer buffer = workspace.buffers[i];
               if (buffer.staged) {
                  ((VkBufferMemoryBarrier)readbackBarriers.get(barrierIndex4++))
                     .sType(44)
                     .srcAccessMask(4096)
                     .dstAccessMask(8192)
                     .srcQueueFamilyIndex(-1)
                     .dstQueueFamilyIndex(-1)
                     .buffer(buffer.hostBuffer)
                     .offset(0L)
                     .size(buffer.sizeBytes);
               }
            }

            VK10.vkCmdPipelineBarrier(workspace.commandBuffer, 4096, 16384, 0, null, readbackBarriers, null);
         }

         checkVk(VK10.vkEndCommandBuffer(workspace.commandBuffer), "vkEndCommandBuffer");
      } catch (Throwable var21) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var19) {
               var21.addSuppressed(var19);
            }
         }

         throw var21;
      }

      if (stack != null) {
         stack.close();
      }
   }

   private static VulkanInProcessManager.AllocatedBuffer createStorageBuffer(
      VulkanInProcessManager.State state, VulkanInProcessManager.WorkloadProfile workloadProfile, VulkanInProcessManager.BufferRole role, long sizeBytes
   ) {
      if (!state.prefersDeviceLocalTransfers) {
         return createHostVisibleStorageBuffer(state, sizeBytes, role == VulkanInProcessManager.BufferRole.OUTPUT);
      }

      boolean useDeviceLocal = sizeBytes >= 262144L;

      return switch (workloadProfile) {
         case BANDWIDTH -> createHostVisibleStorageBuffer(state, sizeBytes, role == VulkanInProcessManager.BufferRole.OUTPUT);
         case COMPUTE_DENSE -> useDeviceLocal
            ? createStagedStorageBuffer(state, sizeBytes, role == VulkanInProcessManager.BufferRole.OUTPUT)
            : createHostVisibleStorageBuffer(state, sizeBytes, role == VulkanInProcessManager.BufferRole.OUTPUT);
         case REDUCTION -> role == VulkanInProcessManager.BufferRole.INPUT && useDeviceLocal
            ? createStagedStorageBuffer(state, sizeBytes, false)
            : createHostVisibleStorageBuffer(state, sizeBytes, true);
      };
   }

   private static VulkanInProcessManager.AllocatedBuffer createStagedStorageBuffer(VulkanInProcessManager.State state, long sizeBytes, boolean hostCached) {
      VulkanInProcessManager.RawBuffer hostBuffer = null;
      VulkanInProcessManager.RawBuffer deviceBuffer = null;

      try {
         hostBuffer = createRawBuffer(state, sizeBytes, 3, 6, hostCached ? 8 : 0, true);
         deviceBuffer = createRawBuffer(state, sizeBytes, 35, 1, 0, false);
         return new VulkanInProcessManager.AllocatedBuffer(
            deviceBuffer.buffer,
            deviceBuffer.memory,
            deviceBuffer.allocation,
            hostBuffer.buffer,
            hostBuffer.memory,
            hostBuffer.allocation,
            sizeBytes,
            hostBuffer.mappedPointer,
            true
         );
      } catch (Throwable throwable) {
         destroyRawBuffer(state, hostBuffer);
         destroyRawBuffer(state, deviceBuffer);
         throw throwable;
      }
   }

   private static VulkanInProcessManager.AllocatedBuffer createHostVisibleStorageBuffer(
      VulkanInProcessManager.State state, long sizeBytes, boolean preferHostCached
   ) {
      VulkanInProcessManager.RawBuffer buffer = createRawBuffer(state, sizeBytes, 32, 6, preferHostCached ? 8 : 0, true);
      return new VulkanInProcessManager.AllocatedBuffer(
         buffer.buffer, buffer.memory, buffer.allocation, buffer.buffer, buffer.memory, buffer.allocation, sizeBytes, buffer.mappedPointer, false
      );
   }

   private static VulkanInProcessManager.RawBuffer createRawBuffer(
      VulkanInProcessManager.State state, long sizeBytes, int usageFlags, int requiredFlags, int preferredFlags, boolean mapMemory
   ) {
      MemoryStack stack = MemoryStack.stackPush();

      VulkanInProcessManager.RawBuffer var18;
      try {
         VkBufferCreateInfo bufferInfo = VkBufferCreateInfo.calloc(stack).sType(12).size(sizeBytes).usage(usageFlags).sharingMode(0);
         LongBuffer bufferPtr = stack.mallocLong(1);
         checkVk(VK10.vkCreateBuffer(state.device, bufferInfo, null, bufferPtr), "vkCreateBuffer");
         long buffer = bufferPtr.get(0);
         VkMemoryRequirements requirements = VkMemoryRequirements.calloc(stack);
         VK10.vkGetBufferMemoryRequirements(state.device, buffer, requirements);
         int memoryType = findMemoryType(state.physicalDevice, requirements.memoryTypeBits(), requiredFlags, preferredFlags, stack);

         VulkanInProcessManager.MemoryAllocation allocation;
         try {
            allocation = state.memoryAllocator.allocate(memoryType, requirements.size(), requirements.alignment(), mapMemory);
         } catch (Throwable throwable) {
            VK10.vkDestroyBuffer(state.device, buffer, null);
            throw throwable;
         }

         try {
            checkVk(VK10.vkBindBufferMemory(state.device, buffer, allocation.memory, allocation.offset), "vkBindBufferMemory");
            long mappedPointer = allocation.mappedBase == 0L ? 0L : allocation.mappedBase + allocation.offset;
            VulkanInProcessManager.RawBuffer rawBuffer = new VulkanInProcessManager.RawBuffer(
               buffer, allocation.memory, allocation.offset, sizeBytes, mappedPointer, allocation
            );
            var18 = rawBuffer;
         } catch (Throwable throwable) {
            state.memoryAllocator.free(allocation);
            VK10.vkDestroyBuffer(state.device, buffer, null);
            throw throwable;
         }
      } catch (Throwable var22) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var19) {
               var22.addSuppressed(var19);
            }
         }

         throw var22;
      }

      if (stack != null) {
         stack.close();
      }

      return var18;
   }

   private static void destroyBuffer(VulkanInProcessManager.State state, VulkanInProcessManager.AllocatedBuffer buffer) {
      if (state != null && buffer != null) {
         destroyRawBuffer(
            state,
            new VulkanInProcessManager.RawBuffer(
               buffer.hostBuffer, buffer.hostMemory, buffer.hostAllocation.offset, buffer.sizeBytes, buffer.mappedPointer, buffer.hostAllocation
            )
         );
         if (buffer.staged && (buffer.deviceBuffer != buffer.hostBuffer || buffer.deviceMemory != buffer.hostMemory)) {
            destroyRawBuffer(
               state,
               new VulkanInProcessManager.RawBuffer(
                  buffer.deviceBuffer, buffer.deviceMemory, buffer.deviceAllocation.offset, buffer.sizeBytes, 0L, buffer.deviceAllocation
               )
            );
         }
      }
   }

   private static void destroyRawBuffer(VulkanInProcessManager.State state, VulkanInProcessManager.RawBuffer buffer) {
      if (state != null && buffer != null) {
         try {
            VK10.vkDestroyBuffer(state.device, buffer.buffer, null);
         } catch (Throwable var4) {
         }

         try {
            state.memoryAllocator.free(buffer.allocation);
         } catch (Throwable var3) {
         }
      }
   }

   private static int findMemoryType(VkPhysicalDevice physicalDevice, int typeBits, int requiredFlags, int preferredFlags, MemoryStack stack) {
      VkPhysicalDeviceMemoryProperties properties = VkPhysicalDeviceMemoryProperties.calloc(stack);
      VK10.vkGetPhysicalDeviceMemoryProperties(physicalDevice, properties);
      if (preferredFlags != 0) {
         int preferredMask = requiredFlags | preferredFlags;

         for (int i = 0; i < properties.memoryTypeCount(); i++) {
            boolean supported = (typeBits & 1 << i) != 0;
            if (supported && (properties.memoryTypes(i).propertyFlags() & preferredMask) == preferredMask) {
               return i;
            }
         }
      }

      for (int i = 0; i < properties.memoryTypeCount(); i++) {
         boolean supported = (typeBits & 1 << i) != 0;
         if (supported && (properties.memoryTypes(i).propertyFlags() & requiredFlags) == requiredFlags) {
            return i;
         }
      }

      throw new IllegalStateException("Unable to find matching Vulkan memory type");
   }

   private static void writeFloatArray(VulkanInProcessManager.AllocatedBuffer buffer, float[] values) {
      FloatBuffer mapped = MemoryUtil.memFloatBuffer(buffer.mappedPointer, values.length);
      mapped.clear();
      mapped.put(values);
      mapped.flip();
   }

   private static void writeFloatArrayOrDefault(VulkanInProcessManager.AllocatedBuffer buffer, float[] values, int length) {
      int writeLen = Math.max(1, length);
      FloatBuffer mapped = MemoryUtil.memFloatBuffer(buffer.mappedPointer, writeLen);
      mapped.clear();
      int copyLen = Math.min(values.length, length);

      for (int i = 0; i < copyLen; i++) {
         mapped.put(values[i]);
      }

      for (int var7 = copyLen; var7 < writeLen; var7++) {
         mapped.put(0.0F);
      }

      mapped.flip();
   }

   private static void writeFloatArrayPadded(VulkanInProcessManager.AllocatedBuffer buffer, float[] values, int paddedLength) {
      if (values.length > paddedLength) {
         throw new IllegalArgumentException("Input exceeds padded buffer length: " + values.length + " > " + paddedLength);
      }

      FloatBuffer mapped = MemoryUtil.memFloatBuffer(buffer.mappedPointer, paddedLength);
      mapped.clear();
      mapped.put(values);

      for (int i = values.length; i < paddedLength; i++) {
         mapped.put(0.0F);
      }

      mapped.flip();
   }

   private static void writeInt(VulkanInProcessManager.AllocatedBuffer buffer, int value) {
      IntBuffer mapped = MemoryUtil.memIntBuffer(buffer.mappedPointer, 1);
      mapped.put(0, value);
   }

   private static float[] readFloatArray(VulkanInProcessManager.AllocatedBuffer buffer, int length) {
      float[] out = new float[length];
      FloatBuffer mapped = MemoryUtil.memFloatBuffer(buffer.mappedPointer, length);
      mapped.rewind();
      mapped.get(out);
      return out;
   }

   private static int readInt(VulkanInProcessManager.AllocatedBuffer buffer) {
      IntBuffer mapped = MemoryUtil.memIntBuffer(buffer.mappedPointer, 1);
      return mapped.get(0);
   }

   private static void dispatch(VulkanInProcessManager.State state, VulkanInProcessManager.DispatchWorkspace workspace) {
      dispatch(state, List.of(workspace));
   }

   private static void dispatch(VulkanInProcessManager.State state, List<VulkanInProcessManager.DispatchWorkspace> workspaces) {
      if (workspaces != null && !workspaces.isEmpty()) {
         if (state.timelineSemaphore != 0L) {
            dispatchTimeline(state, workspaces);
         } else {
            VulkanInProcessManager.DispatchWorkspace fenceOwner = workspaces.get(0);
            MemoryStack stack = MemoryStack.stackPush();

            try {
               checkVk(VK10.vkResetFences(state.device, stack.longs(fenceOwner.fence)), "vkResetFences");
               PointerBuffer commandBufferPtr = stack.mallocPointer(workspaces.size());

               for (int i = 0; i < workspaces.size(); i++) {
                  commandBufferPtr.put(i, workspaces.get(i).commandBuffer.address());
               }

               VkSubmitInfo submitInfo = VkSubmitInfo.calloc(stack).sType(4).pCommandBuffers(commandBufferPtr);
               synchronized (state.computeQueueLock) {
                  checkVk(VK10.vkQueueSubmit(state.computeQueue, submitInfo, fenceOwner.fence), "vkQueueSubmit");
               }

               checkVk(VK10.vkWaitForFences(state.device, stack.longs(fenceOwner.fence), true, 30000000000L), "vkWaitForFences");
            } catch (Throwable var11) {
               if (stack != null) {
                  try {
                     stack.close();
                  } catch (Throwable var9) {
                     var11.addSuppressed(var9);
                  }
               }

               throw var11;
            }

            if (stack != null) {
               stack.close();
            }
         }
      }
   }

   private static void dispatchTimeline(VulkanInProcessManager.State state, List<VulkanInProcessManager.DispatchWorkspace> workspaces) {
      VulkanInProcessManager.DispatchWorkspace fenceOwner = workspaces.get(0);
      long signalValue = state.nextTimelineValue.incrementAndGet();
      MemoryStack stack = MemoryStack.stackPush();

      try {
         checkVk(VK10.vkResetFences(state.device, stack.longs(fenceOwner.fence)), "vkResetFences");
         PointerBuffer commandBufferPtr = stack.mallocPointer(workspaces.size());

         for (int i = 0; i < workspaces.size(); i++) {
            commandBufferPtr.put(i, workspaces.get(i).commandBuffer.address());
         }

         VkTimelineSemaphoreSubmitInfo timelineInfo = VkTimelineSemaphoreSubmitInfo.calloc(stack)
            .sType(1000207003)
            .pSignalSemaphoreValues(stack.longs(signalValue));
         VkSubmitInfo submitInfo = VkSubmitInfo.calloc(stack)
            .sType(4)
            .pNext(timelineInfo.address())
            .pCommandBuffers(commandBufferPtr)
            .pSignalSemaphores(stack.longs(state.timelineSemaphore));
         synchronized (state.computeQueueLock) {
            checkVk(VK10.vkQueueSubmit(state.computeQueue, submitInfo, fenceOwner.fence), "vkQueueSubmit");
         }

         VkSemaphoreWaitInfo waitInfo = VkSemaphoreWaitInfo.calloc(stack)
            .sType(1000207004)
            .pSemaphores(stack.longs(state.timelineSemaphore))
            .pValues(stack.longs(signalValue));
         checkVk(VK12.vkWaitSemaphores(state.device, waitInfo, 30000000000L), "vkWaitSemaphores");
         checkVk(VK10.vkWaitForFences(state.device, stack.longs(fenceOwner.fence), true, 30000000000L), "vkWaitForFences");
      } catch (Throwable var14) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var12) {
               var14.addSuppressed(var12);
            }
         }

         throw var14;
      }

      if (stack != null) {
         stack.close();
      }
   }

   private static ByteBuffer loadShaderBinary(String name, String resourcePath) {
      InputStream input = VulkanInProcessManager.class.getResourceAsStream(resourcePath);

      ByteBuffer byteBuffer;
      try {
         if (input == null) {
            throw new IllegalStateException("Missing precompiled SPIR-V resource for " + name + ": " + resourcePath);
         }

         byte[] bytes = input.readAllBytes();
         if (bytes.length == 0) {
            throw new IllegalStateException("Empty precompiled SPIR-V resource for " + name + ": " + resourcePath);
         }

         ByteBuffer copy = MemoryUtil.memAlloc(bytes.length);
         copy.put(bytes);
         copy.flip();
         byteBuffer = copy;
         if (input == null) {
            return byteBuffer;
         }
      } catch (Throwable var9) {
         Throwable throwable = var9;

         try {
            if (input != null) {
               try {
                  input.close();
               } catch (Throwable throwable2) {
                  throwable.addSuppressed(throwable2);
               }
            }

            throw throwable;
         } catch (IOException e) {
            throw new IllegalStateException("Failed reading precompiled SPIR-V resource for " + name + ": " + resourcePath, e);
         }
      }

      try {
         input.close();
      } catch (IOException e) {
         throw new IllegalStateException("Failed reading precompiled SPIR-V resource for " + name + ": " + resourcePath, e);
      }

      return byteBuffer;
   }

   private static ByteBuffer intsToBytes(int... values) {
      ByteBuffer buffer = MemoryUtil.memAlloc(values.length * 4);

      for (int value : values) {
         buffer.putInt(value);
      }

      buffer.flip();
      return buffer;
   }

   private static void cleanupState(VulkanInProcessManager.State state) {
      if (state != null) {
         for (VulkanInProcessManager.DispatchWorkspacePool workspacePool : state.workspaces.values()) {
            for (VulkanInProcessManager.DispatchWorkspace workspace : workspacePool.workspaces()) {
               destroyWorkspace(state, workspace);
            }
         }

         state.workspaces.clear();

         for (VulkanInProcessManager.Program program : state.programs.values()) {
            try {
               VK10.vkDestroyPipeline(state.device, program.pipeline, null);
            } catch (Throwable var14) {
            }

            try {
               VK10.vkDestroyPipelineLayout(state.device, program.pipelineLayout, null);
            } catch (Throwable var13) {
            }

            try {
               VK10.vkDestroyDescriptorSetLayout(state.device, program.descriptorSetLayout, null);
            } catch (Throwable var12) {
            }
         }

         state.programs.clear();

         try {
            state.memoryAllocator.destroy();
         } catch (Throwable var11) {
         }

         try {
            if (state.timelineSemaphore != 0L) {
               VK10.vkDestroySemaphore(state.device, state.timelineSemaphore, null);
            }
         } catch (Throwable var10) {
         }

         try {
            VK10.vkDestroyCommandPool(state.device, state.commandPool, null);
         } catch (Throwable var9) {
         }

         try {
            VK10.vkDestroyDevice(state.device, null);
         } catch (Throwable var8) {
         }

         try {
            VK10.vkDestroyInstance(state.instance, null);
         } catch (Throwable var7) {
         }
      }
   }

   private static void destroyProgram(VulkanInProcessManager.State state, VulkanInProcessManager.Program program) {
      if (state != null && program != null) {
         try {
            VK10.vkDestroyPipeline(state.device, program.pipeline, null);
         } catch (Throwable var5) {
         }

         try {
            VK10.vkDestroyPipelineLayout(state.device, program.pipelineLayout, null);
         } catch (Throwable var4) {
         }

         try {
            VK10.vkDestroyDescriptorSetLayout(state.device, program.descriptorSetLayout, null);
         } catch (Throwable var3) {
         }
      }
   }

   private static void destroyWorkspace(VulkanInProcessManager.State state, VulkanInProcessManager.DispatchWorkspace workspace) {
      if (state != null && workspace != null) {
         try {
            VK10.vkDestroyFence(state.device, workspace.fence, null);
         } catch (Throwable var8) {
         }

         try {
            MemoryStack stack = MemoryStack.stackPush();

            try {
               VK10.vkFreeCommandBuffers(state.device, state.commandPool, stack.pointers(workspace.commandBuffer.address()));
            } catch (Throwable var9) {
               if (stack != null) {
                  try {
                     stack.close();
                  } catch (Throwable var7) {
                     var9.addSuppressed(var7);
                  }
               }

               throw var9;
            }

            if (stack != null) {
               stack.close();
            }
         } catch (Throwable var10) {
         }

         try {
            VK10.vkDestroyDescriptorPool(state.device, workspace.descriptorPool, null);
         } catch (Throwable var6) {
         }

         for (VulkanInProcessManager.AllocatedBuffer buffer : workspace.buffers) {
            destroyBuffer(state, buffer);
         }
      }
   }

   private static float[] flattenMatrix(float[][] matrix) {
      int rows = matrix.length;
      int cols = matrix[0].length;
      float[] out = new float[rows * cols];

      for (int row = 0; row < rows; row++) {
         System.arraycopy(matrix[row], 0, out, row * cols, cols);
      }

      return out;
   }

   private static float[][] reconstructMatrix(float[] values, int rows, int cols) {
      float[][] out = new float[rows][cols];

      for (int row = 0; row < rows; row++) {
         System.arraycopy(values, row * cols, out[row], 0, cols);
      }

      return out;
   }

   private static int groupCount(int valueCount, int localSize) {
      return Math.max(1, (valueCount + localSize - 1) / localSize);
   }

   private static int alignUp(int value, int alignment) {
      return value <= 0 ? 0 : (value + alignment - 1) / alignment * alignment;
   }

   private static long alignUp(long value, long alignment) {
      return value <= 0L ? 0L : (value + alignment - 1L) / alignment * alignment;
   }

   private static long configuredSlabBytes() {
      long configured = Long.getLong("quantified.vulkan.slabBytes", 268435456L);
      return Math.max(16777216L, configured);
   }

   private static void checkVk(int result, String operation) {
      if (result != 0) {
         throw new IllegalStateException(operation + " failed with Vulkan result " + result);
      }
   }

   static VulkanContext sharedContext() {
      if (!ensureInitialised()) {
         throw new IllegalStateException(runtimeStatus().failureReason());
      } else {
         return VulkanInProcessManager.VulkanManagerHolder.CONTEXT;
      }
   }

   private static boolean ensureCapacityForTask(VulkanInProcessManager.State state, VulkanTask<?> task) {
      long localMemoryBytes = state.localMemoryBytes;
      if (localMemoryBytes <= 0L) {
         return true;
      }

      long reservedBytes = state.memoryAllocator.reservedBytes();
      long projectedBytes = reservedBytes + Math.max(0L, task.estimatedVramBytes());
      long softLimit = VulkanResidencyManager.softLimitBytes(localMemoryBytes, 268435456L);
      if (projectedBytes <= softLimit) {
         return true;
      }

      trimIdleResources("capacity-check", false);
      reservedBytes = state.memoryAllocator.reservedBytes();
      projectedBytes = reservedBytes + Math.max(0L, task.estimatedVramBytes());
      long hardLimit = VulkanResidencyManager.hardLimitBytes(localMemoryBytes, 268435456L);
      if (projectedBytes <= hardLimit) {
         return true;
      }

      trimIdleResources("capacity-check-aggressive", true);
      reservedBytes = state.memoryAllocator.reservedBytes();
      projectedBytes = reservedBytes + Math.max(0L, task.estimatedVramBytes());
      if (projectedBytes <= hardLimit) {
         return true;
      }

      VulkanResidencyManager.notePressureReject();
      enterVramPressureCooldown(state, reservedBytes, task.estimatedVramBytes());
      return false;
   }

   private static void enterVramPressureCooldown(VulkanInProcessManager.State state, long reservedBytes, long requestedBytes) {
      VulkanResidencyManager.notePressureCooldown();
      long until = System.currentTimeMillis() + VulkanResidencyManager.pressureCooldownMs();
      VRAM_PRESSURE_COOLDOWN_UNTIL_MS.set(until);
      long lastLog = LAST_PRESSURE_LOG_MS.get();
      long now = System.currentTimeMillis();
      if (now - lastLog > VulkanResidencyManager.pressureLogIntervalMs() && LAST_PRESSURE_LOG_MS.compareAndSet(lastLog, now)) {
         long localMiB = Math.max(1L, state.localMemoryBytes / 1048576L);
         long reservedMiB = Math.max(0L, reservedBytes / 1048576L);
         long requestedMiB = Math.max(0L, requestedBytes / 1048576L);
         String detail = "Vulkan VRAM pressure detected - trimmed idle resources and paused new GPU work briefly (reserved="
            + reservedMiB
            + " MiB, requested="
            + requestedMiB
            + " MiB, device="
            + localMiB
            + " MiB)";
         LOGGER.warn(detail);
         DeveloperOverlayManager.recordApiLog("[Vulkan] " + detail);
      }
   }

   private static VulkanResidencyManager.TrimResult trimIdleWorkspacePools(VulkanInProcessManager.State state, VulkanResidencyManager.TrimLevel trimLevel) {
      long poolsFreed = 0L;
      long bytesFreed = 0L;
      synchronized (state.workspaceMutex) {
         Iterator<Entry<String, VulkanInProcessManager.DispatchWorkspacePool>> iterator = state.workspaces.entrySet().iterator();

         while (iterator.hasNext()) {
            Entry<String, VulkanInProcessManager.DispatchWorkspacePool> entry = iterator.next();
            VulkanInProcessManager.DispatchWorkspace[] idle = entry.getValue().closeIfIdle(trimLevel);
            if (idle != null) {
               iterator.remove();
               poolsFreed++;
               bytesFreed += entry.getValue().totalBytes();

               for (VulkanInProcessManager.DispatchWorkspace workspace : idle) {
                  destroyWorkspace(state, workspace);
               }
            }
         }
      }

      return VulkanResidencyManager.TrimResult.of(poolsFreed, bytesFreed, 0L, 0L);
   }

   private record AllocatedBuffer(
      long deviceBuffer,
      long deviceMemory,
      VulkanInProcessManager.MemoryAllocation deviceAllocation,
      long hostBuffer,
      long hostMemory,
      VulkanInProcessManager.MemoryAllocation hostAllocation,
      long sizeBytes,
      long mappedPointer,
      boolean staged
   ) {
      private long descriptorBuffer() {
         return this.staged ? this.deviceBuffer : this.hostBuffer;
      }
   }

   private enum BufferRole {
      INPUT,
      OUTPUT;
   }

   @FunctionalInterface
   private interface CheckedSupplier<T> {
      T get() throws Throwable;
   }

   private record DispatchWorkspace(
      VulkanInProcessManager.Program program,
      long descriptorPool,
      long descriptorSet,
      VkCommandBuffer commandBuffer,
      long fence,
      int groupCountX,
      int groupCountY,
      int groupCountZ,
      int inputBufferCount,
      VulkanInProcessManager.AllocatedBuffer[] buffers
   ) {
   }

   private static final class DispatchWorkspacePool {
      private final VulkanInProcessManager.DispatchWorkspace[] workspaces;
      private final BlockingQueue<VulkanInProcessManager.DispatchWorkspace> available;
      private final long totalBytes;
      private boolean closed;
      private int borrowedCount;
      private volatile long lastBorrowedNanos;
      private volatile long lastReleasedNanos;

      private DispatchWorkspacePool(VulkanInProcessManager.DispatchWorkspace[] workspaces, long totalBytes) {
         this.workspaces = workspaces;
         this.totalBytes = totalBytes;
         this.available = new ArrayBlockingQueue<>(workspaces.length);

         for (VulkanInProcessManager.DispatchWorkspace workspace : workspaces) {
            this.available.add(workspace);
         }

         long now = System.nanoTime();
         this.lastBorrowedNanos = now;
         this.lastReleasedNanos = now;
      }

      private VulkanInProcessManager.DispatchWorkspace borrow() {
         synchronized (this) {
            if (this.closed) {
               throw new IllegalStateException("Vulkan workspace pool is closed");
            }

            this.borrowedCount++;
            this.lastBorrowedNanos = System.nanoTime();
         }

         try {
            return this.available.take();
         } catch (InterruptedException e) {
            synchronized (this) {
               this.borrowedCount--;
            }

            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for Vulkan workspace", e);
         }
      }

      private void release(VulkanInProcessManager.DispatchWorkspace workspace) {
         if (workspace != null) {
            synchronized (this) {
               this.borrowedCount--;
               if (this.closed) {
                  return;
               }

               this.lastReleasedNanos = System.nanoTime();
            }

            this.available.offer(workspace);
         }
      }

      private VulkanInProcessManager.DispatchWorkspace[] workspaces() {
         return this.workspaces;
      }

      private synchronized boolean isClosed() {
         return this.closed;
      }

      private synchronized VulkanInProcessManager.DispatchWorkspace[] closeIfIdle(VulkanResidencyManager.TrimLevel trimLevel) {
         if (!this.closed && this.borrowedCount == 0 && this.available.size() == this.workspaces.length) {
            long idleNanos = System.nanoTime() - Math.max(this.lastBorrowedNanos, this.lastReleasedNanos);
            if (idleNanos < trimLevel.workspaceIdleNanos()) {
               return null;
            }

            this.closed = true;
            this.available.clear();
            return this.workspaces;
         } else {
            return null;
         }
      }

      private long totalBytes() {
         return this.totalBytes;
      }
   }

   private record FloatControlSummary(
      boolean available,
      boolean roundToNearestEvenFloat32,
      boolean signedZeroInfNanPreserveFloat32,
      boolean denormPreserveFloat32,
      boolean denormFlushToZeroFloat32,
      int denormBehaviorIndependence,
      int roundingModeIndependence,
      String unavailableReason
   ) {
      private static VulkanInProcessManager.FloatControlSummary unavailable(String reason) {
         return new VulkanInProcessManager.FloatControlSummary(false, false, false, false, false, 0, 0, reason);
      }

      private boolean deterministicFloat32() {
         return this.available && this.roundToNearestEvenFloat32 && this.signedZeroInfNanPreserveFloat32;
      }

      private String summary() {
         return !this.available
            ? "unavailable (" + this.unavailableReason + ")"
            : "rte32="
               + this.roundToNearestEvenFloat32
               + ", preserveZeroInfNan32="
               + this.signedZeroInfNanPreserveFloat32
               + ", denormPreserve32="
               + this.denormPreserveFloat32
               + ", denormFtz32="
               + this.denormFlushToZeroFloat32
               + ", denormIndependence="
               + independenceName(this.denormBehaviorIndependence)
               + ", roundingIndependence="
               + independenceName(this.roundingModeIndependence)
               + ", strictFloat32="
               + this.deterministicFloat32();
      }

      private static String independenceName(int value) {
         if (value == 1) {
            return "all";
         } else if (value == 0) {
            return "32bit-only";
         } else {
            return value == 2 ? "none" : Integer.toString(value);
         }
      }
   }

   private static final class FreeRange {
      private long offset;
      private long size;

      private FreeRange(long offset, long size) {
         this.offset = offset;
         this.size = size;
      }
   }

   private static final class MemoryAllocation {
      private final VulkanInProcessManager.MemorySlab slab;
      private final long memory;
      private final long offset;
      private final long size;
      private final long mappedBase;
      private final boolean dedicated;
      private boolean freed;

      private MemoryAllocation(VulkanInProcessManager.MemorySlab slab, long memory, long offset, long size, long mappedBase, boolean dedicated) {
         this.slab = slab;
         this.memory = memory;
         this.offset = offset;
         this.size = size;
         this.mappedBase = mappedBase;
         this.dedicated = dedicated;
      }
   }

   private static final class MemorySlab {
      private final VkDevice device;
      private final int memoryType;
      private final long memory;
      private final long size;
      private final long mappedBase;
      private final boolean mapped;
      private final List<VulkanInProcessManager.FreeRange> freeRanges = new ArrayList<>();
      private volatile long lastTouchedNanos;

      private MemorySlab(VkDevice device, int memoryType, long memory, long size, long mappedBase, boolean mapped) {
         this.device = device;
         this.memoryType = memoryType;
         this.memory = memory;
         this.size = size;
         this.mappedBase = mappedBase;
         this.mapped = mapped;
         this.freeRanges.add(new VulkanInProcessManager.FreeRange(0L, size));
         this.lastTouchedNanos = System.nanoTime();
      }

      private VulkanInProcessManager.MemoryAllocation tryAllocate(long requestSize, long alignment) {
         for (int i = 0; i < this.freeRanges.size(); i++) {
            VulkanInProcessManager.FreeRange range = this.freeRanges.get(i);
            long alignedOffset = VulkanInProcessManager.alignUp(range.offset, alignment);
            long padding = alignedOffset - range.offset;
            long required = padding + requestSize;
            if (required <= range.size) {
               long suffixOffset = alignedOffset + requestSize;
               long suffixSize = range.offset + range.size - suffixOffset;
               if (padding > 0L && suffixSize > 0L) {
                  range.size = padding;
                  this.freeRanges.add(i + 1, new VulkanInProcessManager.FreeRange(suffixOffset, suffixSize));
               } else if (padding > 0L) {
                  range.size = padding;
               } else if (suffixSize > 0L) {
                  range.offset = suffixOffset;
                  range.size = suffixSize;
               } else {
                  this.freeRanges.remove(i);
               }

               this.lastTouchedNanos = System.nanoTime();
               return new VulkanInProcessManager.MemoryAllocation(this, this.memory, alignedOffset, requestSize, this.mappedBase, false);
            }
         }

         return null;
      }

      private void free(long offset, long size) {
         this.freeRanges.add(new VulkanInProcessManager.FreeRange(offset, size));
         this.freeRanges.sort((left, right) -> Long.compare(left.offset, right.offset));

         for (int i = 0; i < this.freeRanges.size() - 1; i++) {
            VulkanInProcessManager.FreeRange current = this.freeRanges.get(i);
            VulkanInProcessManager.FreeRange next = this.freeRanges.get(i + 1);
            if (current.offset + current.size >= next.offset) {
               long end = Math.max(current.offset + current.size, next.offset + next.size);
               current.size = end - current.offset;
               this.freeRanges.remove(i + 1);
               i--;
            }
         }

         this.lastTouchedNanos = System.nanoTime();
      }

      private boolean isCompletelyFree() {
         return this.freeRanges.size() == 1 && this.freeRanges.get(0).offset == 0L && this.freeRanges.get(0).size == this.size;
      }

      private boolean canTrim(VulkanResidencyManager.TrimLevel trimLevel) {
         return System.nanoTime() - this.lastTouchedNanos >= trimLevel.slabIdleNanos();
      }

      private void destroy() {
         if (this.mappedBase != 0L) {
            VK10.vkUnmapMemory(this.device, this.memory);
         }

         VK10.vkFreeMemory(this.device, this.memory, null);
      }
   }

   private record PhysicalSelection(
      long physicalDeviceHandle,
      int computeQueueFamily,
      String deviceName,
      String vendorName,
      String id,
      int deviceType,
      long localMemoryBytes,
      boolean softwareAdapter,
      double score
   ) {
   }

   private record Program(String name, long pipeline, long pipelineLayout, long descriptorSetLayout, int storageBufferCount, int pushConstantBytes) {
   }

   private record RawBuffer(long buffer, long memory, long memoryOffset, long sizeBytes, long mappedPointer, VulkanInProcessManager.MemoryAllocation allocation) {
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

      public static VulkanInProcessManager.RuntimeStatus available() {
         return new VulkanInProcessManager.RuntimeStatus(true, null);
      }

      public static VulkanInProcessManager.RuntimeStatus failed(String reason) {
         return new VulkanInProcessManager.RuntimeStatus(false, reason);
      }
   }

   private static final class State {
      private final VkInstance instance;
      private final VkPhysicalDevice physicalDevice;
      private final VkDevice device;
      private final VkQueue computeQueue;
      private final Object computeQueueLock = new Object();
      private final long commandPool;
      private final String deviceName;
      private final long localMemoryBytes;
      private final boolean prefersDeviceLocalTransfers;
      private final VulkanInProcessManager.VulkanMemoryAllocator memoryAllocator;
      private final long timelineSemaphore;
      private final AtomicLong nextTimelineValue = new AtomicLong(0L);
      private final Map<String, VulkanInProcessManager.Program> programs = new ConcurrentHashMap<>();
      private final Map<String, VulkanInProcessManager.DispatchWorkspacePool> workspaces = new ConcurrentHashMap<>();
      private final Object workspaceMutex = new Object();

      private State(
         VkInstance instance,
         VkPhysicalDevice physicalDevice,
         VkDevice device,
         VkQueue computeQueue,
         long commandPool,
         String deviceName,
         long localMemoryBytes,
         boolean prefersDeviceLocalTransfers,
         VulkanInProcessManager.VulkanMemoryAllocator memoryAllocator,
         long timelineSemaphore
      ) {
         this.instance = instance;
         this.physicalDevice = physicalDevice;
         this.device = device;
         this.computeQueue = computeQueue;
         this.commandPool = commandPool;
         this.deviceName = deviceName;
         this.localMemoryBytes = localMemoryBytes;
         this.prefersDeviceLocalTransfers = prefersDeviceLocalTransfers;
         this.memoryAllocator = memoryAllocator;
         this.timelineSemaphore = timelineSemaphore;
      }
   }

   public record VulkanDeviceInfo(String id, String name, String vendor, long localMemoryBytes, int deviceType, boolean softwareAdapter) {
   }

   private static final class VulkanManagerHolder {
      private static final VulkanInProcessManager INSTANCE = new VulkanInProcessManager();
      private static final VulkanContext CONTEXT = new VulkanContext(INSTANCE);
   }

   private static final class VulkanMemoryAllocator {
      private final VkDevice device;
      private final List<VulkanInProcessManager.MemorySlab> slabs = new ArrayList<>();
      private long reservedBytes;

      private VulkanMemoryAllocator(VkDevice device) {
         this.device = device;
      }

      private synchronized VulkanInProcessManager.MemoryAllocation allocate(int memoryType, long size, long alignment, boolean mapped) {
         long alignedSize = VulkanInProcessManager.alignUp(size, Math.max(1L, alignment));
         long slabSize;
         if (alignedSize > (slabSize = VulkanInProcessManager.configuredSlabBytes()) / 2L) {
            return this.allocateDedicated(memoryType, alignedSize, mapped);
         }

         for (VulkanInProcessManager.MemorySlab slab : this.slabs) {
            VulkanInProcessManager.MemoryAllocation allocation;
            if (slab.memoryType == memoryType && slab.mapped == mapped && (allocation = slab.tryAllocate(alignedSize, Math.max(1L, alignment))) != null) {
               return allocation;
            }
         }

         VulkanInProcessManager.MemorySlab slab = this.createSlab(memoryType, Math.max(slabSize, alignedSize), mapped);
         this.slabs.add(slab);
         VulkanInProcessManager.MemoryAllocation allocation = slab.tryAllocate(alignedSize, Math.max(1L, alignment));
         if (allocation == null) {
            throw new IllegalStateException("Unable to suballocate Vulkan memory slab");
         } else {
            return allocation;
         }
      }

      private VulkanInProcessManager.MemoryAllocation allocateDedicated(int memoryType, long size, boolean mapped) {
         MemoryStack stack = MemoryStack.stackPush();

         VulkanInProcessManager.MemoryAllocation throwable;
         try {
            VkMemoryAllocateInfo allocInfo = VkMemoryAllocateInfo.calloc(stack).sType(5).allocationSize(size).memoryTypeIndex(memoryType);
            LongBuffer memoryPtr = stack.mallocLong(1);
            VulkanInProcessManager.checkVk(VK10.vkAllocateMemory(this.device, allocInfo, null, memoryPtr), "vkAllocateMemory");
            long memory = memoryPtr.get(0);
            long mappedBase = 0L;
            if (mapped) {
               PointerBuffer mappedPtr = stack.mallocPointer(1);

               try {
                  VulkanInProcessManager.checkVk(VK10.vkMapMemory(this.device, memory, 0L, size, 0, mappedPtr), "vkMapMemory");
                  mappedBase = mappedPtr.get(0);
               } catch (Throwable throwablex) {
                  VK10.vkFreeMemory(this.device, memory, null);
                  throw throwablex;
               }
            }

            VulkanInProcessManager.MemoryAllocation memoryAllocation = new VulkanInProcessManager.MemoryAllocation(null, memory, 0L, size, mappedBase, true);
            this.reservedBytes += size;
            throwable = memoryAllocation;
         } catch (Throwable var16) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var14) {
                  var16.addSuppressed(var14);
               }
            }

            throw var16;
         }

         if (stack != null) {
            stack.close();
         }

         return throwable;
      }

      private VulkanInProcessManager.MemorySlab createSlab(int memoryType, long size, boolean mapped) {
         for (long allocationSize = Math.max(16777216L, size); allocationSize >= size; allocationSize = Math.max(size, allocationSize / 2L)) {
            try {
               return this.createSlabAttempt(memoryType, allocationSize, mapped);
            } catch (Throwable throwable) {
               if (allocationSize == size) {
                  throw throwable;
               }
            }
         }

         throw new IllegalStateException("Unable to create Vulkan memory slab");
      }

      private VulkanInProcessManager.MemorySlab createSlabAttempt(int memoryType, long size, boolean mapped) {
         MemoryStack stack = MemoryStack.stackPush();

         VulkanInProcessManager.MemorySlab throwable;
         try {
            VkMemoryAllocateInfo allocInfo = VkMemoryAllocateInfo.calloc(stack).sType(5).allocationSize(size).memoryTypeIndex(memoryType);
            LongBuffer memoryPtr = stack.mallocLong(1);
            VulkanInProcessManager.checkVk(VK10.vkAllocateMemory(this.device, allocInfo, null, memoryPtr), "vkAllocateMemory");
            long memory = memoryPtr.get(0);
            long mappedBase = 0L;
            if (mapped) {
               PointerBuffer mappedPtr = stack.mallocPointer(1);

               try {
                  VulkanInProcessManager.checkVk(VK10.vkMapMemory(this.device, memory, 0L, size, 0, mappedPtr), "vkMapMemory");
                  mappedBase = mappedPtr.get(0);
               } catch (Throwable throwablex) {
                  VK10.vkFreeMemory(this.device, memory, null);
                  throw throwablex;
               }
            }

            VulkanInProcessManager.MemorySlab memorySlab = new VulkanInProcessManager.MemorySlab(this.device, memoryType, memory, size, mappedBase, mapped);
            this.reservedBytes += size;
            throwable = memorySlab;
         } catch (Throwable var16) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var14) {
                  var16.addSuppressed(var14);
               }
            }

            throw var16;
         }

         if (stack != null) {
            stack.close();
         }

         return throwable;
      }

      private synchronized void free(VulkanInProcessManager.MemoryAllocation allocation) {
         if (allocation != null && !allocation.freed) {
            allocation.freed = true;
            if (allocation.dedicated) {
               if (allocation.mappedBase != 0L) {
                  VK10.vkUnmapMemory(this.device, allocation.memory);
               }

               VK10.vkFreeMemory(this.device, allocation.memory, null);
               this.reservedBytes = Math.max(0L, this.reservedBytes - allocation.size);
            } else {
               allocation.slab.free(allocation.offset, allocation.size);
            }
         }
      }

      private synchronized VulkanResidencyManager.TrimResult trimFreeSlabs(VulkanResidencyManager.TrimLevel trimLevel) {
         Map<String, Integer> retained = new LinkedHashMap<>();
         long slabsFreed = 0L;
         long bytesFreed = 0L;
         Iterator<VulkanInProcessManager.MemorySlab> iterator = this.slabs.iterator();

         while (iterator.hasNext()) {
            VulkanInProcessManager.MemorySlab slab = iterator.next();
            if (slab.isCompletelyFree() && slab.canTrim(trimLevel)) {
               String key = slab.memoryType + ":" + slab.mapped;
               int kept = retained.getOrDefault(key, 0);
               if (kept >= trimLevel.keepFreeSlabsPerClass()) {
                  slab.destroy();
                  this.reservedBytes = Math.max(0L, this.reservedBytes - slab.size);
                  slabsFreed++;
                  bytesFreed += slab.size;
                  iterator.remove();
               } else {
                  retained.put(key, kept + 1);
               }
            }
         }

         return VulkanResidencyManager.TrimResult.of(0L, 0L, slabsFreed, bytesFreed);
      }

      private synchronized long reservedBytes() {
         return this.reservedBytes;
      }

      private synchronized int slabCount() {
         return this.slabs.size();
      }

      private synchronized void destroy() {
         for (VulkanInProcessManager.MemorySlab slab : this.slabs) {
            slab.destroy();
         }

         this.slabs.clear();
         this.reservedBytes = 0L;
      }
   }

   private static final class VulkanThreadFactory implements ThreadFactory {
      @Override
      public Thread newThread(Runnable runnable) {
         return LwjglRuntimeTuning.newDaemonThread(runnable, "Quantified-Vulkan", LwjglRuntimeTuning.gpuThreadStackSizeKb());
      }
   }

   private enum WorkloadProfile {
      BANDWIDTH,
      COMPUTE_DENSE,
      REDUCTION;
   }

   private record WorkspaceLease(VulkanInProcessManager.DispatchWorkspacePool pool, VulkanInProcessManager.DispatchWorkspace workspace)
      implements AutoCloseable {
      @Override
      public void close() {
         this.pool.release(this.workspace);
      }
   }
}
