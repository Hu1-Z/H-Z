package dev.rilith.swinginglanterns.client.util;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2IntMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FreeChainColumns {
   public static final int MAX_LINKS = 32;
   public static final int SEARCH_DEPTH = 34;
   public static final int NONE = 0;
   public static final int LINK = 1;
   public static final int LOWEST = 2;
   private static final Map<Long, FreeChainColumns.Chunk> PUBLISHED = new ConcurrentHashMap<>();
   private static final Long2ObjectOpenHashMap<Long2IntOpenHashMap> WORKING = new Long2ObjectOpenHashMap();
   private static volatile boolean anyPublished;

   private FreeChainColumns() {
   }

   public static int linksAbove(FreeChainColumns.View view, int lowestY) {
      if (view.isUprightChain(lowestY) && view.isAir(lowestY - 1)) {
         int links = 0;

         while (links < 32 && view.isUprightChain(lowestY + links + 1)) {
            links++;
         }

         return view.isAir(lowestY + links + 1) ? -1 : links;
      } else {
         return -1;
      }
   }

   public static int lowestOfRun(FreeChainColumns.View view, int y) {
      if (!view.isUprightChain(y)) {
         return Integer.MIN_VALUE;
      }

      int lowest = y;

      for (int i = 0; i < 34 && view.isUprightChain(lowest - 1); i++) {
         lowest--;
      }

      return lowest;
   }

   public static int role(int x, int y, int z) {
      if (!anyPublished) {
         return 0;
      }

      FreeChainColumns.Chunk chunk = PUBLISHED.get(chunkKey(x >> 4, z >> 4));
      return chunk == null ? 0 : chunk.role(key(x, y, z));
   }

   public static int recordedLinks(int x, int lowestY, int z) {
      Long2IntOpenHashMap columns = (Long2IntOpenHashMap)WORKING.get(chunkKey(x >> 4, z >> 4));
      return columns == null ? -1 : columns.getOrDefault(key(x, lowestY, z), -1);
   }

   public static void record(int x, int lowestY, int z, int links) {
      long chunkKey = chunkKey(x >> 4, z >> 4);
      Long2IntOpenHashMap columns = (Long2IntOpenHashMap)WORKING.get(chunkKey);
      if (columns == null) {
         columns = new Long2IntOpenHashMap();
         columns.defaultReturnValue(-1);
         WORKING.put(chunkKey, columns);
      }

      columns.put(key(x, lowestY, z), links);
      publish(chunkKey, columns);
   }

   public static int forget(int x, int lowestY, int z) {
      long chunkKey = chunkKey(x >> 4, z >> 4);
      Long2IntOpenHashMap columns = (Long2IntOpenHashMap)WORKING.get(chunkKey);
      if (columns == null) {
         return -1;
      }

      int links = columns.remove(key(x, lowestY, z));
      if (columns.isEmpty()) {
         WORKING.remove(chunkKey);
      }

      publish(chunkKey, columns);
      return links;
   }

   public static int[] recordedTouching(int x, int z, int fromY, int toY) {
      Long2IntOpenHashMap columns = (Long2IntOpenHashMap)WORKING.get(chunkKey(x >> 4, z >> 4));
      if (columns != null && !columns.isEmpty()) {
         int[] found = new int[4];
         int count = 0;
         ObjectIterator var7 = columns.long2IntEntrySet().iterator();

         while (var7.hasNext()) {
            Entry entry = (Entry)var7.next();
            long key = entry.getLongKey();
            if (keyX(key) == x && keyZ(key) == z) {
               int lowest = keyY(key);
               int spanBottom = lowest - 1;
               int spanTop = lowest + entry.getIntValue() + 1;
               if (spanTop >= fromY && spanBottom <= toY) {
                  if (count == found.length) {
                     found = Arrays.copyOf(found, count * 2);
                  }

                  found[count++] = lowest;
               }
            }
         }

         return Arrays.copyOf(found, count);
      } else {
         return new int[0];
      }
   }

   public static int[] forgetChunk(int chunkX, int chunkZ) {
      long chunkKey = chunkKey(chunkX, chunkZ);
      Long2IntOpenHashMap columns = (Long2IntOpenHashMap)WORKING.remove(chunkKey);
      if (columns == null) {
         return new int[0];
      }

      publish(chunkKey, null);
      return flatten(columns);
   }

   public static int[] recordedColumns() {
      int total = 0;
      ObjectIterator all = WORKING.values().iterator();

      while (all.hasNext()) {
         Long2IntOpenHashMap columns = (Long2IntOpenHashMap)all.next();
         total += columns.size();
      }

      int[] allx = new int[total * 4];
      int at = 0;
      ObjectIterator var3 = WORKING.values().iterator();

      while (var3.hasNext()) {
         Long2IntOpenHashMap columns = (Long2IntOpenHashMap)var3.next();
         int[] part = flatten(columns);
         System.arraycopy(part, 0, allx, at, part.length);
         at += part.length;
      }

      return allx;
   }

   public static long[] recordedChunks() {
      return WORKING.keySet().toLongArray();
   }

   public static void clear() {
      WORKING.clear();
      PUBLISHED.clear();
      anyPublished = false;
   }

   public static long chunkKey(int chunkX, int chunkZ) {
      return chunkX & 4294967295L | (chunkZ & 4294967295L) << 32;
   }

   public static int chunkKeyX(long chunkKey) {
      return (int)chunkKey;
   }

   public static int chunkKeyZ(long chunkKey) {
      return (int)(chunkKey >>> 32);
   }

   static long key(int x, int y, int z) {
      return (long)(x & 67108863) << 38 | (long)(z & 67108863) << 12 | y & 4095L;
   }

   static int keyX(long key) {
      return (int)(key >> 38);
   }

   static int keyY(long key) {
      return (int)(key << 52 >> 52);
   }

   static int keyZ(long key) {
      return (int)(key << 26 >> 38);
   }

   private static int[] flatten(Long2IntOpenHashMap columns) {
      int[] out = new int[columns.size() * 4];
      int at = 0;
      ObjectIterator var3 = columns.long2IntEntrySet().iterator();

      while (var3.hasNext()) {
         Entry entry = (Entry)var3.next();
         long key = entry.getLongKey();
         out[at++] = keyX(key);
         out[at++] = keyY(key);
         out[at++] = keyZ(key);
         out[at++] = entry.getIntValue();
      }

      return out;
   }

   private static void publish(long chunkKey, Long2IntOpenHashMap columns) {
      if (columns != null && !columns.isEmpty()) {
         PUBLISHED.put(chunkKey, FreeChainColumns.Chunk.of(columns));
      } else {
         PUBLISHED.remove(chunkKey);
      }

      anyPublished = !PUBLISHED.isEmpty();
   }

   private static final class Chunk {
      private final LongOpenHashSet lowest;
      private final LongOpenHashSet links;

      private Chunk(LongOpenHashSet lowest, LongOpenHashSet links) {
         this.lowest = lowest;
         this.links = links;
      }

      static FreeChainColumns.Chunk of(Long2IntOpenHashMap columns) {
         LongOpenHashSet lowest = new LongOpenHashSet(columns.size());
         LongOpenHashSet links = new LongOpenHashSet();
         ObjectIterator var3 = columns.long2IntEntrySet().iterator();

         while (var3.hasNext()) {
            Entry entry = (Entry)var3.next();
            long key = entry.getLongKey();
            lowest.add(key);
            int x = FreeChainColumns.keyX(key);
            int y = FreeChainColumns.keyY(key);
            int z = FreeChainColumns.keyZ(key);

            for (int i = 1; i <= entry.getIntValue(); i++) {
               links.add(FreeChainColumns.key(x, y + i, z));
            }
         }

         return new FreeChainColumns.Chunk(lowest, links);
      }

      int role(long key) {
         if (this.links.contains(key)) {
            return 1;
         } else {
            return this.lowest.contains(key) ? 2 : 0;
         }
      }
   }

   public interface View {
      boolean isUprightChain(int var1);

      boolean isAir(int var1);
   }
}
