package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.lzma;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.FileNameUtil;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.OsgiUtils;
import java.util.HashMap;
import java.util.Map;

public class LZMAUtils {
   private static final FileNameUtil fileNameUtil;
   private static final byte[] HEADER_MAGIC = new byte[]{93, 0, 0};
   private static volatile LZMAUtils.CachedAvailability cachedLZMAAvailability = LZMAUtils.CachedAvailability.DONT_CACHE;

   static LZMAUtils.CachedAvailability getCachedLZMAAvailability() {
      return cachedLZMAAvailability;
   }

   @Deprecated
   public static String getCompressedFilename(String fileName) {
      return fileNameUtil.getCompressedFileName(fileName);
   }

   public static String getCompressedFileName(String fileName) {
      return fileNameUtil.getCompressedFileName(fileName);
   }

   @Deprecated
   public static String getUncompressedFilename(String fileName) {
      return fileNameUtil.getUncompressedFileName(fileName);
   }

   public static String getUncompressedFileName(String fileName) {
      return fileNameUtil.getUncompressedFileName(fileName);
   }

   private static boolean internalIsLZMACompressionAvailable() {
      try {
         LZMACompressorInputStream.matches(null, 0);
         return true;
      } catch (NoClassDefFoundError error) {
         return false;
      }
   }

   @Deprecated
   public static boolean isCompressedFilename(String fileName) {
      return fileNameUtil.isCompressedFileName(fileName);
   }

   public static boolean isCompressedFileName(String fileName) {
      return fileNameUtil.isCompressedFileName(fileName);
   }

   public static boolean isLZMACompressionAvailable() {
      LZMAUtils.CachedAvailability cachedResult = cachedLZMAAvailability;
      return cachedResult != LZMAUtils.CachedAvailability.DONT_CACHE
         ? cachedResult == LZMAUtils.CachedAvailability.CACHED_AVAILABLE
         : internalIsLZMACompressionAvailable();
   }

   public static boolean matches(byte[] signature, int length) {
      if (length < HEADER_MAGIC.length) {
         return false;
      }

      for (int i = 0; i < HEADER_MAGIC.length; i++) {
         if (signature[i] != HEADER_MAGIC[i]) {
            return false;
         }
      }

      return true;
   }

   public static void setCacheLZMAAvailablity(boolean doCache) {
      if (!doCache) {
         cachedLZMAAvailability = LZMAUtils.CachedAvailability.DONT_CACHE;
      } else if (cachedLZMAAvailability == LZMAUtils.CachedAvailability.DONT_CACHE) {
         boolean hasLzma = internalIsLZMACompressionAvailable();
         cachedLZMAAvailability = hasLzma ? LZMAUtils.CachedAvailability.CACHED_AVAILABLE : LZMAUtils.CachedAvailability.CACHED_UNAVAILABLE;
      }
   }

   private LZMAUtils() {
   }

   static {
      Map<String, String> uncompressSuffix = new HashMap<>();
      uncompressSuffix.put(".lzma", "");
      uncompressSuffix.put("-lzma", "");
      fileNameUtil = new FileNameUtil(uncompressSuffix, ".lzma");
      setCacheLZMAAvailablity(!OsgiUtils.isRunningInOsgiEnvironment());
   }

   enum CachedAvailability {
      DONT_CACHE,
      CACHED_AVAILABLE,
      CACHED_UNAVAILABLE;
   }
}
