package dev.rilith.swinginglanterns.client.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class WallLanternPositions {
   private static final Set<Long> POSITIONS = ConcurrentHashMap.newKeySet();

   private WallLanternPositions() {
   }

   public static long pack(int x, int y, int z) {
      return (x & 67108863L) << 38 | (z & 67108863L) << 12 | y & 4095L;
   }

   public static int unpackX(long packed) {
      return (int)(packed >> 38);
   }

   public static int unpackY(long packed) {
      return (int)(packed << 52 >> 52);
   }

   public static int unpackZ(long packed) {
      return (int)(packed << 26 >> 38);
   }

   public static boolean contains(int x, int y, int z) {
      return !POSITIONS.isEmpty() && POSITIONS.contains(pack(x, y, z));
   }

   public static void add(int x, int y, int z) {
      POSITIONS.add(pack(x, y, z));
   }

   public static boolean remove(int x, int y, int z) {
      return POSITIONS.remove(pack(x, y, z));
   }

   public static List<Long> forgetChunk(int chunkX, int chunkZ) {
      List<Long> forgotten = new ArrayList<>();

      for (Long packed : POSITIONS) {
         if (unpackX(packed) >> 4 == chunkX && unpackZ(packed) >> 4 == chunkZ && POSITIONS.remove(packed)) {
            forgotten.add(packed);
         }
      }

      return forgotten;
   }

   public static List<Long> all() {
      return new ArrayList<>(POSITIONS);
   }

   public static void clear() {
      POSITIONS.clear();
   }
}
