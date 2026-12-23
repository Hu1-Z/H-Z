package org.admany.quantified.core.common.opencl.core;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.admany.quantified.core.common.async.core.AsyncManager;
import org.admany.quantified.core.common.config.MultithreadingConfig;
import org.admany.quantified.core.common.dev.DeveloperOverlayManager;
import org.admany.quantified.core.common.opencl.cache.TieredGpuCache;
import org.admany.quantified.core.common.opencl.gpu.AsyncProbeScheduler;
import org.admany.quantified.core.common.opencl.gpu.GPUDetector;
import org.admany.quantified.core.common.opencl.gpu.GPUMonitor;
import org.admany.quantified.core.common.opencl.gpu.HardwareDetector;
import org.admany.quantified.core.common.opencl.task.OpenCLTaskManager;
import org.admany.quantified.core.common.opencl.task.OpenCLTestTask;
import org.admany.quantified.core.common.opencl.util.CLDataUtil;
import org.admany.quantified.core.common.opencl.util.NativeLibraryExtractor;
import org.admany.quantified.core.common.util.LwjglRuntimeTuning;

public final class OpenCLManager {
   private static final Logger LOGGER = Logger.getLogger(OpenCLManager.class.getName());
   private static final AtomicBoolean initialized = new AtomicBoolean(false);
   private static volatile OpenCLContext context;
   private static volatile GPUMonitor monitor;
   private static volatile GPUDetector.GPUCapabilities capabilities;
   private static volatile TieredGpuCache tieredCache;
   private static volatile OpenCLManager.RuntimeStatus lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed("OpenCL not initialized");
   private static final CopyOnWriteArrayList<Runnable> availabilityListeners = new CopyOnWriteArrayList<>();
   private static final AtomicBoolean availabilityAnnounced = new AtomicBoolean(false);
   private static final ExecutorService probeExecutor = Executors.newSingleThreadExecutor(
      r -> LwjglRuntimeTuning.newDaemonThread(r, "Quantified-OpenCL-Probe", LwjglRuntimeTuning.gpuThreadStackSizeKb())
   );
   private static final Object probeMutex = new Object();
   private static final AtomicReference<String> forcedDeviceId = new AtomicReference<>(null);

   private OpenCLManager() {
   }

   public static void initialize() {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed("GPU acceleration disabled in configuration");
         DeveloperOverlayManager.recordApiLog("[OpenCL] Init skipped - GPU acceleration disabled in config");
      } else if (!initialized.compareAndSet(false, true)) {
         LOGGER.fine("OpenCL acceleration already initialized");
         DeveloperOverlayManager.recordApiLog("[OpenCL] Already initialized");
         if (hasExecutableRuntime()) {
            lastRuntimeStatus = OpenCLManager.RuntimeStatus.available();
            notifyAvailabilityListeners();
         }
      } else {
         NativeLibraryExtractor.extractAndSetLibraryPath();
         AsyncProbeScheduler.scheduleBackgroundProbe();
         LOGGER.fine("OpenCL acceleration scheduled for background probe (deferred initialization)");
         DeveloperOverlayManager.recordApiLog("[OpenCL] Background probe scheduled");
         lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed("Background probe pending");
      }
   }

   public static boolean isAvailable() {
      return initialized.get() && capabilities != null && capabilities.supported() && context != null && context.isHealthy() && monitor != null;
   }

   public static boolean hasExecutableRuntime() {
      return isAvailable() || OpenCLIsolatedExecutor.canExecute();
   }

   public static String executableDeviceName() {
      GPUMonitor currentMonitor = monitor;
      if (currentMonitor != null) {
         GPUMonitor.GPUStatus status = currentMonitor.getStatus();
         if (status != null && status.deviceName() != null && !status.deviceName().isBlank()) {
            return status.deviceName();
         }
      }

      OpenCLRuntime.ProbeSnapshot probe = OpenCLRuntime.cachedProbeSnapshot();
      if (probe != null && !probe.devices().isEmpty()) {
         String name = probe.devices().get(0).name();
         return name == null ? "" : name;
      } else {
         return "";
      }
   }

   public static void registerAvailabilityListener(Runnable listener) {
      if (listener != null) {
         availabilityListeners.add(listener);
         if (hasExecutableRuntime()) {
            try {
               listener.run();
            } catch (Throwable var2) {
            }
         }
      }
   }

   public static void cachePut(String modId, String key, ByteBuffer data) {
      TieredGpuCache cache = tieredCache;
      if (cache != null) {
         cache.put(modId, key, data);
      }
   }

   public static TieredGpuCache.CacheHit cacheGet(String modId, String key) {
      TieredGpuCache cache = tieredCache;
      return cache != null ? cache.get(modId, key) : TieredGpuCache.CacheHit.miss();
   }

   public static boolean cacheHas(String modId, String key) {
      TieredGpuCache cache = tieredCache;
      return cache != null && cache.has(modId, key);
   }

   public static long cacheVramUsageBytes() {
      TieredGpuCache cache = tieredCache;
      return cache != null ? cache.getVramUsageBytes() : 0L;
   }

   public static long activeTaskVramBytes() {
      GPUMonitor current = monitor;
      return current != null ? current.estimatedActiveVramBytes() : 0L;
   }

   public static int activeTaskComputeUnits() {
      GPUMonitor current = monitor;
      return current != null ? current.activeComputeUnits() : 0;
   }

   public static long lastTaskActivityMs() {
      GPUMonitor current = monitor;
      return current != null ? current.lastTaskActivityMs() : 0L;
   }

   public static void cacheRemove(String modId, String key) {
      TieredGpuCache cache = tieredCache;
      if (cache != null) {
         cache.remove(modId, key);
      }
   }

   public static CompletableFuture<Boolean> forceProbe() {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed("GPU acceleration disabled in configuration");
         return CompletableFuture.completedFuture(false);
      } else {
         return hasCachedExecutableProbe() ? CompletableFuture.completedFuture(true) : CompletableFuture.supplyAsync(() -> {
            try {
               return performProbe(OpenCLManager.ProbeOptions.standard(), getPreferredDeviceId());
            } catch (Throwable t) {
               String failureMsg = "Failed to initialize OpenCL acceleration: " + t.getMessage();
               LOGGER.log(Level.WARNING, "Force probe: " + failureMsg, t);
               DeveloperOverlayManager.recordApiLog("[OpenCL] Init exception - " + failureMsg);
               cleanupAfterFailure();
               lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed(failureMsg);
               return false;
            }
         }, probeExecutor);
      }
   }

   public static boolean forceProbeSynchronous() {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed("GPU acceleration disabled in configuration");
         return false;
      }

      if (hasCachedExecutableProbe()) {
         return true;
      }

      try {
         return performProbe(OpenCLManager.ProbeOptions.standard(), getPreferredDeviceId());
      } catch (Throwable t) {
         String failureMsg = "Failed to initialize OpenCL acceleration: " + t.getMessage();
         LOGGER.log(Level.WARNING, "Force probe: " + failureMsg, t);
         DeveloperOverlayManager.recordApiLog("[OpenCL] Init exception - " + failureMsg);
         cleanupAfterFailure();
         lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed(failureMsg);
         return false;
      }
   }

   private static boolean performProbe(OpenCLManager.ProbeOptions options, String preferredDeviceId) throws Exception {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed("GPU acceleration disabled in configuration");
         return false;
      }

      OpenCLRuntime.AvailabilitySnapshot runtime = OpenCLRuntime.snapshot();
      if (!runtime.available()) {
         OpenCLRuntime.ProbeSnapshot probeSnapshot = OpenCLRuntime.probeSnapshot();
         if (probeSnapshot.success() && !probeSnapshot.devices().isEmpty()) {
            OpenCLRuntime.ProbeDeviceInfo device = probeSnapshot.devices().get(0);
            if (OpenCLIsolatedExecutor.warmup()) {
               lastRuntimeStatus = OpenCLManager.RuntimeStatus.available();
               notifyAvailabilityListeners();
               LOGGER.info("Force probe: isolated OpenCL acceleration initialized successfully for: " + device.name());
               if (options.recordOverlayLogs()) {
                  DeveloperOverlayManager.recordApiLog("[OpenCL] Isolated acceleration ready - " + device.name());
               }

               return true;
            } else {
               String isolatedFailure = OpenCLIsolatedExecutor.failureReason();
               String failureMsg = "Isolated OpenCL runtime failed for "
                  + device.vendor()
                  + " "
                  + device.name()
                  + ": "
                  + (isolatedFailure == null ? "context creation failed" : isolatedFailure);
               lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed(failureMsg);
               if (options.recordOverlayLogs()) {
                  DeveloperOverlayManager.recordApiLog("[OpenCL] " + failureMsg);
               }

               return false;
            }
         } else {
            String reason = runtime.failureReason() != null ? runtime.failureReason() : "OpenCL runtime unavailable";
            String failureMsg = "OpenCL runtime unavailable: " + reason + " (binding: " + OpenCLRuntime.getBindingName() + ")";
            LOGGER.fine("Force probe: " + failureMsg);
            if (options.recordOverlayLogs()) {
               DeveloperOverlayManager.recordApiLog("[OpenCL] Probe skipped - " + failureMsg);
            }

            lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed(failureMsg);
            return false;
         }
      } else {
         HardwareDetector.HardwareStatus status = HardwareDetector.detailedDetect();
         capabilities = GPUDetector.detectCapabilities(preferredDeviceId);
         if (!status.isOpenCLAvailable() || !status.isGPUAvailable()) {
            String failureMsg = String.format(
               "OpenCL/GPU not available: OpenCL=%.0f%%, GPU=%.0f%%. Context test: %s",
               status.getOpenCLConfidence() * 100.0,
               status.getGPUConfidence() * 100.0,
               status.getDetectionResults().contextCreationSuccessful ? "passed" : "failed"
            );
            LOGGER.fine("Force probe: " + failureMsg);
            if (options.recordOverlayLogs()) {
               DeveloperOverlayManager.recordApiLog("[OpenCL] Probe failed - " + failureMsg);
            }

            lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed(failureMsg);
            return false;
         } else if (!OpenCLRuntime.ensureInitialised()) {
            String failureMsg = "OpenCL runtime failed to initialize: " + OpenCLRuntime.lastError();
            LOGGER.warning("Force probe: " + failureMsg);
            if (options.recordOverlayLogs()) {
               DeveloperOverlayManager.recordApiLog("[OpenCL] Runtime init failed - " + failureMsg);
            }

            lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed(failureMsg);
            return false;
         } else {
            monitor = GPUMonitor.getInstance();
            monitor.configure(capabilities.device().vramBytes(), capabilities.device().computeUnits(), capabilities.device().name());
            monitor.start();

            try {
               monitor.refreshNow();
            } catch (Throwable var7) {
            }

            context = OpenCLContext.create(capabilities);
            OpenCLTaskManager.initializeThrottle(monitor);
            tieredCache = new TieredGpuCache(monitor, context, () -> capabilities);
            OpenCLTaskManager.setDependencies(monitor, context, tieredCache);
            lastRuntimeStatus = OpenCLManager.RuntimeStatus.available();
            notifyAvailabilityListeners();
            if (options.runTestTask()) {
               runTestTask(options.quietTest());
            }

            LOGGER.info("Force probe: OpenCL acceleration initialized successfully for: " + capabilities.device().name());
            if (options.recordOverlayLogs()) {
               DeveloperOverlayManager.recordApiLog("[OpenCL] Acceleration ready - " + capabilities.device().name());
            }

            return true;
         }
      }
   }

   private static boolean hasCachedExecutableProbe() {
      return hasExecutableRuntime();
   }

   private static void runTestTask(boolean quiet) {
      try {
         if (!AsyncManager.isInitialised()) {
            return;
         }

         OpenCLTestTask testTask = OpenCLTestTask.create("quantified.core", "OpenCL Test", System.nanoTime(), quiet).build();
         submitTask(testTask).thenAccept(result -> {
            if (!quiet) {
               if (result != null && result.startsWith("PASSED")) {
                  LOGGER.info("OpenCL test task succeeded");
                  DeveloperOverlayManager.recordApiLog("[OpenCL] Test SUCCEEDED");
               } else {
                  LOGGER.warning("OpenCL test task failed: " + result);
                  DeveloperOverlayManager.recordApiLog("[OpenCL] Test FAILED - " + result);
               }
            }
         }).exceptionally(throwable -> {
            if (!quiet) {
               LOGGER.warning("OpenCL test task exception: " + throwable.getMessage());
            }

            return null;
         });
      } catch (Exception e) {
         if (!quiet) {
            LOGGER.warning("Failed to create/run OpenCL test task: " + e.getMessage());
         }
      }
   }

   public static void switchDevice(String preferredDeviceId) {
      if (!MultithreadingConfig.isGpuAccelerationEnabled()) {
         forcedDeviceId.set(null);
         cleanupAfterFailure();
         lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed("GPU acceleration disabled in configuration");
         DeveloperOverlayManager.recordApiLog("[OpenCL] Switch skipped - GPU acceleration disabled in config");
      } else {
         CompletableFuture.runAsync(() -> {
            synchronized (probeMutex) {
               try {
                  if (preferredDeviceId != null && !preferredDeviceId.isBlank() && !"auto".equalsIgnoreCase(preferredDeviceId.trim())) {
                     forcedDeviceId.set(preferredDeviceId.trim());
                  } else {
                     forcedDeviceId.set(null);
                  }

                  cleanupAfterFailure();
                  initialized.set(true);
                  boolean ready = performProbe(OpenCLManager.ProbeOptions.switching(), preferredDeviceId);
                  String deviceName = capabilities != null && capabilities.device() != null ? capabilities.device().name() : "Unknown GPU";
                  boolean ok = ready && runSwitchTest(deviceName);
                  if (!ok) {
                     cleanupAfterFailure();
                     lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed("OpenCL test failed after GPU switch");
                  }

                  recordSwitchLog(deviceName, ok);
               } catch (Throwable t) {
                  String deviceName = capabilities != null && capabilities.device() != null ? capabilities.device().name() : "Unknown GPU";
                  cleanupAfterFailure();
                  lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed("OpenCL switch failed: " + t.getMessage());
                  recordSwitchLog(deviceName, false);
               }
            }
         }, probeExecutor);
      }
   }

   private static boolean runSwitchTest(String deviceName) {
      try {
         if (!AsyncManager.isInitialised()) {
            OpenCLTestTask testTask = OpenCLTestTask.create("quantified.core", "OpenCL Switch Test", System.nanoTime(), true).build();
            String result = testTask.executeOnGPU(context);
            return result != null && result.startsWith("PASSED");
         } else {
            OpenCLTestTask testTask = OpenCLTestTask.create("quantified.core", "OpenCL Switch Test", System.nanoTime(), true).build();
            String result = submitTask(testTask).get(12L, TimeUnit.SECONDS);
            return result != null && result.startsWith("PASSED");
         }
      } catch (Exception e) {
         LOGGER.warning("OpenCL switch test failed on " + deviceName + ": " + e.getMessage());
         return false;
      }
   }

   private static void recordSwitchLog(String deviceName, boolean success) {
      String status = success ? "SUCCEEDED" : "FAILED";
      DeveloperOverlayManager.recordApiLog("[OpenCL] Switched to " + deviceName + " - " + status);
   }

   private static String getPreferredDeviceId() {
      String forced = forcedDeviceId.get();
      if (forced != null && !forced.isBlank() && !"auto".equalsIgnoreCase(forced.trim())) {
         return forced.trim();
      }

      MultithreadingConfig.Config cfg = MultithreadingConfig.CONFIG;
      return cfg != null ? cfg.openclDeviceId : null;
   }

   public static OpenCLManager.RuntimeStatus runtimeStatus() {
      return hasExecutableRuntime() ? OpenCLManager.RuntimeStatus.available() : lastRuntimeStatus;
   }

   public static <T> CompletableFuture<T> submitTask(OpenCLTask<T> task) {
      return OpenCLTaskManager.submitTask(task);
   }

   public static void shutdown() {
      cleanupAfterFailure();
      initialized.set(false);
      AsyncProbeScheduler.reset();
      OpenCLTaskManager.setDependencies(null, null, null);
      lastRuntimeStatus = OpenCLManager.RuntimeStatus.failed("OpenCL shutdown");
      availabilityAnnounced.set(false);
      LOGGER.fine("OpenCL acceleration shutdown");
   }

   public static void clearGPUCaches() {
      TieredGpuCache cache = tieredCache;
      if (cache != null) {
         cache.clear();
      }

      evictBufferPool(true);
      if (monitor != null) {
         monitor.clearMemoryTracking();
         DeveloperOverlayManager.recordApiLog("[OpenCL] GPU memory tracking cleared");
      }
   }

   public static GPUMonitor.GPUStatus getGPUStatus() {
      GPUMonitor.GPUStatus status = monitor != null ? monitor.getStatus() : null;
      if (status != null
         && status.totalVramBytes() > 0L
         && !OpenCLTaskManager.isInVramPressureCooldown()
         && (double)status.usedVramBytes() / status.totalVramBytes() >= 0.9) {
         OpenCLTaskManager.handleVramSaturation("monitor poll threshold");
      }

      return status;
   }

   public static void handleVramSaturation() {
      OpenCLTaskManager.handleVramSaturation();
   }

   public static void handleVramSaturation(String cause) {
      OpenCLTaskManager.handleVramSaturation(cause);
   }

   public static boolean isInVramPressureCooldown() {
      return OpenCLTaskManager.isInVramPressureCooldown();
   }

   public static void updateDeviceName(String name) {
      if (MultithreadingConfig.isGpuAccelerationEnabled()) {
         if (monitor != null) {
            monitor.updateDeviceName(name);
         }

         if (!isAvailable()) {
            AsyncProbeScheduler.triggerRendererProbe(name);
         }
      }
   }

   public static boolean canAcceptTask(OpenCLTask<?> task) {
      return MultithreadingConfig.isGpuAccelerationEnabled() && OpenCLTaskManager.canAcceptTask(task);
   }

   public static <T> CompletableFuture<T> executeOnGpu(OpenCLTask<T> task) {
      return OpenCLTaskManager.executeOnGpu(task);
   }

   public static void evictBufferPool(boolean aggressive) {
      OpenCLContext current = context;
      if (current != null) {
         current.trimBufferPool(aggressive);
      }
   }

   private static void cleanupAfterFailure() {
      TieredGpuCache cache = tieredCache;
      if (cache != null) {
         try {
            cache.shutdown();
         } catch (Throwable var4) {
         }

         tieredCache = null;
      }

      OpenCLTaskManager.setDependencies(null, null, null);
      if (monitor != null) {
         try {
            monitor.stop();
         } catch (Throwable var3) {
         }

         monitor = null;
      }

      if (context != null) {
         try {
            context.close();
         } catch (Throwable var2) {
         }

         context = null;
      }

      capabilities = null;
      OpenCLRuntime.destroy();
      availabilityAnnounced.set(false);
   }

   private static void notifyAvailabilityListeners() {
      if (hasExecutableRuntime()) {
         if (availabilityAnnounced.compareAndSet(false, true)) {
            for (Runnable listener : availabilityListeners) {
               try {
                  listener.run();
               } catch (Throwable var3) {
               }
            }
         }
      }
   }

   public static ByteBuffer createStructuredBuffer(OpenCLContext ctx, Map<String, Object> dataMap) {
      return CLDataUtil.createKernelBuffer(ctx, dataMap);
   }

   public static ByteBuffer createComputeStructuredBuffer(OpenCLContext ctx, long size, long flags) {
      return CLDataUtil.createComputeBuffer(ctx, size, flags);
   }

   public static class CLBuffer implements AutoCloseable {
      private final long bufferHandle;
      private final long sizeBytes;
      private final OpenCLContext context;
      private volatile boolean inUse = false;
      private volatile long lastUsed = System.nanoTime();
      private volatile int referenceCount = 1;
      private final Object bufferMutex = new Object();

      public static OpenCLManager.CLBuffer create(OpenCLContext context, long flags, long sizeBytes) {
         if (context != null && context.isHealthy()) {
            long bufferHandle = context.createBuffer(flags, sizeBytes);
            if (bufferHandle == 0L) {
               throw new IllegalStateException("Failed to create OpenCL buffer");
            } else {
               return new OpenCLManager.CLBuffer(bufferHandle, sizeBytes, context);
            }
         } else {
            throw new IllegalStateException("OpenCL context not available");
         }
      }

      public static OpenCLManager.CLBuffer createReadWrite(OpenCLContext context, long sizeBytes) {
         return create(context, 1L, sizeBytes);
      }

      private CLBuffer(long bufferHandle, long sizeBytes, OpenCLContext context) {
         this.bufferHandle = bufferHandle;
         this.sizeBytes = sizeBytes;
         this.context = context;
      }

      public void markInUse() {
         synchronized (this.bufferMutex) {
            this.inUse = true;
            this.lastUsed = System.nanoTime();
         }
      }

      public void markFree() {
         synchronized (this.bufferMutex) {
            this.inUse = false;
            this.lastUsed = System.nanoTime();
         }
      }

      public void retain() {
         synchronized (this.bufferMutex) {
            this.referenceCount++;
         }
      }

      public void release() {
         synchronized (this.bufferMutex) {
            if (--this.referenceCount <= 0) {
               this.close();
            }
         }
      }

      public void write(ByteBuffer data, boolean blocking) {
         this.write(data, 0L, blocking);
      }

      public void write(ByteBuffer data, long offset, boolean blocking) {
         if (data.remaining() + offset > this.sizeBytes) {
            throw new IllegalArgumentException("Data size exceeds buffer capacity");
         }

         this.context.enqueueWriteBuffer(this.bufferHandle, blocking, offset, data.remaining(), data);
         this.lastUsed = System.nanoTime();
      }

      public void read(ByteBuffer dest, boolean blocking) {
         this.read(dest, 0L, blocking);
      }

      public void read(ByteBuffer dest, long offset, boolean blocking) {
         if (dest.remaining() + offset > this.sizeBytes) {
            throw new IllegalArgumentException("Read size exceeds buffer capacity");
         }

         this.context.enqueueReadBuffer(this.bufferHandle, blocking, offset, dest.remaining(), dest);
         this.lastUsed = System.nanoTime();
      }

      public long getBufferHandle() {
         return this.bufferHandle;
      }

      public long getSize() {
         return this.sizeBytes;
      }

      public boolean isInUse() {
         synchronized (this.bufferMutex) {
            return this.inUse;
         }
      }

      public long getLastUsed() {
         synchronized (this.bufferMutex) {
            return this.lastUsed;
         }
      }

      public int getReferenceCount() {
         synchronized (this.bufferMutex) {
            return this.referenceCount;
         }
      }

      public boolean isValid() {
         return this.bufferHandle != 0L && this.context != null && this.context.isHealthy();
      }

      @Override
      public void close() {
         synchronized (this.bufferMutex) {
            if (this.bufferHandle != 0L) {
               try {
                  this.context.releaseBuffer(this.bufferHandle);
               } catch (Exception var4) {
               }
            }

            this.inUse = false;
            this.referenceCount = 0;
         }
      }
   }

   public static class PredictiveBufferCache {
      private final Map<Long, List<OpenCLManager.CLBuffer>> sizeBuckets = new ConcurrentHashMap<>();
      private final GPUMonitor monitor;
      private final OpenCLContext context;
      private final long maxMemory;
      private final Object cacheMutex = new Object();

      public PredictiveBufferCache(GPUMonitor monitor, OpenCLContext context, long maxMemory) {
         this.monitor = monitor;
         this.context = context;
         this.maxMemory = maxMemory;
      }

      public OpenCLManager.CLBuffer getOrCreate(long sizeBytes) {
         synchronized (this.cacheMutex) {
            List<OpenCLManager.CLBuffer> bucket = this.sizeBuckets.computeIfAbsent(sizeBytes, k -> new ArrayList<>());

            for (OpenCLManager.CLBuffer buf : bucket) {
               if (!buf.isInUse()) {
                  buf.markInUse();
                  return buf;
               }
            }

            if (this.shouldSpillToDisk(sizeBytes)) {
               return null;
            }

            OpenCLManager.CLBuffer newBuf = OpenCLManager.CLBuffer.createReadWrite(this.context, sizeBytes);
            bucket.add(newBuf);
            newBuf.markInUse();
            return newBuf;
         }
      }

      public void release(OpenCLManager.CLBuffer buffer) {
         synchronized (this.cacheMutex) {
            buffer.markFree();
            if (this.getTotalMemoryUsage() > this.maxMemory * 0.9) {
               this.evictLRU();
            }
         }
      }

      private boolean shouldSpillToDisk(long sizeBytes) {
         if (this.monitor == null) {
            return false;
         }

         GPUMonitor.GPUStatus status = this.monitor.getStatus();
         long currentUsage = status != null ? status.usedVramBytes() : 0L;
         return currentUsage + sizeBytes > this.maxMemory * 0.8;
      }

      private void evictLRU() {
         long[] freed = new long[]{0L};
         this.sizeBuckets.values().forEach(bucket -> bucket.removeIf(buf -> {
            if (!buf.isInUse() && buf.getLastUsed() < System.nanoTime() - 60000000000L) {
               freed[0] += buf.getSize();
               return true;
            } else {
               return false;
            }
         }));
         OpenCLManager.LOGGER.fine("Evicted buffers, freed " + freed[0] + " bytes");
      }

      private long getTotalMemoryUsage() {
         return this.sizeBuckets.values().stream().flatMap(Collection::stream).mapToLong(OpenCLManager.CLBuffer::getSize).sum();
      }
   }

   private record ProbeOptions(boolean recordOverlayLogs, boolean runTestTask, boolean quietTest) {
      private static OpenCLManager.ProbeOptions standard() {
         return new OpenCLManager.ProbeOptions(true, true, false);
      }

      private static OpenCLManager.ProbeOptions switching() {
         return new OpenCLManager.ProbeOptions(false, false, true);
      }
   }

   public static class RuntimeStatus {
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

      public static OpenCLManager.RuntimeStatus available() {
         return new OpenCLManager.RuntimeStatus(true, null);
      }

      public static OpenCLManager.RuntimeStatus failed(String reason) {
         return new OpenCLManager.RuntimeStatus(false, reason);
      }
   }
}
