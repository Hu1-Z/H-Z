package org.admany.quantified.core.common.util;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import org.admany.quantified.api.CacheRequest;
import org.admany.quantified.api.ComputeRequest;
import org.admany.quantified.api.ParallelRequest;
import org.admany.quantified.api.QuantifiedAPI;
import org.admany.quantified.api.builders.QuantifiedCacheBuilder;
import org.admany.quantified.api.builders.QuantifiedHybridBuilder;
import org.admany.quantified.api.builders.QuantifiedNetworkBuilder;
import org.admany.quantified.api.builders.QuantifiedTaskBuilder;
import org.admany.quantified.api.interfaces.ConnectedMod;
import org.admany.quantified.api.interfaces.ModStatistics;
import org.admany.quantified.core.common.cache.CacheManager;
import org.admany.quantified.core.common.cache.interfaces.ThreadSafeCache;
import org.admany.quantified.core.common.network.NetworkManager;
import org.admany.quantified.core.common.network.PacketSerializer;
import org.admany.quantified.core.common.platform.QuantifiedCoreRuntime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConnectedModImpl implements ConnectedMod {
   private static final Logger LOGGER = LoggerFactory.getLogger(ConnectedModImpl.class);
   private final String modId;
   private volatile String version;
   private volatile String displayName;
   private final ConnectedModImpl.ModStatisticsImpl statistics;
   private final ConcurrentMap<String, ThreadSafeCache<String, Object>> caches = new ConcurrentHashMap<>();
   private volatile boolean disconnected = false;
   private static final long ESTIMATED_CACHE_ENTRY_BYTES = 512L;

   public ConnectedModImpl(String modId, String version, String displayName) {
      this.modId = modId;
      this.version = version;
      this.displayName = displayName;
      this.statistics = new ConnectedModImpl.ModStatisticsImpl(modId, version);
   }

   @Override
   public String getModId() {
      return this.modId;
   }

   @Override
   public String getVersion() {
      return this.version;
   }

   @Override
   public String getDisplayName() {
      return this.displayName;
   }

   @Override
   public ModStatistics getStatistics() {
      return this.statistics;
   }

   @Override
   public <T> ComputeRequest<T> compute(String name) {
      return QuantifiedAPI.compute(this.modId, name);
   }

   @Override
   public ParallelRequest parallel(String name) {
      return QuantifiedAPI.parallel(this.modId, name);
   }

   @Override
   public CacheRequest cache(String cacheName) {
      return QuantifiedAPI.cache(this.modId, cacheName);
   }

   public static <R> CompletableFuture<List<R>> submitBatch(
      String batchName, List<TaskScheduler.TaskBatchItem<R>> tasks, Function<TaskScheduler.TaskBatchItem<R>, TaskScheduler.ResourceHint> groupBy
   ) {
      return TaskScheduler.submitBatch("quantified-api", batchName, tasks, groupBy);
   }

   @Override
   public void disconnect() {
      this.disconnected = true;
      this.caches.clear();
   }

   public void updateVersion(String version) {
      this.version = version;
   }

   public void updateDisplayName(String displayName) {
      this.displayName = displayName;
   }

   public void recordTaskSubmitted() {
      this.statistics.recordTaskSubmitted();
   }

   public void recordTaskCompleted(long durationNanos) {
      this.statistics.recordTaskCompleted(durationNanos);
   }

   public void recordTaskFailed() {
      this.statistics.recordTaskFailed();
   }

   public void recordCacheHit() {
      this.statistics.recordCacheHit();
   }

   public void recordCacheMiss() {
      this.statistics.recordCacheMiss();
   }

   public void recordCacheEntryAdded() {
      this.statistics.recordCacheEntryAdded();
   }

   public void recordCacheEntryRemoved() {
      this.statistics.recordCacheEntryRemoved();
   }

   public void updateCacheSize(long size) {
      this.statistics.updateCacheSize(size);
   }

   public void updateCacheStats(long entries, long bytes) {
      this.statistics.updateCacheStats(entries, bytes);
   }

   private void refreshLocalCacheTotals() {
      long totalEntries = 0L;

      for (ThreadSafeCache<String, Object> cache : this.caches.values()) {
         totalEntries += cache.size();
      }

      long totalBytes = totalEntries * 512L;
      this.statistics.updateCacheStats(totalEntries, totalBytes);
   }

   public void recordPacketSent() {
      this.statistics.recordPacketSent();
   }

   public void recordPacketReceived() {
      this.statistics.recordPacketReceived();
   }

   private class CacheBuilderImpl implements QuantifiedCacheBuilder {
      private final String cacheName;
      private Duration ttl = Duration.ofMinutes(5L);
      private long maxSize = 1000L;
      private boolean compression = true;
      private boolean persistence = false;

      public CacheBuilderImpl(String cacheName) {
         this.cacheName = cacheName;
      }

      @Override
      public QuantifiedCacheBuilder ttl(Duration ttl) {
         this.ttl = ttl;
         return this;
      }

      @Override
      public QuantifiedCacheBuilder maxSize(long maxSize) {
         this.maxSize = maxSize;
         return this;
      }

      @Override
      public QuantifiedCacheBuilder compression(boolean enabled) {
         this.compression = enabled;
         return this;
      }

      @Override
      public QuantifiedCacheBuilder persistence(boolean enabled) {
         this.persistence = enabled;
         return this;
      }

      private ThreadSafeCache<String, Object> getOrCreateCache() {
         return ConnectedModImpl.this.caches
            .computeIfAbsent(
               this.cacheName,
               name -> CacheManager.register(ConnectedModImpl.this.modId + "." + name, this.maxSize, this.ttl, false, this.persistence, this.compression)
            );
      }

      @Override
      public <T> T get(String key, Supplier<T> loader) {
         ThreadSafeCache<String, Object> cache = this.getOrCreateCache();
         Object cached = cache.getIfPresent(key);
         if (cached != null) {
            ConnectedModImpl.this.statistics.recordCacheHit();
            return (T)cached;
         } else {
            ConnectedModImpl.this.statistics.recordCacheMiss();
            T value = loader.get();
            cache.put(key, value);
            ConnectedModImpl.this.statistics.recordCacheEntryAdded();
            ConnectedModImpl.this.refreshLocalCacheTotals();
            return value;
         }
      }

      @Override
      public <T> void put(String key, T value) {
         ThreadSafeCache<String, Object> cache = this.getOrCreateCache();
         cache.put(key, value);
         ConnectedModImpl.this.statistics.recordCacheEntryAdded();
         ConnectedModImpl.this.refreshLocalCacheTotals();
      }

      @Override
      public boolean contains(String key) {
         return this.getOrCreateCache().getIfPresent(key) != null;
      }

      @Override
      public void remove(String key) {
         ThreadSafeCache<String, Object> cache = this.getOrCreateCache();
         Object removed = cache.getIfPresent(key);
         if (removed != null) {
            cache.invalidate(key);
            ConnectedModImpl.this.statistics.recordCacheEntryRemoved();
            ConnectedModImpl.this.refreshLocalCacheTotals();
         }
      }

      @Override
      public void clear() {
         ThreadSafeCache<String, Object> cache = ConnectedModImpl.this.caches.remove(this.cacheName);
         if (cache != null) {
            cache.invalidateAll();
            ConnectedModImpl.this.refreshLocalCacheTotals();
         }
      }

      @Override
      public void invalidatePattern(String pattern) {
         this.clear();
      }
   }

   private class HybridBuilderImpl implements QuantifiedHybridBuilder {
      private final String name;
      private Duration timeout = Duration.ofSeconds(30L);
      private Duration ttl = Duration.ofMinutes(5L);
      private long maxSize = 1000L;
      private boolean compression = true;
      private Supplier<Boolean> condition;
      private boolean allowMainThreadRerouting = true;

      public HybridBuilderImpl(String name) {
         this.name = name;
      }

      @Override
      public QuantifiedHybridBuilder priority(QuantifiedTaskBuilder.Priority priority) {
         return this;
      }

      @Override
      public QuantifiedHybridBuilder timeout(Duration timeout) {
         this.timeout = timeout;
         return this;
      }

      @Override
      public QuantifiedHybridBuilder ttl(Duration ttl) {
         this.ttl = ttl;
         return this;
      }

      @Override
      public QuantifiedHybridBuilder maxSize(long maxSize) {
         this.maxSize = maxSize;
         return this;
      }

      @Override
      public QuantifiedHybridBuilder compression(boolean enabled) {
         this.compression = enabled;
         return this;
      }

      @Override
      public QuantifiedHybridBuilder conditional(Supplier<Boolean> condition) {
         this.condition = condition;
         return this;
      }

      @Override
      public QuantifiedHybridBuilder allowMainThreadRerouting(boolean allow) {
         this.allowMainThreadRerouting = allow;
         return this;
      }

      @Override
      public <T> CompletableFuture<T> submit(Supplier<T> work) {
         if (ConnectedModImpl.this.disconnected) {
            CompletableFuture<T> future = new CompletableFuture<>();
            future.completeExceptionally(new IllegalStateException("Mod disconnected"));
            return future;
         } else {
            ConnectedModImpl.this.statistics.recordTaskSubmitted();
            String cacheKey = this.name + "_result";
            ConnectedModImpl.CacheBuilderImpl cache = ConnectedModImpl.this.new CacheBuilderImpl(this.name + "_hybrid");
            cache.ttl(this.ttl).maxSize(this.maxSize).compression(this.compression);
            T cached = cache.get(cacheKey, () -> null);
            if (cached == null || this.condition != null && this.condition.get()) {
               long taskKey = ConnectedModImpl.this.modId.hashCode() * 31L + this.name.hashCode() & Long.MAX_VALUE;
               long dataSizeBytes = Math.max(1024L, this.maxSize * 100L);
               int parallelUnits = Math.max(10, (int)Math.min(1000L, this.maxSize / 10L));
               return TaskScheduler.submitComputeTask(
                     ConnectedModImpl.this.modId,
                     this.name + "_hybrid",
                     taskKey,
                     work,
                     null,
                     dataSizeBytes,
                     parallelUnits,
                     TaskScheduler.TaskComplexity.MODERATE,
                     TaskScheduler.TaskType.GENERAL,
                     this.timeout,
                     this.allowMainThreadRerouting
                  )
                  .whenComplete((result, error) -> {
                     if (error == null && result != null) {
                        cache.put(cacheKey, (T)result);
                        ConnectedModImpl.this.statistics.recordTaskCompleted();
                     } else {
                        ConnectedModImpl.this.statistics.recordTaskFailed();
                     }
                  });
            } else {
               ConnectedModImpl.this.statistics.recordTaskCompleted();
               return CompletableFuture.completedFuture(cached);
            }
         }
      }
   }

   private static class ModStatisticsImpl implements ModStatistics {
      private final String modId;
      private final String version;
      private final AtomicLong tasksSubmitted = new AtomicLong();
      private final AtomicLong tasksCompleted = new AtomicLong();
      private final AtomicLong tasksFailed = new AtomicLong();
      private final AtomicLong packetsSent = new AtomicLong();
      private final AtomicLong packetsReceived = new AtomicLong();
      private final AtomicLong currentQueueDepth = new AtomicLong();
      private final AtomicLong totalTaskTimeNanos = new AtomicLong();
      private final AtomicLong maxTaskTimeNanos = new AtomicLong();
      private final AtomicLong cacheHits = new AtomicLong();
      private final AtomicLong cacheMisses = new AtomicLong();
      private final AtomicLong totalCacheEntries = new AtomicLong();
      private final AtomicLong totalCacheBytes = new AtomicLong();
      private final AtomicLong totalGPUTimeNanos = new AtomicLong();
      private final AtomicLong peakVRAMUsage = new AtomicLong();
      private final AtomicLong cpuFallbackCount = new AtomicLong();
      private volatile Instant lastActivity = Instant.now();
      private static final long ESTIMATED_ENTRY_BYTES = 512L;

      public ModStatisticsImpl(String modId, String version) {
         this.modId = modId;
         this.version = version;
      }

      public void recordTaskSubmitted() {
         this.tasksSubmitted.incrementAndGet();
         this.currentQueueDepth.incrementAndGet();
         this.lastActivity = Instant.now();
      }

      private void decrementQueueSafely() {
         this.currentQueueDepth.updateAndGet(value -> value > 0L ? value - 1L : 0L);
      }

      public void recordTaskCompleted() {
         this.tasksCompleted.incrementAndGet();
         this.decrementQueueSafely();
         this.lastActivity = Instant.now();
      }

      public void recordTaskCompleted(long durationNanos) {
         this.tasksCompleted.incrementAndGet();
         this.decrementQueueSafely();
         this.totalTaskTimeNanos.addAndGet(durationNanos);

         long currentMax;
         do {
            currentMax = this.maxTaskTimeNanos.get();
         } while (durationNanos > currentMax && !this.maxTaskTimeNanos.compareAndSet(currentMax, durationNanos));

         this.lastActivity = Instant.now();
      }

      public void recordTaskFailed() {
         this.tasksFailed.incrementAndGet();
         this.decrementQueueSafely();
         this.lastActivity = Instant.now();
      }

      public void recordCacheHit() {
         this.cacheHits.incrementAndGet();
         this.lastActivity = Instant.now();
      }

      public void recordCacheMiss() {
         this.cacheMisses.incrementAndGet();
         this.lastActivity = Instant.now();
      }

      public void recordCacheEntryAdded() {
         this.totalCacheEntries.incrementAndGet();
         this.lastActivity = Instant.now();
      }

      public void recordCacheEntryRemoved() {
         this.totalCacheEntries.updateAndGet(value -> value > 0L ? value - 1L : 0L);
         this.lastActivity = Instant.now();
      }

      public void updateCacheSize(long size) {
         long entries = Math.max(0L, size);
         this.totalCacheEntries.set(entries);
         this.totalCacheBytes.set(entries * 512L);
         if (entries > 0L) {
            this.lastActivity = Instant.now();
         }
      }

      public void updateCacheStats(long entries, long bytes) {
         long safeEntries = Math.max(0L, entries);
         long safeBytes = Math.max(0L, bytes);
         this.totalCacheEntries.set(safeEntries);
         this.totalCacheBytes.set(safeBytes);
         if (safeEntries > 0L || safeBytes > 0L) {
            this.lastActivity = Instant.now();
         }
      }

      public void recordGPUTime(long nanos) {
         this.totalGPUTimeNanos.addAndGet(nanos);
      }

      public void recordVRAMUsage(long bytes) {
         long currentPeak;
         do {
            currentPeak = this.peakVRAMUsage.get();
         } while (bytes > currentPeak && !this.peakVRAMUsage.compareAndSet(currentPeak, bytes));
      }

      public void recordCPUFallback() {
         this.cpuFallbackCount.incrementAndGet();
      }

      public void recordPacketSent() {
         this.packetsSent.incrementAndGet();
         this.lastActivity = Instant.now();
      }

      public void recordPacketReceived() {
         this.packetsReceived.incrementAndGet();
         this.lastActivity = Instant.now();
      }

      @Override
      public String getModId() {
         return this.modId;
      }

      @Override
      public String getModVersion() {
         return this.version;
      }

      @Override
      public Instant getLastActivity() {
         return this.lastActivity;
      }

      @Override
      public long getTotalTasksSubmitted() {
         return this.tasksSubmitted.get();
      }

      @Override
      public long getTasksCompleted() {
         return this.tasksCompleted.get();
      }

      @Override
      public long getTasksFailed() {
         return this.tasksFailed.get();
      }

      @Override
      public int getCurrentQueueDepth() {
         return (int)this.currentQueueDepth.get();
      }

      @Override
      public boolean isThrottled() {
         return this.currentQueueDepth.get() > 10L;
      }

      @Override
      public double getThrottleFactor() {
         return Math.min(1.0, this.currentQueueDepth.get() / 20.0);
      }

      @Override
      public Duration getAverageTaskTime() {
         long completed = this.tasksCompleted.get();
         return completed > 0L ? Duration.ofNanos(this.totalTaskTimeNanos.get() / completed) : Duration.ofMillis(1L);
      }

      @Override
      public Duration getMaxTaskTime() {
         return Duration.ofNanos(this.maxTaskTimeNanos.get());
      }

      @Override
      public double getTasksPerSecond() {
         return this.tasksCompleted.get() / 1.0;
      }

      @Override
      public double getCacheHitRate() {
         long total = this.cacheHits.get() + this.cacheMisses.get();
         return total > 0L ? (double)this.cacheHits.get() / total : 0.8;
      }

      @Override
      public long getCacheSize() {
         return this.totalCacheEntries.get();
      }

      @Override
      public long getCacheMaxSize() {
         return 1000L;
      }

      @Override
      public long getCacheEvictions() {
         return 0L;
      }

      @Override
      public long getCacheMemoryUsage() {
         return this.totalCacheBytes.get();
      }

      @Override
      public long getPacketsSent() {
         return this.packetsSent.get();
      }

      @Override
      public long getPacketsReceived() {
         return this.packetsReceived.get();
      }

      @Override
      public long getNetworkErrors() {
         return 0L;
      }

      @Override
      public long getNetworkBytesTransferred() {
         return this.packetsSent.get() * 1024L;
      }

      @Override
      public Duration getTotalGPUTime() {
         return Duration.ofNanos(this.totalGPUTimeNanos.get());
      }

      @Override
      public long getPeakVRAMUsage() {
         return this.peakVRAMUsage.get();
      }

      @Override
      public double getGPUUtilization() {
         return 0.0;
      }

      @Override
      public double getCPUFallbackRate() {
         long total = this.tasksCompleted.get() + this.cpuFallbackCount.get();
         return total > 0L ? (double)this.cpuFallbackCount.get() / total : 0.0;
      }
   }

   private class NetworkBuilderImpl implements QuantifiedNetworkBuilder {
      private final String channel;
      private UUID channelId;

      public NetworkBuilderImpl(String channel) {
         this.channel = channel;
      }

      @Override
      public QuantifiedNetworkBuilder chunkSize(int bytes) {
         return this;
      }

      @Override
      public QuantifiedNetworkBuilder timeout(Duration timeout) {
         return this;
      }

      @Override
      public QuantifiedNetworkBuilder retryPolicy(QuantifiedNetworkBuilder.RetryPolicy policy) {
         return this;
      }

      @Override
      public QuantifiedNetworkBuilder callback(Consumer<Object> responseCallback) {
         return this;
      }

      @Override
      public QuantifiedNetworkBuilder withQoS(QuantifiedNetworkBuilder.QoS qos) {
         return this;
      }

      @Override
      public CompletableFuture<Void> send(Object data) {
         if (ConnectedModImpl.this.disconnected) {
            CompletableFuture<Void> future = new CompletableFuture<>();
            future.completeExceptionally(new IllegalStateException("Mod disconnected"));
            return future;
         } else {
            NetworkManager networkManager = QuantifiedCoreRuntime.getNetworkManager();
            if (networkManager == null) {
               CompletableFuture<Void> future = new CompletableFuture<>();
               future.completeExceptionally(new IllegalStateException("Network manager not available"));
               return future;
            } else {
               return networkManager.createChannel().thenCompose(channel -> {
                  this.channelId = channel.getChannelId();

                  try {
                     byte[] dataBytes = data.toString().getBytes(StandardCharsets.UTF_8);
                     PacketSerializer.DataSyncPacket packet = new PacketSerializer.DataSyncPacket(this.channel, dataBytes);
                     ConnectedModImpl.this.statistics.recordPacketSent();
                     return networkManager.sendPacket(this.channelId, packet);
                  } catch (Exception e) {
                     CompletableFuture<Void> futurex = new CompletableFuture<>();
                     futurex.completeExceptionally(e);
                     return futurex;
                  }
               });
            }
         }
      }

      @Override
      public CompletableFuture<Void> sendToAll(Object data) {
         if (ConnectedModImpl.this.disconnected) {
            CompletableFuture<Void> future = new CompletableFuture<>();
            future.completeExceptionally(new IllegalStateException("Mod disconnected"));
            return future;
         }

         NetworkManager networkManager = QuantifiedCoreRuntime.getNetworkManager();
         if (networkManager == null) {
            CompletableFuture<Void> future = new CompletableFuture<>();
            future.completeExceptionally(new IllegalStateException("Network manager not available"));
            return future;
         }

         try {
            byte[] dataBytes = data.toString().getBytes(StandardCharsets.UTF_8);
            PacketSerializer.DataSyncPacket packet = new PacketSerializer.DataSyncPacket(this.channel, dataBytes);
            ConnectedModImpl.this.statistics.recordPacketSent();
            return networkManager.broadcast(packet);
         } catch (Exception e) {
            CompletableFuture<Void> future = new CompletableFuture<>();
            future.completeExceptionally(e);
            return future;
         }
      }

      @Override
      public <T> CompletableFuture<T> sendAndReceive(Object data) {
         if (ConnectedModImpl.this.disconnected) {
            CompletableFuture<T> future = new CompletableFuture<>();
            future.completeExceptionally(new IllegalStateException("Mod disconnected"));
            return future;
         } else {
            NetworkManager networkManager = QuantifiedCoreRuntime.getNetworkManager();
            if (networkManager == null) {
               CompletableFuture<T> future = new CompletableFuture<>();
               future.completeExceptionally(new IllegalStateException("Network manager not available"));
               return future;
            } else {
               return networkManager.createChannel().thenCompose(channel -> {
                  this.channelId = channel.getChannelId();

                  try {
                     byte[] dataBytes = data.toString().getBytes(StandardCharsets.UTF_8);
                     PacketSerializer.DataSyncPacket packet = new PacketSerializer.DataSyncPacket(this.channel, dataBytes);
                     ConnectedModImpl.this.statistics.recordPacketSent();
                     return networkManager.sendPacket(this.channelId, packet).thenApply(v -> null);
                  } catch (Exception e) {
                     CompletableFuture<T> futurex = new CompletableFuture<>();
                     futurex.completeExceptionally(e);
                     return futurex;
                  }
               });
            }
         }
      }
   }

   private class TaskBuilderImpl implements QuantifiedTaskBuilder {
      private final String name;
      private Duration timeout = Duration.ofSeconds(30L);
      private int maxRetries = 3;
      private long vramBytes = 0L;
      private int computeUnits = 0;
      private Consumer<Double> progressCallback;
      private Consumer<Throwable> failureCallback;
      private final long startTimeNanos = System.nanoTime();
      private boolean allowMainThreadRerouting = true;

      public TaskBuilderImpl(String name) {
         this.name = name;
      }

      @Override
      public QuantifiedTaskBuilder priority(QuantifiedTaskBuilder.Priority priority) {
         return this;
      }

      @Override
      public QuantifiedTaskBuilder timeout(Duration timeout) {
         this.timeout = timeout;
         return this;
      }

      @Override
      public QuantifiedTaskBuilder retry(int maxRetries) {
         this.maxRetries = maxRetries;
         return this;
      }

      @Override
      public QuantifiedTaskBuilder resourceEstimate(long vramBytes, int computeUnits) {
         this.vramBytes = vramBytes;
         this.computeUnits = computeUnits;
         return this;
      }

      @Override
      public QuantifiedTaskBuilder onProgress(Consumer<Double> progressCallback) {
         this.progressCallback = progressCallback;
         return this;
      }

      @Override
      public QuantifiedTaskBuilder onFailure(Consumer<Throwable> failureCallback) {
         this.failureCallback = failureCallback;
         return this;
      }

      @Override
      public QuantifiedTaskBuilder allowMainThreadRerouting(boolean allow) {
         this.allowMainThreadRerouting = allow;
         return this;
      }

      @Override
      public <T> CompletableFuture<T> submit(Supplier<T> work) {
         if (ConnectedModImpl.this.disconnected) {
            CompletableFuture<T> future = new CompletableFuture<>();
            future.completeExceptionally(new IllegalStateException("Mod disconnected"));
            return future;
         }

         ConnectedModImpl.this.statistics.recordTaskSubmitted();
         if (this.progressCallback != null) {
            this.progressCallback.accept(0.0);
         }

         long taskKey = ConnectedModImpl.this.modId.hashCode() * 31L + this.name.hashCode() & Long.MAX_VALUE;
         long dataSizeBytes = Math.max(1024L, this.vramBytes);
         int parallelUnits = Math.max(1, this.computeUnits);
         Supplier<T> retryWork = () -> {
            RuntimeException lastException = null;

            for (int attempt = 0; attempt <= this.maxRetries; attempt++) {
               try {
                  return work.get();
               } catch (RuntimeException e) {
                  lastException = e;
                  if (attempt < this.maxRetries) {
                  }
               } catch (Exception e) {
                  lastException = new RuntimeException("Task execution failed", e);
                  if (attempt < this.maxRetries) {
                  }
               }
            }

            throw lastException;
         };
         if (QuantifiedAPI.isPrintDebugLogs()) {
            ConnectedModImpl.LOGGER
               .debug(
                  "[DEBUG] TaskBuilderImpl: About to call TaskScheduler.submitComputeTask with modId: {}, name: {}, taskKey: {}",
                  new Object[]{ConnectedModImpl.this.modId, this.name, taskKey}
               );
         }

         return TaskScheduler.submitComputeTask(
               ConnectedModImpl.this.modId,
               this.name,
               taskKey,
               retryWork,
               null,
               dataSizeBytes,
               parallelUnits,
               TaskScheduler.TaskComplexity.MODERATE,
               TaskScheduler.TaskType.GENERAL,
               this.timeout,
               this.allowMainThreadRerouting
            )
            .whenComplete((result, error) -> {
               if (QuantifiedAPI.isPrintDebugLogs()) {
                  ConnectedModImpl.LOGGER.debug("[DEBUG] TaskBuilderImpl: Task completed with result: {}, error: {}", result, error);
               }

               long durationNanos = System.nanoTime() - this.startTimeNanos;
               if (error != null) {
                  ConnectedModImpl.this.statistics.recordTaskFailed();
                  if (this.failureCallback != null) {
                     this.failureCallback.accept(error);
                  }
               } else {
                  ConnectedModImpl.this.statistics.recordTaskCompleted(durationNanos);
                  if (this.progressCallback != null) {
                     this.progressCallback.accept(1.0);
                  }
               }
            });
      }
   }
}
