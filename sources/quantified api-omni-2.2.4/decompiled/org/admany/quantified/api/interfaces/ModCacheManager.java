package org.admany.quantified.api.interfaces;

import java.util.Map;
import java.util.Set;

public interface ModCacheManager {
   long getTotalCacheSizeMB();

   int getTotalCacheEntryCount();

   void clearAllCaches();

   long clearOldCaches(long var1);

   Set<String> getCacheNames();

   long getCacheSizeMB(String var1);

   int getCacheEntryCount(String var1);

   void clearCache(String var1);

   long clearOldCacheEntries(String var1, long var2);

   void setMemoryLimitMB(long var1);

   long getMemoryLimitMB();

   boolean isMemoryPressureHigh();

   void triggerMemoryPressureCleanup();

   Map<String, ModCacheManager.CacheStats> getAllCacheStats();

   ModCacheManager.CacheStats getCacheStats(String var1);

   interface CacheStats {
      long sizeMB();

      int entryCount();

      long oldestEntryAgeMs();

      long newestEntryAgeMs();

      String cacheType();
   }
}
