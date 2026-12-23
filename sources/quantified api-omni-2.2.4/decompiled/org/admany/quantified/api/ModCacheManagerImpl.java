package org.admany.quantified.api;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.admany.quantified.api.interfaces.ModCacheManager;
import org.admany.quantified.core.common.cache.CacheManager;
import org.admany.quantified.core.common.cache.interfaces.ThreadSafeCache;

class ModCacheManagerImpl implements ModCacheManager {
   private final QuantifiedHandle handle;
   private volatile long memoryLimitMB = 512L;

   ModCacheManagerImpl(QuantifiedHandle handle) {
      this.handle = handle;
   }

   @Override
   public long getTotalCacheSizeMB() {
      long totalBytes = 0L;

      for (ThreadSafeCache<String, Object> cache : this.handle.caches.values()) {
         totalBytes += cache.size() * CacheManager.estimatedEntryBytes();
      }

      return totalBytes / 1048576L;
   }

   @Override
   public int getTotalCacheEntryCount() {
      long total = 0L;

      for (ThreadSafeCache<String, Object> cache : this.handle.caches.values()) {
         total += cache.size();
      }

      return (int)Math.min(total, 2147483647L);
   }

   @Override
   public void clearAllCaches() {
      for (ThreadSafeCache<String, Object> cache : this.handle.caches.values()) {
         cache.invalidateAll();
      }

      this.handle.caches.clear();
   }

   @Override
   public long clearOldCaches(long maxAgeMs) {
      long freedBytes = 0L;

      for (ThreadSafeCache<String, Object> cache : this.handle.caches.values()) {
         long originalSize = cache.size();
         if (originalSize > 0L) {
            cache.invalidateAll();
            freedBytes += originalSize * 256L;
         }
      }

      return freedBytes / 1048576L;
   }

   @Override
   public Set<String> getCacheNames() {
      Set<String> names = new HashSet<>();

      for (String fullName : this.handle.caches.keySet()) {
         if (fullName.startsWith("quantified.api.cache." + this.handle.modId + ".")) {
            names.add(fullName.substring(("quantified.api.cache." + this.handle.modId + ".").length()));
         }
      }

      return names;
   }

   @Override
   public long getCacheSizeMB(String cacheName) {
      ThreadSafeCache<String, Object> cache = this.getCache(cacheName);
      return cache == null ? 0L : cache.size() * CacheManager.estimatedEntryBytes() / 1048576L;
   }

   @Override
   public int getCacheEntryCount(String cacheName) {
      ThreadSafeCache<String, Object> cache = this.getCache(cacheName);
      return cache != null ? (int)Math.min(cache.size(), 2147483647L) : 0;
   }

   @Override
   public void clearCache(String cacheName) {
      ThreadSafeCache<String, Object> cache = this.getCache(cacheName);
      if (cache != null) {
         cache.invalidateAll();
      }
   }

   @Override
   public long clearOldCacheEntries(String cacheName, long maxAgeMs) {
      ThreadSafeCache<String, Object> cache = this.getCache(cacheName);
      if (cache == null) {
         return 0L;
      }

      int originalSize = (int)Math.min(cache.size(), 2147483647L);
      cache.invalidateAll();
      return originalSize * 256L / 1048576L;
   }

   @Override
   public void setMemoryLimitMB(long maxMB) {
      this.memoryLimitMB = Math.max(1L, maxMB);
   }

   @Override
   public long getMemoryLimitMB() {
      return this.memoryLimitMB;
   }

   @Override
   public boolean isMemoryPressureHigh() {
      return this.getTotalCacheSizeMB() > this.memoryLimitMB;
   }

   @Override
   public void triggerMemoryPressureCleanup() {
      if (this.isMemoryPressureHigh()) {
         this.clearOldCaches(300000L);
      }
   }

   @Override
   public Map<String, ModCacheManager.CacheStats> getAllCacheStats() {
      Map<String, ModCacheManager.CacheStats> stats = new HashMap<>();

      for (String cacheName : this.getCacheNames()) {
         ModCacheManager.CacheStats cacheStats = this.getCacheStats(cacheName);
         if (cacheStats != null) {
            stats.put(cacheName, cacheStats);
         }
      }

      return stats;
   }

   @Override
   public ModCacheManager.CacheStats getCacheStats(String cacheName) {
      final ThreadSafeCache<String, Object> cache = this.getCache(cacheName);
      return cache == null ? null : new ModCacheManager.CacheStats() {
         @Override
         public long sizeMB() {
            return ModCacheManagerImpl.this.getCacheSizeMB(cacheName);
         }

         @Override
         public int entryCount() {
            return (int)Math.min(cache.size(), 2147483647L);
         }

         @Override
         public long oldestEntryAgeMs() {
            return 0L;
         }

         @Override
         public long newestEntryAgeMs() {
            return 0L;
         }

         @Override
         public String cacheType() {
            return "ThreadSafeCache";
         }
      };
   }

   private ThreadSafeCache<String, Object> getCache(String cacheName) {
      String fullName = "quantified.api.cache." + this.handle.modId + "." + cacheName;
      return this.handle.caches.get(fullName);
   }
}
