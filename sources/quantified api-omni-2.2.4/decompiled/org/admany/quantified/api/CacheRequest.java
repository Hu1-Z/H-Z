package org.admany.quantified.api;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import org.admany.quantified.core.common.async.task.PriorityTaskType;
import org.admany.quantified.core.common.cache.interfaces.ThreadSafeCache;

public final class CacheRequest {
   private final String modId;
   private final String cacheName;
   private Duration ttl;
   private long maxEntries;
   private boolean persistence;
   private boolean compression;
   private boolean refreshOnAccess;

   CacheRequest(String modId, String cacheName) {
      this.modId = Objects.requireNonNull(modId, "modId");
      this.cacheName = Objects.requireNonNull(cacheName, "cacheName");
   }

   public CacheRequest ttl(Duration ttl) {
      this.ttl = ttl;
      return this;
   }

   public CacheRequest maxEntries(long maxEntries) {
      this.maxEntries = maxEntries;
      return this;
   }

   public CacheRequest persistent() {
      this.persistence = true;
      return this;
   }

   public CacheRequest diskPreferred() {
      return this.persistent();
   }

   public CacheRequest ephemeral() {
      this.persistence = false;
      return this;
   }

   public CacheRequest memoryOnly() {
      return this.ephemeral();
   }

   public CacheRequest compression(boolean compression) {
      this.compression = compression;
      return this;
   }

   public CacheRequest compressed() {
      this.compression = true;
      return this;
   }

   public CacheRequest refreshOnAccess() {
      this.refreshOnAccess = true;
      return this;
   }

   public CacheRequest fixedTtl() {
      this.refreshOnAccess = false;
      return this;
   }

   public <T> T get(String key, Supplier<T> loader) {
      return QuantifiedAPI.resolveHandleForApi(this.modId)
         .cacheGet(this.cacheName, key, loader, this.ttl, this.maxEntries, this.persistence, this.compression, this.refreshOnAccess);
   }

   public <T> CompletableFuture<T> getAsync(String key, Supplier<T> loader) {
      return QuantifiedAPI.resolveHandleForApi(this.modId)
         .cacheGetAsync(this.cacheName, key, loader, this.ttl, this.maxEntries, this.persistence, this.compression, this.refreshOnAccess);
   }

   public <T> CompletableFuture<T> prefetch(String key, Supplier<T> loader) {
      return this.getAsync(key, loader);
   }

   public <T> T refresh(String key, Supplier<T> loader) {
      this.remove(key);
      return this.get(key, loader);
   }

   public <T> CompletableFuture<T> refreshAsync(String key, Supplier<T> loader) {
      Objects.requireNonNull(key, "key");
      Objects.requireNonNull(loader, "loader");
      QuantifiedHandle handle = QuantifiedAPI.resolveHandleForApi(this.modId);
      ThreadSafeCache<String, Object> cache = this.cache();
      return handle.submitRuntimeTask("cache-refresh:" + this.cacheName, PriorityTaskType.CACHE, false, true, null, this.cacheName + ":" + key, () -> {
         cache.invalidate(key);
         T refreshed = loader.get();
         if (refreshed != null) {
            cache.put(key, refreshed);
         }

         return refreshed;
      });
   }

   public <T> CacheRequest put(String key, T value) {
      if (value != null) {
         this.cache().put(key, value);
      }

      return this;
   }

   public boolean contains(String key) {
      return this.cache().getIfPresent(key) != null;
   }

   public CacheRequest remove(String key) {
      this.cache().invalidate(key);
      return this;
   }

   public CacheRequest clear() {
      this.cache().invalidateAll();
      return this;
   }

   private ThreadSafeCache<String, Object> cache() {
      return QuantifiedAPI.resolveHandleForApi(this.modId)
         .cache(this.cacheName, this.maxEntries, this.ttl, this.persistence, this.compression, this.refreshOnAccess);
   }
}
