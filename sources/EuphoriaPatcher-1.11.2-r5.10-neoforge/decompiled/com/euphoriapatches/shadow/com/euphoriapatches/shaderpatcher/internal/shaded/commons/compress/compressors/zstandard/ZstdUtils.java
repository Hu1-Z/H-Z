package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.zstandard;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.OsgiUtils;

public class ZstdUtils {
   private static final byte[] ZSTANDARD_FRAME_MAGIC = new byte[]{40, -75, 47, -3};
   private static final byte[] SKIPPABLE_FRAME_MAGIC = new byte[]{42, 77, 24};
   private static volatile ZstdUtils.CachedAvailability cachedZstdAvailability = ZstdUtils.CachedAvailability.DONT_CACHE;

   static ZstdUtils.CachedAvailability getCachedZstdAvailability() {
      return cachedZstdAvailability;
   }

   private static boolean internalIsZstdCompressionAvailable() {
      try {
         Class.forName("com.github.luben.zstd.ZstdInputStream");
         return true;
      } catch (NoClassDefFoundError | Exception error) {
         return false;
      }
   }

   public static boolean isZstdCompressionAvailable() {
      ZstdUtils.CachedAvailability cachedResult = cachedZstdAvailability;
      return cachedResult != ZstdUtils.CachedAvailability.DONT_CACHE
         ? cachedResult == ZstdUtils.CachedAvailability.CACHED_AVAILABLE
         : internalIsZstdCompressionAvailable();
   }

   public static boolean matches(byte[] signature, int length) {
      if (length < ZSTANDARD_FRAME_MAGIC.length) {
         return false;
      }

      boolean isZstandard = true;

      for (int i = 0; i < ZSTANDARD_FRAME_MAGIC.length; i++) {
         if (signature[i] != ZSTANDARD_FRAME_MAGIC[i]) {
            isZstandard = false;
            break;
         }
      }

      if (isZstandard) {
         return true;
      }

      if (80 == (signature[0] & 240)) {
         for (int i = 0; i < SKIPPABLE_FRAME_MAGIC.length; i++) {
            if (signature[i + 1] != SKIPPABLE_FRAME_MAGIC[i]) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static void setCacheZstdAvailablity(boolean doCache) {
      if (!doCache) {
         cachedZstdAvailability = ZstdUtils.CachedAvailability.DONT_CACHE;
      } else if (cachedZstdAvailability == ZstdUtils.CachedAvailability.DONT_CACHE) {
         boolean hasZstd = internalIsZstdCompressionAvailable();
         cachedZstdAvailability = hasZstd ? ZstdUtils.CachedAvailability.CACHED_AVAILABLE : ZstdUtils.CachedAvailability.CACHED_UNAVAILABLE;
      }
   }

   private ZstdUtils() {
   }

   static {
      setCacheZstdAvailablity(!OsgiUtils.isRunningInOsgiEnvironment());
   }

   enum CachedAvailability {
      DONT_CACHE,
      CACHED_AVAILABLE,
      CACHED_UNAVAILABLE;
   }
}
