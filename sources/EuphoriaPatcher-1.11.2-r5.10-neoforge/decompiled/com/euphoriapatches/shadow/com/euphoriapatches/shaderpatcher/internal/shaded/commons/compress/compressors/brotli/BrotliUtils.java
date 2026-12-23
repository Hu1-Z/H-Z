package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.brotli;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.OsgiUtils;

public class BrotliUtils {
   private static volatile BrotliUtils.CachedAvailability cachedBrotliAvailability = BrotliUtils.CachedAvailability.DONT_CACHE;

   static BrotliUtils.CachedAvailability getCachedBrotliAvailability() {
      return cachedBrotliAvailability;
   }

   private static boolean internalIsBrotliCompressionAvailable() {
      try {
         Class.forName("org.brotli.dec.BrotliInputStream");
         return true;
      } catch (NoClassDefFoundError | Exception error) {
         return false;
      }
   }

   public static boolean isBrotliCompressionAvailable() {
      BrotliUtils.CachedAvailability cachedResult = cachedBrotliAvailability;
      return cachedResult != BrotliUtils.CachedAvailability.DONT_CACHE
         ? cachedResult == BrotliUtils.CachedAvailability.CACHED_AVAILABLE
         : internalIsBrotliCompressionAvailable();
   }

   public static void setCacheBrotliAvailablity(boolean doCache) {
      if (!doCache) {
         cachedBrotliAvailability = BrotliUtils.CachedAvailability.DONT_CACHE;
      } else if (cachedBrotliAvailability == BrotliUtils.CachedAvailability.DONT_CACHE) {
         boolean hasBrotli = internalIsBrotliCompressionAvailable();
         cachedBrotliAvailability = hasBrotli ? BrotliUtils.CachedAvailability.CACHED_AVAILABLE : BrotliUtils.CachedAvailability.CACHED_UNAVAILABLE;
      }
   }

   private BrotliUtils() {
   }

   static {
      setCacheBrotliAvailablity(!OsgiUtils.isRunningInOsgiEnvironment());
   }

   enum CachedAvailability {
      DONT_CACHE,
      CACHED_AVAILABLE,
      CACHED_UNAVAILABLE;
   }
}
