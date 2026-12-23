package com.macatmovie.livingwind.client;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FluidState;

public final class ParticleWaterProtection {
   private static final int MAX_ENTRIES = 2048;
   private static final int MAX_PENDING = 512;
   private static final int MAX_QUEUED_QUERIES_PER_TICK = 96;
   private static final int MAX_DIRECT_QUERIES_PER_TICK = 48;
   private static final int WET_CACHE_TICKS = 12;
   private static final int DRY_CACHE_TICKS = 40;
   private static final int CLEANUP_START_SIZE = 512;
   private static final int CLEANUP_SCAN_PER_PASS = 64;
   private static final int CLEANUP_INTERVAL_TICKS = 2;
   private static final int CLEANUP_EXPIRE_TICKS = 80;
   private static final ConcurrentHashMap<Long, ParticleWaterProtection.Entry> CACHE = new ConcurrentHashMap<>();
   private static final Set<Long> PENDING = ConcurrentHashMap.newKeySet();
   private static final ConcurrentLinkedQueue<Long> REQUESTS = new ConcurrentLinkedQueue<>();
   private static volatile ClientLevel currentLevel;
   private static volatile int tick;
   private static int directQueries;
   private static Iterator<Map.Entry<Long, ParticleWaterProtection.Entry>> cleanupCursor;

   private ParticleWaterProtection() {
   }

   public static void tick(ClientLevel level, int gameTick) {
      if (currentLevel != level) {
         clear();
         currentLevel = level;
      }

      tick = gameTick;
      directQueries = 0;

      for (int i = 0; i < 96; i++) {
         Long key = REQUESTS.poll();
         if (key == null) {
            break;
         }

         PENDING.remove(key);
         ParticleWaterProtection.Entry existing = CACHE.get(key);
         if (existing == null || !isFresh(existing, gameTick)) {
            CACHE.put(key, measure(level, key, gameTick));
         }
      }

      cleanupCache(gameTick);
   }

   private static void cleanupCache(int gameTick) {
      int size = CACHE.size();
      if (size < 512) {
         cleanupCursor = null;
      } else if (gameTick % 2 == 0) {
         for (int examined = 0; examined < 64; examined++) {
            if (cleanupCursor == null) {
               cleanupCursor = CACHE.entrySet().iterator();
            }

            if (!cleanupCursor.hasNext()) {
               cleanupCursor = null;
               break;
            }

            Map.Entry<Long, ParticleWaterProtection.Entry> candidate = cleanupCursor.next();
            if (gameTick - candidate.getValue().measuredAt() > 80) {
               CACHE.remove(candidate.getKey(), candidate.getValue());
            }
         }
      }

      int overflow = CACHE.size() - 2048;
      if (overflow > 0) {
         Iterator<Map.Entry<Long, ParticleWaterProtection.Entry>> evictions = CACHE.entrySet().iterator();

         while (overflow > 0 && evictions.hasNext()) {
            Map.Entry<Long, ParticleWaterProtection.Entry> candidate = evictions.next();
            if (CACHE.remove(candidate.getKey(), candidate.getValue())) {
               overflow--;
            }
         }

         cleanupCursor = null;
      }
   }

   public static boolean isSubmergedAtEmitter(ClientLevel level, double x, double y, double z) {
      int blockY = Mth.floor(y);
      long key = BlockPos.asLong(Mth.floor(x), blockY, Mth.floor(z));
      BlockPos pos = BlockPos.of(key);
      if (!level.isOutsideBuildHeight(pos) && level.hasChunkAt(pos)) {
         ParticleWaterProtection.Entry measured = measure(level, key, tick);
         CACHE.put(key, measured);
         return belowSurface(measured, blockY, y);
      } else {
         return true;
      }
   }

   public static boolean isSubmerged(double x, double y, double z) {
      ClientLevel level = currentLevel;
      if (level == null) {
         return false;
      }

      int blockY = Mth.floor(y);
      long key = BlockPos.asLong(Mth.floor(x), blockY, Mth.floor(z));
      int now = tick;
      ParticleWaterProtection.Entry entry = CACHE.get(key);
      if (entry != null && isFresh(entry, now)) {
         return belowSurface(entry, blockY, y);
      }

      if (Minecraft.getInstance().isSameThread() && directQueries < 48) {
         directQueries++;
         ParticleWaterProtection.Entry measured = measure(level, key, now);
         CACHE.put(key, measured);
         return belowSurface(measured, blockY, y);
      }

      if (PENDING.size() < 512 && PENDING.add(key)) {
         REQUESTS.offer(key);
      }

      return entry != null && belowSurface(entry, blockY, y);
   }

   private static boolean isFresh(ParticleWaterProtection.Entry entry, int now) {
      int maxAge = entry.waterHeight() > 0.0F ? 12 : 40;
      return now - entry.measuredAt() <= maxAge && now >= entry.measuredAt();
   }

   private static boolean belowSurface(ParticleWaterProtection.Entry entry, int blockY, double y) {
      return entry.waterHeight() > 0.0F && y < blockY + entry.waterHeight() - 0.015;
   }

   private static ParticleWaterProtection.Entry measure(ClientLevel level, long key, int now) {
      BlockPos pos = BlockPos.of(key);
      if (!level.isOutsideBuildHeight(pos) && level.hasChunkAt(pos)) {
         FluidState fluid = level.getFluidState(pos);
         return !fluid.is(FluidTags.WATER)
            ? new ParticleWaterProtection.Entry(0.0F, now)
            : new ParticleWaterProtection.Entry(Mth.clamp(fluid.getHeight(level, pos), 0.0F, 1.0F), now);
      } else {
         return new ParticleWaterProtection.Entry(0.0F, now);
      }
   }

   public static void clear() {
      currentLevel = null;
      CACHE.clear();
      PENDING.clear();
      REQUESTS.clear();
      cleanupCursor = null;
      directQueries = 0;
      tick = 0;
   }

   private record Entry(float waterHeight, int measuredAt) {
   }
}
