package org.admany.quantified.api;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import org.admany.quantified.api.graph.QuantifiedTaskGraph;
import org.admany.quantified.api.interfaces.ModCacheManager;
import org.admany.quantified.api.model.QuantifiedHybrid;
import org.admany.quantified.api.model.QuantifiedPacket;
import org.admany.quantified.api.model.QuantifiedStats;
import org.admany.quantified.api.model.QuantifiedTask;
import org.admany.quantified.core.common.async.core.AsyncManager;
import org.admany.quantified.core.common.async.core.PriorityScheduler;
import org.admany.quantified.core.common.async.task.PriorityTaskType;
import org.admany.quantified.core.common.async.task.TaskMetadata;
import org.admany.quantified.core.common.cache.CacheManager;
import org.admany.quantified.core.common.cache.interfaces.ThreadSafeCache;
import org.admany.quantified.core.common.network.NetworkManager;
import org.admany.quantified.core.common.network.SecureChannel;
import org.admany.quantified.core.common.platform.QuantifiedCoreRuntime;
import org.admany.quantified.core.common.telemetry.Metrics;
import org.admany.quantified.core.common.util.ConnectedModImpl;
import org.admany.quantified.core.common.util.TaskScheduler;

public final class QuantifiedHandle {
   public static final String CACHE_PREFIX = "quantified.api.cache";
   private static final AtomicLong UNIQUE_TASK_SEQUENCE = new AtomicLong(1L);
   final String modId;
   private volatile String version;
   private final int modHash;
   private final Supplier<NetworkManager> networkAccessor;
   private final AtomicLong tasksSubmitted = new AtomicLong();
   private final AtomicLong tasksSucceeded = new AtomicLong();
   private final AtomicLong tasksFailed = new AtomicLong();
   private final AtomicLong cacheHits = new AtomicLong();
   private final AtomicLong cacheMisses = new AtomicLong();
   final ConcurrentMap<String, ThreadSafeCache<String, Object>> caches = new ConcurrentHashMap<>();
   private final ConcurrentMap<String, CompletableFuture<Object>> inFlightCacheLoads = new ConcurrentHashMap<>();
   private final ConcurrentMap<String, CompletableFuture<UUID>> channels = new ConcurrentHashMap<>();
   private static final double MISS_RATE_BASELINE = 0.45;
   private static final double MISS_RATE_RANGE = 0.3;
   private static final double ADAPTIVE_THRESHOLD_MAX = 0.9;
   private static final double QUEUE_PRESSURE_FACTOR = 0.2;
   private static final double HIGH_QUEUE_PRESSURE_THRESHOLD = 1.5;
   private static final double LOW_QUEUE_PRESSURE_THRESHOLD = 0.25;
   private static final long HIGH_INFLIGHT_MULTIPLIER = 16L;
   private static final long LOW_INFLIGHT_MULTIPLIER = 4L;
   private static final long MIN_CACHE_SAMPLES = 16L;
   private static final Duration DEFAULT_CACHE_TTL = Duration.ofMinutes(5L);
   private static final long CACHE_TOTAL_REFRESH_MIN_INTERVAL_NS = TimeUnit.MILLISECONDS.toNanos(250L);
   private static final long MOD_TOUCH_MIN_INTERVAL_NS = TimeUnit.MILLISECONDS.toNanos(Math.max(1L, Long.getLong("quantified.modTouchMinIntervalMs", 15L)));
   private final AtomicLong lastCacheRefreshNs = new AtomicLong();
   private final AtomicLong lastModTouchNs = new AtomicLong();
   private final AtomicBoolean cacheRefreshScheduled = new AtomicBoolean();
   private volatile ConnectedModImpl cachedConnectedMod;

   QuantifiedHandle(String modId, String version, Supplier<NetworkManager> networkAccessor) {
      this.modId = Objects.requireNonNull(modId, "modId");
      this.version = version;
      this.modHash = modId.hashCode();
      this.networkAccessor = Objects.requireNonNull(networkAccessor, "networkAccessor");
   }

   public QuantifiedHandle(String modId, String version) {
      this(modId, version, () -> null);
   }

   String modId() {
      return this.modId;
   }

   String version() {
      return this.version;
   }

   void updateVersion(String version) {
      if (version != null && !version.isBlank()) {
         this.version = version;
      }
   }

   <T> CompletableFuture<T> submitTask(QuantifiedTask<T> task) {
      Objects.requireNonNull(task, "task");
      return this.submitTaskInternal(
         task.name(),
         task.priority(),
         task.autoPriority(),
         task.threadSafe(),
         task.timeout().orElse(null),
         task.gpuPreferred(),
         task.gpuRequired(),
         task.batchKey(),
         task.work()
      );
   }

   <T> CompletableFuture<T> submitRuntimeTask(
      String taskName, PriorityTaskType priority, boolean autoPriority, boolean threadSafe, Duration timeout, String batchKey, Supplier<T> work
   ) {
      return this.submitTaskInternal(taskName, priority, autoPriority, threadSafe, timeout, false, false, batchKey, work);
   }

   private <T> CompletableFuture<T> submitTaskInternal(
      String taskName,
      PriorityTaskType explicitPriority,
      boolean autoPriority,
      boolean threadSafe,
      Duration timeout,
      boolean gpuPreferred,
      boolean gpuRequired,
      String batchKey,
      Supplier<T> work
   ) {
      this.ensureReady();
      ConnectedModImpl modMetrics = this.resolveConnectedModMetrics();
      this.tasksSubmitted.incrementAndGet();
      if (modMetrics != null) {
         modMetrics.recordTaskSubmitted();
      }

      this.touchModActivity();
      PriorityTaskType resolvedPriority = autoPriority ? this.resolvePriority(explicitPriority, autoPriority) : explicitPriority;
      double score = resolvedPriority.defaultScore();
      long startTimeNanos = System.nanoTime();
      TaskScheduler.recordExternalCpuTask();
      String explicitBatchKey = normalizeBatchKey(batchKey);
      boolean uniqueCpuPath = explicitBatchKey == null && !gpuPreferred && !gpuRequired;
      TaskMetadata metadata;
      if (gpuPreferred || gpuRequired) {
         TaskMetadata.Builder metadataBuilder = TaskMetadata.builder();
         if (threadSafe) {
            String affinity = explicitBatchKey != null ? explicitBatchKey : taskName;
            metadataBuilder.affinityKey(affinity);
            metadataBuilder.batchable(true);
            metadataBuilder.preferredBatchSize(12);
            metadataBuilder.maximumBatchSize(48);
         } else {
            metadataBuilder.batchable(false);
         }

         if (gpuPreferred) {
            metadataBuilder.gpuPreferred(true);
         }

         if (gpuRequired) {
            metadataBuilder.gpuRequired(true);
         }

         metadata = metadataBuilder.build();
      } else if (threadSafe && explicitBatchKey != null) {
         metadata = TaskMetadata.batchableAffinity(explicitBatchKey, 12, 48);
      } else {
         metadata = TaskMetadata.NON_BATCHABLE;
      }

      long key = this.resolveTaskKey(taskName, resolvedPriority, threadSafe, gpuPreferred, gpuRequired, metadata, explicitBatchKey != null);
      CompletableFuture<T> future = uniqueCpuPath && timeout == null
         ? AsyncManager.submitUniqueSync(key, resolvedPriority, score, work, threadSafe, this.modId, metadata)
         : AsyncManager.submitSync(key, resolvedPriority, score, work, timeout, threadSafe, this.modId, metadata);
      return future.whenComplete((result, throwable) -> {
         long durationNanos = System.nanoTime() - startTimeNanos;
         this.touchModActivity();
         if (throwable == null) {
            this.tasksSucceeded.incrementAndGet();
            Metrics.increment("quantified_api_tasks_success");
            if (modMetrics != null) {
               modMetrics.recordTaskCompleted(durationNanos);
            }
         } else {
            this.tasksFailed.incrementAndGet();
            Metrics.increment("quantified_api_tasks_failed");
            if (modMetrics != null) {
               modMetrics.recordTaskFailed();
            }
         }
      });
   }

   <T> CompletableFuture<T> submitHybrid(QuantifiedHybrid<T> hybrid) {
      Objects.requireNonNull(hybrid, "hybrid");
      this.ensureReady();
      ThreadSafeCache<String, Object> cache = this.cacheFor(hybrid.cacheName(), hybrid.maximumSize(), hybrid.ttl());
      String cacheKey = hybrid.cacheKey();
      ConnectedModImpl modMetrics = QuantifiedAPI.lookupConnectedMod(this.modId);
      if (cacheKey != null) {
         T cached = (T)cache.getIfPresent(cacheKey);
         if (cached != null) {
            this.cacheHits.incrementAndGet();
            if (modMetrics != null) {
               modMetrics.recordCacheHit();
            }

            QuantifiedCoreRuntime.touchMod(this.modId);
            return CompletableFuture.completedFuture(cached);
         }

         this.cacheMisses.incrementAndGet();
         if (modMetrics != null) {
            modMetrics.recordCacheMiss();
         }
      }

      return this.submitTask(hybrid.toTask()).whenComplete((result, throwable) -> {
         if (throwable == null && cacheKey != null && result != null) {
            cache.put(cacheKey, result);
            if (modMetrics != null) {
               modMetrics.recordCacheEntryAdded();
               this.refreshModCacheTotals(modMetrics);
            }
         }
      });
   }

   <T> CompletableFuture<T> submitGraph(QuantifiedTaskGraph.Builder builder, QuantifiedTaskGraph.NodeHandle<T> terminal) {
      return TaskGraphExecutor.submit(this, builder, terminal);
   }

   CompletableFuture<Map<String, Object>> submitGraphAll(QuantifiedTaskGraph.Builder builder) {
      return TaskGraphExecutor.submitAll(this, builder);
   }

   <T> T cacheGet(
      String cacheName, String key, Supplier<T> loader, Duration ttl, long maximumSize, boolean persistence, boolean compression, boolean refreshOnAccess
   ) {
      Objects.requireNonNull(cacheName, "cacheName");
      Objects.requireNonNull(key, "key");
      Objects.requireNonNull(loader, "loader");
      this.ensureReady();
      ThreadSafeCache<String, Object> cache = this.cacheFor(cacheName, maximumSize, ttl, persistence, compression, refreshOnAccess);
      ConnectedModImpl modMetrics = QuantifiedAPI.lookupConnectedMod(this.modId);
      T cached = (T)cache.getIfPresent(key);
      if (cached != null) {
         this.cacheHits.incrementAndGet();
         if (modMetrics != null) {
            modMetrics.recordCacheHit();
         }

         QuantifiedCoreRuntime.touchMod(this.modId);
         return cached;
      } else {
         AtomicBoolean loaded = new AtomicBoolean(false);
         T computed = (T)cache.get(key, ignored -> {
            loaded.set(true);
            return loader.get();
         });
         if (loaded.get()) {
            this.cacheMisses.incrementAndGet();
            if (modMetrics != null) {
               modMetrics.recordCacheMiss();
               if (computed != null) {
                  modMetrics.recordCacheEntryAdded();
                  this.refreshModCacheTotals(modMetrics);
               }
            }
         } else {
            this.cacheHits.incrementAndGet();
            if (modMetrics != null) {
               modMetrics.recordCacheHit();
            }
         }

         QuantifiedCoreRuntime.touchMod(this.modId);
         return computed;
      }
   }

   <T> CompletableFuture<T> cacheGetAsync(
      String cacheName, String key, Supplier<T> loader, Duration ttl, long maximumSize, boolean persistence, boolean compression, boolean refreshOnAccess
   ) {
      Objects.requireNonNull(cacheName, "cacheName");
      Objects.requireNonNull(key, "key");
      Objects.requireNonNull(loader, "loader");
      this.ensureReady();
      ThreadSafeCache<String, Object> cache = this.cacheFor(cacheName, maximumSize, ttl, persistence, compression, refreshOnAccess);
      ConnectedModImpl modMetrics = QuantifiedAPI.lookupConnectedMod(this.modId);
      T cached = (T)cache.getIfPresent(key);
      if (cached != null) {
         this.cacheHits.incrementAndGet();
         if (modMetrics != null) {
            modMetrics.recordCacheHit();
         }

         QuantifiedCoreRuntime.touchMod(this.modId);
         return CompletableFuture.completedFuture(cached);
      } else {
         String flightKey = cacheName + "\u0000" + key;
         CompletableFuture<Object> ownerFuture = new CompletableFuture<>();
         CompletableFuture<Object> existingFuture = this.inFlightCacheLoads.putIfAbsent(flightKey, ownerFuture);
         if (existingFuture != null) {
            return existingFuture.thenApply(result -> (T)result);
         }

         this.cacheMisses.incrementAndGet();
         if (modMetrics != null) {
            modMetrics.recordCacheMiss();
         }

         long taskKey = UNIQUE_TASK_SEQUENCE.getAndIncrement();
         AsyncManager.<Object>submitSync(taskKey, PriorityTaskType.CACHE, PriorityTaskType.CACHE.defaultScore(), () -> {
            T existing = (T)cache.getIfPresent(key);
            if (existing != null) {
               return existing;
            }

            T computed = loader.get();
            if (computed != null) {
               cache.put(key, computed);
            }

            return computed;
         }, null, true, this.modId).whenComplete((result, throwable) -> {
            QuantifiedCoreRuntime.touchMod(this.modId);

            try {
               if (throwable == null) {
                  ownerFuture.complete(result);
                  if (result != null && modMetrics != null) {
                     modMetrics.recordCacheEntryAdded();
                     this.refreshModCacheTotals(modMetrics);
                  }
               } else {
                  ownerFuture.completeExceptionally(throwable);
               }
            } finally {
               this.inFlightCacheLoads.remove(flightKey, ownerFuture);
            }
         });
         return ownerFuture.thenApply(result -> (T)result);
      }
   }

   CompletableFuture<Void> sendPacket(String channelName, QuantifiedPacket packet) {
      Objects.requireNonNull(channelName, "channelName");
      Objects.requireNonNull(packet, "packet");
      this.ensureReady();
      NetworkManager network = this.networkAccessor.get();
      if (network == null) {
         return CompletableFuture.failedFuture(new IllegalStateException("Networking is disabled in Quantified configuration"));
      }

      ConnectedModImpl modMetrics = QuantifiedAPI.lookupConnectedMod(this.modId);
      CompletableFuture<UUID> channelFuture = this.channels
         .computeIfAbsent(channelName, name -> network.createChannel().thenApply(SecureChannel::getChannelId));
      return channelFuture.thenCompose(
         channelId -> network.sendPacket(channelId, packet.toPacket(this.modId, channelName)).whenComplete((ignored, throwable) -> {
            if (throwable == null && modMetrics != null) {
               modMetrics.recordPacketSent();
            }
         })
      );
   }

   QuantifiedStats.ModStats snapshotStats() {
      long submitted = this.tasksSubmitted.get();
      long succeeded = this.tasksSucceeded.get();
      long failed = this.tasksFailed.get();
      long hits = this.cacheHits.get();
      long misses = this.cacheMisses.get();
      return new QuantifiedStats.ModStats(
         this.modId,
         this.version,
         submitted,
         succeeded,
         failed,
         hits,
         misses,
         Optional.ofNullable(QuantifiedCoreRuntime.getModInfo(this.modId)).map(info -> info.lastActivity).orElse(0L)
      );
   }

   Map<String, ThreadSafeCache<String, Object>> snapshotCaches() {
      return Map.copyOf(this.caches);
   }

   ThreadSafeCache<String, Object> cache(String cacheName, long maximumSize, Duration ttl, boolean persistence, boolean compression, boolean refreshOnAccess) {
      return this.cacheFor(cacheName, maximumSize, ttl, persistence, compression, refreshOnAccess);
   }

   ModCacheManager getCacheManager() {
      return new ModCacheManagerImpl(this);
   }

   void closeChannels() {
      CompletableFuture.allOf(this.channels.values().toArray(CompletableFuture[]::new)).thenAccept(ignored -> this.channels.clear());
   }

   private void ensureReady() {
      if (!AsyncManager.isInitialised()) {
         throw new IllegalStateException("Quantified core not initialised yet");
      }
   }

   private PriorityTaskType resolvePriority(PriorityTaskType explicitPriority, boolean autoPriority) {
      if (!autoPriority) {
         return explicitPriority;
      }

      try {
         PriorityScheduler.SchedulerSnapshot snapshot = AsyncManager.schedulerSnapshot();
         long inFlight = this.inFlightTasks();
         int desiredWorkers = Math.max(1, snapshot.desiredForegroundWorkers() + snapshot.desiredBackgroundWorkers());
         int queued = snapshot.foregroundQueue() + snapshot.backgroundQueue();
         double queuePressure = (double)queued / Math.max(1, desiredWorkers);
         double missRate = this.cacheMissRate();
         long cacheSamples = this.cacheHits.get() + this.cacheMisses.get();
         double adaptiveThreshold = Math.min(0.9, 0.45 + Math.min(0.3, queuePressure * 0.2));
         if (cacheSamples >= 16L && missRate > adaptiveThreshold) {
            return PriorityTaskType.CACHE;
         } else if (queuePressure > 1.5 || inFlight > desiredWorkers * 16L) {
            return PriorityTaskType.BACKGROUND;
         } else {
            return queuePressure < 0.25 && inFlight < desiredWorkers * 4L ? PriorityTaskType.FOREGROUND : PriorityTaskType.OTHER;
         }
      } catch (IllegalStateException ignored) {
         return PriorityTaskType.OTHER;
      }
   }

   private long resolveTaskKey(
      String taskName,
      PriorityTaskType priority,
      boolean threadSafe,
      boolean gpuPreferred,
      boolean gpuRequired,
      TaskMetadata metadata,
      boolean stableAffinityKey
   ) {
      String affinity = metadata != null ? metadata.affinityKey() : "";
      if (affinity != null && !affinity.isBlank()) {
         int taskHash = taskName != null ? taskName.hashCode() : 0;
         int affinityHash = affinity.hashCode();
         long hash = 1125899906842597L;
         hash = 31L * hash + this.modHash;
         hash = 31L * hash + taskHash;
         hash = 31L * hash + affinityHash;
         if (!stableAffinityKey) {
            hash = 31L * hash + (priority != null ? priority.ordinal() + 1 : 0);
         }

         hash = 31L * hash + (threadSafe ? 1 : 0);
         hash = 31L * hash + (gpuPreferred ? 1 : 0);
         return 31L * hash + (gpuRequired ? 1 : 0);
      } else {
         return nextUniqueTaskKey();
      }
   }

   private static long nextUniqueTaskKey() {
      return UNIQUE_TASK_SEQUENCE.getAndIncrement();
   }

   private long inFlightTasks() {
      long submitted = this.tasksSubmitted.get();
      long completed = this.tasksSucceeded.get() + this.tasksFailed.get();
      long inFlight = submitted - completed;
      return inFlight < 0L ? 0L : inFlight;
   }

   private double cacheMissRate() {
      long hits = this.cacheHits.get();
      long misses = this.cacheMisses.get();
      long total = hits + misses;
      return total == 0L ? 0.0 : (double)misses / total;
   }

   private ThreadSafeCache<String, Object> cacheFor(String cacheName, long maximumSize, Duration ttl) {
      return this.cacheFor(cacheName, maximumSize, ttl, false, false, false);
   }

   private ThreadSafeCache<String, Object> cacheFor(String cacheName, long maximumSize, Duration ttl, boolean persistence) {
      return this.cacheFor(cacheName, maximumSize, ttl, persistence, false, false);
   }

   private ThreadSafeCache<String, Object> cacheFor(
      String cacheName, long maximumSize, Duration ttl, boolean persistence, boolean compression, boolean refreshOnAccess
   ) {
      String normalized = "quantified.api.cache." + this.modId + "." + cacheName;
      return this.caches.computeIfAbsent(normalized, name -> {
         ThreadSafeCache<String, Object> existing = CacheManager.lookup(name);
         if (existing != null) {
            return existing;
         }

         long effectiveSize = maximumSize > 0L ? maximumSize : 10000L;
         Duration effectiveTtl = ttl != null && !ttl.isNegative() && !ttl.isZero() ? ttl : DEFAULT_CACHE_TTL;
         return CacheManager.register(name, effectiveSize, effectiveTtl, refreshOnAccess, persistence, compression, this.modId, cacheName);
      });
   }

   private void refreshModCacheTotals(ConnectedModImpl modMetrics) {
      if (modMetrics != null) {
         long now = System.nanoTime();
         long last = this.lastCacheRefreshNs.get();
         if (now - last >= CACHE_TOTAL_REFRESH_MIN_INTERVAL_NS) {
            if (this.lastCacheRefreshNs.compareAndSet(last, now)) {
               if (isServerThread()) {
                  this.scheduleCacheTotalsRefresh();
               } else {
                  this.applyCacheTotals(modMetrics);
               }
            }
         }
      }
   }

   private void scheduleCacheTotalsRefresh() {
      if (this.cacheRefreshScheduled.compareAndSet(false, true)) {
         long key = ThreadLocalRandom.current().nextLong();
         AsyncManager.submitSync(key, PriorityTaskType.BACKGROUND, 0.0, () -> {
            try {
               ConnectedModImpl modMetrics = QuantifiedAPI.lookupConnectedMod(this.modId);
               if (modMetrics != null) {
                  this.applyCacheTotals(modMetrics);
               }
            } finally {
               this.cacheRefreshScheduled.set(false);
            }

            return null;
         }, null, true, this.modId);
      }
   }

   private void applyCacheTotals(ConnectedModImpl modMetrics) {
      long totalEntries = 0L;

      for (ThreadSafeCache<String, Object> cache : this.caches.values()) {
         totalEntries += cache.size();
      }

      long totalBytes = totalEntries * CacheManager.estimatedEntryBytes();
      modMetrics.updateCacheStats(totalEntries, totalBytes);
   }

   private ConnectedModImpl resolveConnectedModMetrics() {
      ConnectedModImpl cached = this.cachedConnectedMod;
      if (cached != null) {
         return cached;
      }

      ConnectedModImpl resolved = QuantifiedAPI.lookupConnectedMod(this.modId);
      if (resolved != null) {
         this.cachedConnectedMod = resolved;
      }

      return resolved;
   }

   private void touchModActivity() {
      long now = System.nanoTime();
      long last = this.lastModTouchNs.get();
      if (now - last >= MOD_TOUCH_MIN_INTERVAL_NS) {
         if (this.lastModTouchNs.compareAndSet(last, now)) {
            QuantifiedCoreRuntime.touchMod(this.modId);
         }
      }
   }

   private static String normalizeBatchKey(String batchKey) {
      if (batchKey == null) {
         return null;
      }

      String normalized = batchKey.trim();
      return normalized.isEmpty() ? null : normalized;
   }

   private static boolean isServerThread() {
      String name = Thread.currentThread().getName();
      return name != null && name.contains("Server thread");
   }
}
