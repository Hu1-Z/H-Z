package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.xz;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.FileNameUtil;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.OsgiUtils;
import java.util.HashMap;
import java.util.Map;

public class XZUtils {
   private static final FileNameUtil fileNameUtil;
   private static final byte[] HEADER_MAGIC = new byte[]{-3, 55, 122, 88, 90, 0};
   private static volatile XZUtils.CachedAvailability cachedXZAvailability = XZUtils.CachedAvailability.DONT_CACHE;

   static XZUtils.CachedAvailability getCachedXZAvailability() {
      return cachedXZAvailability;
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

   private static boolean internalIsXZCompressionAvailable() {
      try {
         XZCompressorInputStream.matches(null, 0);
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

   public static boolean isXZCompressionAvailable() {
      XZUtils.CachedAvailability cachedResult = cachedXZAvailability;
      return cachedResult != XZUtils.CachedAvailability.DONT_CACHE
         ? cachedResult == XZUtils.CachedAvailability.CACHED_AVAILABLE
         : internalIsXZCompressionAvailable();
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

   public static void setCacheXZAvailablity(boolean doCache) {
      if (!doCache) {
         cachedXZAvailability = XZUtils.CachedAvailability.DONT_CACHE;
      } else if (cachedXZAvailability == XZUtils.CachedAvailability.DONT_CACHE) {
         boolean hasXz = internalIsXZCompressionAvailable();
         cachedXZAvailability = hasXz ? XZUtils.CachedAvailability.CACHED_AVAILABLE : XZUtils.CachedAvailability.CACHED_UNAVAILABLE;
      }
   }

   private XZUtils() {
   }

   static {
      Map<String, String> uncompressSuffix = new HashMap<>();
      uncompressSuffix.put(".txz", ".tar");
      uncompressSuffix.put(".xz", "");
      uncompressSuffix.put("-xz", "");
      fileNameUtil = new FileNameUtil(uncompressSuffix, ".xz");
      setCacheXZAvailablity(!OsgiUtils.isRunningInOsgiEnvironment());
   }

   enum CachedAvailability {
      DONT_CACHE,
      CACHED_AVAILABLE,
      CACHED_UNAVAILABLE;
   }
}
