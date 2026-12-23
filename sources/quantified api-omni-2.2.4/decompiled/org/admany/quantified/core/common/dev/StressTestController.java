package org.admany.quantified.core.common.dev;

import java.time.Duration;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.admany.quantified.core.common.cache.CacheManager;
import org.admany.quantified.core.common.cache.interfaces.ThreadSafeCache;
import org.admany.quantified.core.common.opencl.core.OpenCLManager;
import org.admany.quantified.core.common.opencl.task.FluidAdvectionTask;
import org.admany.quantified.core.common.opencl.task.HistogramTask;

public final class StressTestController {
   private static final Logger LOGGER = Logger.getLogger(StressTestController.class.getName());
   private static final ScheduledExecutorService EXECUTOR = Executors.newSingleThreadScheduledExecutor(r -> {
      Thread thread = new Thread(r, "quantified-stress");
      thread.setDaemon(true);
      return thread;
   });
   private static volatile int stressPoolSize = Math.max(1, Runtime.getRuntime().availableProcessors() - 1);
   private static volatile ExecutorService stressPool = Executors.newFixedThreadPool(stressPoolSize, r -> {
      Thread t = new Thread(r, "quantified-stress-worker");
      t.setDaemon(true);
      return t;
   });
   private static volatile int cpuChunkMs = 40;
   private static final AtomicBoolean enabled = new AtomicBoolean(false);
   private static final AtomicReference<StressTestController.StressTestProfile> profile = new AtomicReference<>(
      StressTestController.StressTestProfile.CPU_HEAVY
   );
   private static ScheduledFuture<?> stressTask;
   private static final Random RANDOM = new Random();
   private static final AtomicLong lastInjectionMs = new AtomicLong(0L);
   private static final AtomicLong cycleCount = new AtomicLong(0L);
   private static final AtomicLong networkTestPacketsSent = new AtomicLong();
   private static final AtomicLong networkTestPacketsReceived = new AtomicLong();
   private static final AtomicLong networkTestBytesTransferred = new AtomicLong();
   private static final AtomicLong gpuTestComputationCount = new AtomicLong();
   private static final AtomicLong cpuTestComputationCount = new AtomicLong();
   private static final AtomicLong taskIdCounter = new AtomicLong(0L);
   private static volatile ThreadSafeCache<String, byte[]> stressCache;
   private static final long MANUAL_PROFILE_DURATION_MS = 10000L;

   private StressTestController() {
   }

   public static synchronized void setEnabled(boolean enable) {
      if (enable != enabled.get()) {
         enabled.set(enable);
         if (enable) {
            stressTask = EXECUTOR.scheduleAtFixedRate(StressTestController::injectLoad, 1L, 1L, TimeUnit.SECONDS);
            String msg = "Developer stress-test task generator enabled using profile " + profile.get().configKey();
            LOGGER.info(() -> msg);
            DeveloperOverlayManager.recordApiLog("[Quantified] " + msg);
         } else if (stressTask != null) {
            stressTask.cancel(false);
            stressTask = null;
            String msg = "Developer stress-test task generator disabled";
            LOGGER.info(msg);
            DeveloperOverlayManager.recordApiLog("[Quantified] " + msg);
         }

         if (!enable) {
            cycleCount.set(0L);
            lastInjectionMs.set(0L);
            gpuTestComputationCount.set(0L);
            cpuTestComputationCount.set(0L);
            networkTestPacketsSent.set(0L);
            networkTestPacketsReceived.set(0L);
            networkTestBytesTransferred.set(0L);
            taskIdCounter.set(0L);
         }
      }
   }

   public static synchronized void shutdown() {
      if (stressTask != null) {
         stressTask.cancel(false);
         stressTask = null;
      }

      try {
         ExecutorService pool = stressPool;
         if (pool != null) {
            pool.shutdownNow();
         }
      } catch (Throwable t) {
         LOGGER.log(Level.FINE, "Failed to shutdown stress pool", t);
      }

      try {
         EXECUTOR.shutdownNow();
      } catch (Throwable t) {
         LOGGER.log(Level.FINE, "Failed to shutdown executor", t);
      }
   }

   private static void injectLoad() {
      if (enabled.get()) {
         runProfileInjection(profile.get(), true);
      }
   }

   public static void runOnce() {
      EXECUTOR.execute(() -> runManualSweep(10000L));
   }

   private static void runProfileInjection(StressTestController.StressTestProfile activeProfile, boolean recordCycle) {
      try {
         switch (activeProfile) {
            case CPU_HEAVY:
               injectCpuLoad();
               break;
            case GPU_TEST:
               injectGpuTestLoad();
               break;
            case CACHE_PRESSURE:
               injectCacheLoad();
               break;
            case NETWORK_TEST:
               injectNetworkLoad();
         }

         if (DeveloperFeatures.isTimelineEnabled()) {
            DeveloperOverlayManager.recordTimelineEvent(
               new DeveloperOverlayManager.TimelineEvent(
                  System.currentTimeMillis(),
                  DeveloperOverlayManager.TimelineEventType.STRESS_TEST,
                  "Injected synthetic load profile " + activeProfile.configKey(),
                  0,
                  0.0,
                  0.0,
                  0.0,
                  "quantified"
               )
            );
         }

         if (recordCycle) {
            cycleCount.incrementAndGet();
         }

         lastInjectionMs.set(System.currentTimeMillis());
      } catch (Throwable throwable) {
         LOGGER.log(Level.WARNING, "Stress-test injection failed", throwable);
      }
   }

   private static void runManualSweep(long perProfileMs) {
      boolean anyRun = false;

      for (StressTestController.StressTestProfile sweepProfile : StressTestController.StressTestProfile.values()) {
         long endAt = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(perProfileMs);
         boolean injected = false;

         while (System.nanoTime() < endAt) {
            runProfileInjection(sweepProfile, false);
            injected = true;

            try {
               Thread.sleep(1000L);
            } catch (InterruptedException interrupted) {
               Thread.currentThread().interrupt();
               return;
            }
         }

         if (injected) {
            anyRun = true;
         }
      }

      if (anyRun) {
         cycleCount.incrementAndGet();
         lastInjectionMs.set(System.currentTimeMillis());
      }
   }

   public static StressTestController.StressTestProfile getProfile() {
      return profile.get();
   }

   public static void setProfile(StressTestController.StressTestProfile newProfile) {
      StressTestController.StressTestProfile previous = profile.getAndSet(newProfile);
      if (previous != newProfile) {
         String msg = "Developer stress-test profile switched from " + previous.configKey() + " to " + newProfile.configKey();
         LOGGER.info(() -> msg);
         DeveloperOverlayManager.recordApiLog("[Quantified] " + msg);
      }
   }

   public static long lastInjectionTimestamp() {
      return lastInjectionMs.get();
   }

   public static long cycleCount() {
      return cycleCount.get();
   }

   public static long gpuTestComputationCount() {
      return gpuTestComputationCount.get();
   }

   public static long cpuTestComputationCount() {
      return cpuTestComputationCount.get();
   }

   public static long networkTestPacketsSent() {
      return networkTestPacketsSent.get();
   }

   public static long networkTestPacketsReceived() {
      return networkTestPacketsReceived.get();
   }

   public static long networkTestBytesTransferred() {
      return networkTestBytesTransferred.get();
   }

   public static synchronized void clearStressCache() {
      ThreadSafeCache<String, byte[]> cache = stressCache;
      if (cache != null) {
         long clearedEntries = cache.size();
         cache.invalidateAll();
         String msg = "Stress test cache cleared: removed " + clearedEntries + " entries";
         LOGGER.info(msg);
         DeveloperOverlayManager.recordApiLog("[Quantified] " + msg);
      }
   }

   private static Integer heavyCompute() {
      double value = 0.0;

      for (int i = 0; i < 20000; i++) {
         value += Math.sin(i) * Math.cos(i / 2.0);
      }

      return (int)value;
   }

   private static void doCpuWorkChunk(long durationMs) {
      long end = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(durationMs);
      double v = 0.0;

      while (System.nanoTime() < end) {
         v += Math.sin(System.nanoTime() & 4095L) * Math.cos(v + (System.nanoTime() & 2047L));
         if ((int)v % 1024 == 0) {
            Thread.yield();
         }
      }
   }

   private static void injectCpuLoad() {
      for (int i = 0; i < 16; i++) {
         long taskKey = taskIdCounter.incrementAndGet();

         try {
            ExecutorService pool = stressPool;
            if (pool == null) {
               LOGGER.fine(() -> "Stress pool not available, skipping CPU chunk submission");
               return;
            }

            pool.submit(() -> {
               try {
                  doCpuWorkChunk(cpuChunkMs);
                  cpuTestComputationCount.incrementAndGet();
                  LOGGER.finest(() -> "CPU stress task " + taskKey + " completed chunk");
                  DeveloperOverlayManager.recordApiLog("[Quantified] CPU stress task " + taskKey + " completed chunk");
               } catch (Throwable ex) {
                  String msg = "CPU stress task " + taskKey + " failed: " + ex.getClass().getSimpleName() + " -> " + ex.getMessage();
                  LOGGER.fine(() -> msg);
                  DeveloperOverlayManager.recordApiLog("[Quantified] " + msg);
               }
            });
         } catch (Throwable t) {
            LOGGER.log(Level.FINE, "Failed to submit CPU stress task " + taskKey, t);
         }
      }
   }

   public static synchronized void setCpuChunkMs(int ms) {
      if (ms < 10) {
         ms = 10;
      }

      cpuChunkMs = ms;
      String msg = "StressTestController: cpuChunkMs set to " + cpuChunkMs + " ms";
      LOGGER.info(msg);
      DeveloperOverlayManager.recordApiLog("[Quantified] " + msg);
   }

   public static int getCpuChunkMs() {
      return cpuChunkMs;
   }

   public static synchronized void setStressPoolSize(int size) {
      if (size < 1) {
         size = 1;
      }

      if (size != stressPoolSize) {
         ExecutorService old = stressPool;
         stressPoolSize = size;
         stressPool = Executors.newFixedThreadPool(stressPoolSize, r -> {
            Thread t = new Thread(r, "quantified-stress-worker");
            t.setDaemon(true);
            return t;
         });
         String msg = "StressTestController: stressPoolSize resized to " + stressPoolSize;
         LOGGER.info(msg);
         DeveloperOverlayManager.recordApiLog("[Quantified] " + msg);
         if (old != null) {
            try {
               old.shutdownNow();
            } catch (Throwable t) {
               LOGGER.log(Level.FINE, "Failed to shutdown old stress pool", t);
            }
         }
      }
   }

   public static int getStressPoolSize() {
      return stressPoolSize;
   }

   public static long getStressCacheSize() {
      ThreadSafeCache<String, byte[]> cache = stressCache;
      return cache != null ? cache.size() : 0L;
   }

   public static long getTotalCacheSize() {
      return CacheManager.getTotalCacheSize();
   }

   private static void injectGpuTestLoad() {
      LOGGER.fine(() -> "Starting GPU test load injection - submitting 24 GPU tasks");
      if (!OpenCLManager.isAvailable()) {
         LOGGER.fine(() -> "GPU not available, skipping GPU test load injection");
      } else {
         LOGGER.fine(() -> "GPU available, proceeding with task submission");

         for (int i = 0; i < 16; i++) {
            int[] data = RANDOM.ints(2048L, 0, 2048).toArray();
            HistogramTask histogramTask = new HistogramTask.Builder("quantified", "dev_gpu_test_histogram", taskIdCounter.incrementAndGet(), data)
               .bucketCount(64)
               .range(0, 2048)
               .build();

            try {
               OpenCLManager.executeOnGpu(histogramTask).whenComplete((result, throwable) -> {
                  if (throwable != null) {
                     String msgx = "GPU test histogram task completed with error: " + throwable.getMessage();
                     LOGGER.fine(() -> msgx);
                     DeveloperOverlayManager.recordApiLog("[Quantified] " + msgx);
                  } else {
                     gpuTestComputationCount.incrementAndGet();
                     LOGGER.finest(() -> "GPU test histogram task completed successfully");
                  }
               });
            } catch (Throwable t) {
               String msg = "Failed to submit GPU test histogram task: " + t.getMessage();
               LOGGER.fine(() -> msg);
               DeveloperOverlayManager.recordApiLog("[Quantified] " + msg);
            }
         }

         for (int i = 0; i < 8; i++) {
            float[][] grid = new float[32][32];

            for (int y = 0; y < grid.length; y++) {
               for (int x = 0; x < grid[y].length; x++) {
                  grid[y][x] = RANDOM.nextFloat();
               }
            }

            FluidAdvectionTask fluidTask = new FluidAdvectionTask.Builder("quantified", "dev_gpu_test_fluid", taskIdCounter.incrementAndGet(), grid)
               .iterations(6)
               .diffusion(0.18F)
               .timeStep(0.1F)
               .build();

            try {
               OpenCLManager.executeOnGpu(fluidTask).whenComplete((result, throwable) -> {
                  if (throwable != null) {
                     String msgx = "GPU test fluid task completed with error: " + throwable.getMessage();
                     LOGGER.fine(() -> msgx);
                     DeveloperOverlayManager.recordApiLog("[Quantified] " + msgx);
                  } else {
                     gpuTestComputationCount.incrementAndGet();
                     LOGGER.finest(() -> "GPU test fluid task completed successfully");
                  }
               });
            } catch (Throwable t) {
               String msg = "Failed to submit GPU test fluid task: " + t.getMessage();
               LOGGER.fine(() -> msg);
               DeveloperOverlayManager.recordApiLog("[Quantified] " + msg);
            }
         }
      }
   }

   private static void injectCacheLoad() {
      ThreadSafeCache<String, byte[]> cache = stressCache();

      for (int i = 0; i < 200; i++) {
         String key = "dev:" + profile.get().configKey() + ":" + RANDOM.nextInt(100000) + ":" + System.nanoTime() + ":" + i;
         int size = 1024 + RANDOM.nextInt(4096);
         cache.put(key, new byte[size]);
         cache.get(key, k -> new byte[512]);
      }

      if (cache.size() > 5000L) {
         String msg = "Cache pressure test: cache now contains " + cache.size() + " entries (" + cache.size() * 2048L / 1024L + " KB approximate memory usage)";
         LOGGER.fine(() -> msg);
         DeveloperOverlayManager.recordApiLog("[Quantified] " + msg);
      }
   }

   private static void injectNetworkLoad() {
      for (int i = 0; i < 20; i++) {
         networkTestPacketsSent.incrementAndGet();
         if (i % 3 == 0) {
            networkTestPacketsReceived.incrementAndGet();
         }

         networkTestBytesTransferred.addAndGet(1024L);
      }
   }

   private static ThreadSafeCache<String, byte[]> stressCache() {
      ThreadSafeCache<String, byte[]> existing = stressCache;
      if (existing != null) {
         return existing;
      }

      synchronized (StressTestController.class) {
         if (stressCache == null) {
            stressCache = CacheManager.register("quantified.dev.stress", 4096L, Duration.ofMinutes(5L), false);
         }

         return stressCache;
      }
   }

   public enum StressTestProfile {
      CPU_HEAVY("cpu_heavy", "CPU bound worker saturation"),
      GPU_TEST("gpu_test", "Direct GPU stress test bypassing async system"),
      CACHE_PRESSURE("cache_pressure", "Cache thrash and eviction pressure"),
      NETWORK_TEST("network_test", "Network packet traffic generation");

      private final String configKey;
      private final String description;

      StressTestProfile(String configKey, String description) {
         this.configKey = configKey;
         this.description = description;
      }

      public String configKey() {
         return this.configKey;
      }

      public String description() {
         return this.description;
      }

      public static StressTestController.StressTestProfile fromConfigKey(String key) {
         if (key != null && !key.isBlank()) {
            String normalised = key.trim().toLowerCase();
            if (normalised.equals("balanced")) {
               return CPU_HEAVY;
            }

            for (StressTestController.StressTestProfile profile : values()) {
               if (profile.configKey.equals(normalised)) {
                  return profile;
               }
            }

            throw new IllegalArgumentException("Unknown stress profile: " + key);
         } else {
            return CPU_HEAVY;
         }
      }
   }
}
