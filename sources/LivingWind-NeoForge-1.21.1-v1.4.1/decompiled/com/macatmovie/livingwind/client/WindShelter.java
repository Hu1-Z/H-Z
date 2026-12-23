package com.macatmovie.livingwind.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class WindShelter {
   private static final int MAX_ZONES = 768;
   private static final int MAX_REQUESTS = 384;
   private static final int MAX_AGE_TICKS = 55;
   private static final int MAX_DIRECT_QUERIES_PER_TICK = 4;
   private static final int LOCAL_RADIUS_XZ = 7;
   private static final int LOCAL_RADIUS_Y = 5;
   private static final int MAX_LOCAL_ZONES = 512;
   private static final int MAX_LOCAL_REQUESTS = 256;
   private static final int LOCAL_TRIM_INTERVAL = 20;
   private static final int NEAR_RADIUS_XZ = 40;
   private static final int NEAR_RADIUS_Y = 22;
   private static final int MAX_NEAR_ZONES = 2048;
   private static final int MAX_NEAR_REQUESTS = 512;
   private static final int NEAR_SURVEYS_PER_TICK = 16;
   private static final int NEAR_TRIM_INTERVAL = 20;
   private static final int MAX_STATIC_ZONES = 256;
   private static final int STATIC_REFRESH_TICKS = 40;
   private static final int STATIC_IDLE_TICKS = 160;
   private static final int CAVE_SHIFT = 2;
   private static final int WALL_CELL_SHIFT = 1;
   private static final float WALL_CELL_SHELTER_THRESHOLD = 0.19F;
   private static final int[] WALL_SAMPLE_OFFSETS = new int[]{0, 0, 0, 1, 0, 1, 1, 1, 0, 0, 1, 1};
   private static final int CAVE_PROBE_RISE = 12;
   private static final int CAVE_MAX_REGIONS = 2048;
   private static final int CAVE_MAX_PENDING = 256;
   private static final int CAVE_LOCAL_RADIUS_XZ = 40;
   private static final int CAVE_LOCAL_RADIUS_Y = 32;
   private static final int CAVE_LIFETIME_TICKS = 90;
   private static final int CAVE_REFRESH_GRACE_TICKS = 60;
   private static final int[] CAVE_PROBE_OFFSETS = new int[]{-6, 0, 6, 0, 0, -6, 0, 6, -6, -6, -6, 6, 6, -6, 6, 6};
   private static final int MAX_WIND_DISTANCE_XZ = 128;
   private static final int MAX_WIND_DISTANCE_Y = 96;
   private static final ConcurrentHashMap<Long, WindShelter.CaveRegion> CAVE_REGIONS = new ConcurrentHashMap<>();
   private static final Set<Long> CAVE_PENDING = ConcurrentHashMap.newKeySet();
   private static final Set<Long> CAVE_LOCAL_PENDING = ConcurrentHashMap.newKeySet();
   private static final ConcurrentLinkedQueue<Long> CAVE_LOCAL_REQUESTS = new ConcurrentLinkedQueue<>();
   private static final ConcurrentLinkedQueue<Long> CAVE_REQUESTS = new ConcurrentLinkedQueue<>();
   private static final ConcurrentHashMap<Long, WindShelter.Entry> CACHE = new ConcurrentHashMap<>();
   private static final ConcurrentHashMap<Long, WindShelter.Entry> LOCAL_CACHE = new ConcurrentHashMap<>();
   private static final ConcurrentHashMap<Long, WindShelter.Entry> NEAR_CACHE = new ConcurrentHashMap<>();
   private static final Set<Long> NEAR_PENDING = ConcurrentHashMap.newKeySet();
   private static final ConcurrentLinkedQueue<Long> NEAR_REQUESTS = new ConcurrentLinkedQueue<>();
   private static final Set<Long> LOCAL_PENDING = ConcurrentHashMap.newKeySet();
   private static final ConcurrentLinkedQueue<Long> LOCAL_REQUESTS = new ConcurrentLinkedQueue<>();
   private static final Set<Long> PENDING = ConcurrentHashMap.newKeySet();
   private static final ConcurrentLinkedQueue<Long> REQUESTS = new ConcurrentLinkedQueue<>();
   private static final ConcurrentHashMap<Long, WindShelter.StaticEntry> STATIC_CACHE = new ConcurrentHashMap<>();
   private static final Set<Long> STATIC_PENDING = ConcurrentHashMap.newKeySet();
   private static final ConcurrentLinkedQueue<Long> STATIC_REQUESTS = new ConcurrentLinkedQueue<>();
   private static volatile boolean enabled = true;
   private static volatile float effectiveness = 1.0F;
   private static volatile boolean lowCost;
   private static volatile int tick;
   private static volatile ClientLevel currentLevel;
   private static volatile int observerX;
   private static volatile int observerY;
   private static volatile int observerZ;
   private static volatile boolean observerReady;
   private static volatile boolean hasSkylight = true;
   private static int directQueries;
   private static int directCaveQueries;

   private static long caveKey(int x, int y, int z) {
      return BlockPos.asLong(x >> 2, y >> 2, z >> 2);
   }

   private static boolean caveNearObserver(int x, int y, int z) {
      return observerReady && Math.abs((long)x - observerX) <= 40L && Math.abs((long)y - observerY) <= 32L && Math.abs((long)z - observerZ) <= 40L;
   }

   private static boolean withinUsefulDistance(int x, int y, int z) {
      return !observerReady || Math.abs((long)x - observerX) <= 128L && Math.abs((long)y - observerY) <= 96L && Math.abs((long)z - observerZ) <= 128L;
   }

   private static WindShelter.CaveRegion surveyCaveRegion(ClientLevel level, long packed, int now) {
      BlockPos region = BlockPos.of(packed);
      int minX = region.getX() << 2;
      int minZ = region.getZ() << 2;
      int minY = region.getY() << 2;
      int cx = minX + 2;
      int cz = minZ + 2;
      MutableBlockPos probe = new MutableBlockPos();
      if (skyBlockedAround(level, minX, minZ, cx, cz, minY + 4 + 12, probe)) {
         return new WindShelter.CaveRegion(true, 0, now);
      }

      if (skyBlockedAround(level, minX, minZ, cx, cz, minY + 4 - 1, probe)) {
         return new WindShelter.CaveRegion(true, 0, now);
      }

      if (caveNearObserver(cx, minY + 2, cz) && roofedRegionInterior(level, minX, minY, minZ, probe) && verifiedShelteredInterior(level, minX, minY, minZ)) {
         return new WindShelter.CaveRegion(true, 0, now);
      }

      int wallMask = 0;
      if (caveNearObserver(cx, minY + 2, cz)) {
         wallMask = classifyWallInteriorCells(level, minX, minY, minZ, probe);
      }

      return new WindShelter.CaveRegion(false, wallMask, now);
   }

   private static int classifyWallInteriorCells(ClientLevel level, int baseX, int baseY, int baseZ, MutableBlockPos probe) {
      int mask = 0;

      for (int sy = 0; sy < 2; sy++) {
         for (int sz = 0; sz < 2; sz++) {
            for (int sx = 0; sx < 2; sx++) {
               int x = baseX + (sx << 1);
               int y = baseY + (sy << 1);
               int z = baseZ + (sz << 1);
               if (roofedWallCell(level, x, y, z, probe) && verifiedWallCell(level, x, y, z)) {
                  int bit = sx | sz << 1 | sy << 2;
                  mask |= 1 << bit;
               }
            }
         }
      }

      return mask;
   }

   private static boolean roofedWallCell(ClientLevel level, int x, int y, int z, MutableBlockPos probe) {
      for (int dy = 0; dy < 2; dy++) {
         for (int dz = 0; dz < 2; dz++) {
            for (int dx = 0; dx < 2; dx++) {
               probe.set(x + dx, y + dy, z + dz);
               if (level.isOutsideBuildHeight(probe) || !level.hasChunkAt(probe) || canSeeSkyIgnoringLeaves(level, probe)) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   private static boolean verifiedWallCell(ClientLevel level, int x, int y, int z) {
      int checked = 0;
      MutableBlockPos at = new MutableBlockPos();

      for (int i = 0; i < WALL_SAMPLE_OFFSETS.length; i += 3) {
         at.set(x + WALL_SAMPLE_OFFSETS[i], y + WALL_SAMPLE_OFFSETS[i + 1], z + WALL_SAMPLE_OFFSETS[i + 2]);
         BlockState state = level.getBlockState(at);
         if (state.getCollisionShape(level, at).isEmpty()) {
            checked++;
            if (survey(level, at, lowCost) >= 0.19F) {
               return false;
            }
         }
      }

      return checked > 0;
   }

   private static boolean roofedRegionInterior(ClientLevel level, int x, int y, int z, MutableBlockPos probe) {
      for (int dx = 0; dx < 4; dx++) {
         for (int dz = 0; dz < 4; dz++) {
            for (int levelIndex = 0; levelIndex < 2; levelIndex++) {
               int dy = levelIndex == 0 ? 0 : 3;
               probe.set(x + dx, y + dy, z + dz);
               if (level.isOutsideBuildHeight(probe) || !level.hasChunkAt(probe) || canSeeSkyIgnoringLeaves(level, probe)) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   private static boolean verifiedShelteredInterior(ClientLevel level, int x, int y, int z) {
      int edge = 3;

      for (int levelIndex = 0; levelIndex < 2; levelIndex++) {
         int dy = levelIndex == 0 ? 0 : 3;

         for (int cxIndex = 0; cxIndex < 2; cxIndex++) {
            int dx = cxIndex == 0 ? 0 : 3;

            for (int czIndex = 0; czIndex < 2; czIndex++) {
               int dz = czIndex == 0 ? 0 : 3;
               if (survey(level, new BlockPos(x + dx, y + dy, z + dz), lowCost) > 0.05F) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   private static boolean skyBlockedAround(ClientLevel level, int minX, int minZ, int cx, int cz, int y, MutableBlockPos probe) {
      for (int dx = 0; dx < 4; dx++) {
         for (int dz = 0; dz < 4; dz++) {
            probe.set(minX + dx, y, minZ + dz);
            if (level.isOutsideBuildHeight(probe) || !level.hasChunkAt(probe) || canSeeSkyIgnoringLeaves(level, probe)) {
               return false;
            }
         }
      }

      for (int i = 0; i < CAVE_PROBE_OFFSETS.length; i += 2) {
         probe.set(cx + CAVE_PROBE_OFFSETS[i], y, cz + CAVE_PROBE_OFFSETS[i + 1]);
         if (level.isOutsideBuildHeight(probe) || !level.hasChunkAt(probe) || canSeeSkyIgnoringLeaves(level, probe)) {
            return false;
         }
      }

      return true;
   }

   private static int caveRegionStatusOnMiss(int bx, int by, int bz, int now, boolean priority) {
      if (!hasSkylight) {
         return 0;
      }

      long regionKey = caveKey(bx, by, bz);
      WindShelter.CaveRegion result = CAVE_REGIONS.get(regionKey);
      int age = result == null ? Integer.MAX_VALUE : now - result.measuredTick;
      if (result != null && age >= 0 && age <= 90) {
         boolean protectedHere = result.shelteredAt(bx, by, bz);
         return protectedHere ? 1 : 0;
      }

      ClientLevel level = currentLevel;
      if (priority && level != null && Minecraft.getInstance().isSameThread() && directCaveQueries < 2) {
         directCaveQueries++;
         result = surveyCaveRegion(level, regionKey, now);
         CAVE_REGIONS.put(regionKey, result);
         return result.shelteredAt(bx, by, bz) ? 1 : 0;
      }

      Set<Long> pending = priority ? CAVE_LOCAL_PENDING : CAVE_PENDING;
      if (!pending.contains(regionKey) && pending.size() < 256 && pending.add(regionKey)) {
         (priority ? CAVE_LOCAL_REQUESTS : CAVE_REQUESTS).offer(regionKey);
      }

      if (result != null && age >= 0 && age <= 150) {
         return result.shelteredAt(bx, by, bz) ? 1 : 0;
      } else {
         return -1;
      }
   }

   private static boolean cachedCaveShelter(int x, int y, int z, int now) {
      WindShelter.CaveRegion entry = CAVE_REGIONS.get(caveKey(x, y, z));
      return entry != null && entry.shelteredAt(x, y, z) && now >= entry.measuredTick && now - entry.measuredTick <= 150;
   }

   private WindShelter() {
   }

   public static void configure(boolean useShelter, float effect, boolean lowQuality) {
      enabled = useShelter;
      effectiveness = Mth.clamp(effect, 0.0F, 1.0F);
      lowCost = lowQuality;
   }

   public static void setObserverPosition(double x, double y, double z) {
      observerX = Mth.floor(x);
      observerY = Mth.floor(y);
      observerZ = Mth.floor(z);
      observerReady = true;
   }

   private static boolean isNearObserver(int x, int y, int z) {
      return observerReady && Math.abs((long)x - observerX) <= 7L && Math.abs((long)y - observerY) <= 5L && Math.abs((long)z - observerZ) <= 7L;
   }

   private static boolean isWithinNearRing(int x, int y, int z) {
      return observerReady && Math.abs((long)x - observerX) <= 40L && Math.abs((long)y - observerY) <= 22L && Math.abs((long)z - observerZ) <= 40L;
   }

   private static boolean isFresh(WindShelter.Entry entry, int now) {
      return entry != null && now >= entry.tick && now - entry.tick <= 55;
   }

   private static WindShelter.Entry newer(WindShelter.Entry first, WindShelter.Entry second) {
      if (first == null) {
         return second;
      } else if (second == null) {
         return first;
      } else {
         return first.tick >= second.tick ? first : second;
      }
   }

   private static void touch(WindShelter.Entry entry, int now) {
      if (now - entry.lastUsedTick >= 8) {
         entry.lastUsedTick = now;
      }
   }

   public static float exposureAt(double x, double y, double z) {
      return exposureAtInternal(x, y, z, true, false);
   }

   public static float weatherExposureAt(double x, double y, double z) {
      return exposureAtInternal(x, y, z, false, false);
   }

   public static float trackedParticleExposureAt(double x, double y, double z) {
      return exposureAtInternal(x, y, z, true, true);
   }

   public static float nativeEmitterExposureAt(ClientLevel level, double x, double y, double z) {
      float exposure = trackedParticleExposureAt(x, y, z);
      if (exposure >= 0.0F) {
         return exposure;
      } else {
         BlockPos at = BlockPos.containing(x, y, z);
         if (!level.isOutsideBuildHeight(at) && level.hasChunkAt(at) && level.dimensionType().hasSkyLight() && canSeeSkyIgnoringLeaves(level, at)) {
            CACHE.putIfAbsent(at.asLong(), new WindShelter.Entry(1.0F, tick));
            return 1.0F;
         } else {
            return -1.0F;
         }
      }
   }

   public static int shelterTick() {
      return tick;
   }

   private static float exposureAtInternal(double x, double y, double z, boolean prioritizeNearby, boolean markUnknown) {
      if (enabled && !(effectiveness <= 0.0F)) {
         int bx = Mth.floor(x);
         int by = Mth.floor(y);
         int bz = Mth.floor(z);
         long key = BlockPos.asLong(bx, by, bz);
         int now = tick;
         boolean priority = prioritizeNearby && isNearObserver(bx, by, bz);
         boolean nearPriority = prioritizeNearby && !priority && isWithinNearRing(bx, by, bz);
         if (!withinUsefulDistance(bx, by, bz)) {
            return 0.0F;
         }

         WindShelter.Entry local = LOCAL_CACHE.get(key);
         WindShelter.Entry near = NEAR_CACHE.get(key);
         WindShelter.Entry background = CACHE.get(key);
         WindShelter.Entry entry = isFresh(local, now)
            ? local
            : (isFresh(near, now) ? near : (isFresh(background, now) ? background : newer(newer(local, near), background)));
         if (isFresh(entry, now)) {
            touch(entry, now);
            return adjust(entry.exposure);
         }

         int caveStatus = caveRegionStatusOnMiss(bx, by, bz, now, caveNearObserver(bx, by, bz));
         if (caveStatus == 1) {
            return adjust(0.0F);
         }

         if (caveStatus == -1) {
            if (entry != null && now >= entry.tick && now - entry.tick <= 110) {
               touch(entry, now);
               return adjust(entry.exposure);
            } else {
               return markUnknown ? -1.0F : 1.0F;
            }
         } else {
            ClientLevel level = currentLevel;
            if (prioritizeNearby && level != null && Minecraft.getInstance().isSameThread() && directQueries < 4) {
               directQueries++;
               BlockPos pos = BlockPos.of(key);
               if (!level.isOutsideBuildHeight(pos) && level.hasChunkAt(pos)) {
                  float measured = survey(level, pos, lowCost);
                  (priority ? LOCAL_CACHE : (nearPriority ? NEAR_CACHE : CACHE)).put(key, new WindShelter.Entry(measured, now));
                  return adjust(measured);
               }
            }

            if (priority) {
               if (!LOCAL_PENDING.contains(key) && LOCAL_PENDING.size() < 256 && LOCAL_PENDING.add(key)) {
                  LOCAL_REQUESTS.offer(key);
               }
            } else if (nearPriority) {
               if (!NEAR_PENDING.contains(key) && NEAR_PENDING.size() < 512 && NEAR_PENDING.add(key)) {
                  NEAR_REQUESTS.offer(key);
               }
            } else if (!PENDING.contains(key) && PENDING.size() < 384 && PENDING.add(key)) {
               REQUESTS.offer(key);
            }

            if (entry != null && now >= entry.tick && now - entry.tick <= 110) {
               touch(entry, now);
               return adjust(entry.exposure);
            } else {
               return markUnknown ? -1.0F : 1.0F;
            }
         }
      } else {
         return 1.0F;
      }
   }

   public static float exposureAt(BlockPos pos) {
      return exposureAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
   }

   public static float exposureForStaticAnimation(BlockPos pos) {
      if (enabled && !(effectiveness <= 0.0F)) {
         long key = pos.asLong();
         WindShelter.StaticEntry entry = STATIC_CACHE.get(key);
         if (entry == null) {
            if (STATIC_CACHE.size() >= 256) {
               return exposureAt(pos);
            }

            WindShelter.StaticEntry created = new WindShelter.StaticEntry();
            WindShelter.StaticEntry previous = STATIC_CACHE.putIfAbsent(key, created);
            entry = previous != null ? previous : created;
         }

         int now = tick;
         entry.lastUsedTick = now;
         if ((entry.measuredTick == Integer.MIN_VALUE || now - entry.measuredTick >= 40) && STATIC_PENDING.add(key)) {
            STATIC_REQUESTS.offer(key);
         }

         return adjust(entry.exposure);
      } else {
         return 1.0F;
      }
   }

   public static float playerExposure(ClientLevel level, BlockPos pos) {
      if (enabled && !(effectiveness <= 0.0F)) {
         float measured = survey(level, pos, lowCost);
         LOCAL_CACHE.put(pos.asLong(), new WindShelter.Entry(measured, tick));
         if (hasSkylight && measured < 0.1F) {
            long regionKey = caveKey(pos.getX(), pos.getY(), pos.getZ());
            WindShelter.CaveRegion existing = CAVE_REGIONS.get(regionKey);
            if (existing == null || tick - existing.measuredTick > 90) {
               WindShelter.CaveRegion region = surveyCaveRegion(level, regionKey, tick);
               CAVE_REGIONS.put(regionKey, region);
            }
         }

         return adjust(measured);
      } else {
         return 1.0F;
      }
   }

   private static float adjust(float value) {
      return 1.0F - (1.0F - value) * effectiveness;
   }

   public static void tick(ClientLevel level, int gameTick) {
      if (currentLevel != level) {
         clear();
         currentLevel = level;
      }

      tick = gameTick;
      directCaveQueries = 0;
      directQueries = 0;
      hasSkylight = level.dimensionType().hasSkyLight();
      if (enabled) {
         for (int i = 0; i < (lowCost ? 4 : 8); i++) {
            Long key = CAVE_LOCAL_REQUESTS.poll();
            if (key == null) {
               break;
            }

            try {
               WindShelter.CaveRegion existing = CAVE_REGIONS.get(key);
               if (existing == null || gameTick - existing.measuredTick > 90) {
                  BlockPos cell = BlockPos.of(key);
                  int x = (cell.getX() << 2) + 2;
                  int y = (cell.getY() << 2) + 2;
                  int z = (cell.getZ() << 2) + 2;
                  if (withinUsefulDistance(x, y, z)) {
                     WindShelter.CaveRegion region = surveyCaveRegion(level, key, gameTick);
                     CAVE_REGIONS.put(key, region);
                  }
               }
            } finally {
               CAVE_LOCAL_PENDING.remove(key);
            }
         }

         for (int i = 0; i < (lowCost ? 2 : 4); i++) {
            Long key = CAVE_REQUESTS.poll();
            if (key == null) {
               break;
            }

            try {
               WindShelter.CaveRegion existing = CAVE_REGIONS.get(key);
               if (existing == null || gameTick - existing.measuredTick > 90) {
                  BlockPos cell = BlockPos.of(key);
                  if (withinUsefulDistance(cell.getX() << 2, cell.getY() << 2, cell.getZ() << 2)) {
                     WindShelter.CaveRegion region = surveyCaveRegion(level, key, gameTick);
                     CAVE_REGIONS.put(key, region);
                  }
               }
            } finally {
               CAVE_PENDING.remove(key);
            }
         }

         if (gameTick % 40 == 0 || CAVE_REGIONS.size() > 2048) {
            CAVE_REGIONS.entrySet().removeIf(e -> gameTick - e.getValue().measuredTick > 180);
            int excess = CAVE_REGIONS.size() - 2048;
            if (excess > 0) {
               ArrayList<Map.Entry<Long, WindShelter.CaveRegion>> oldest = new ArrayList<>(CAVE_REGIONS.entrySet());
               oldest.sort(
                  Comparator.<Map.Entry<Long, WindShelter.CaveRegion>, Boolean>comparing(e -> e.getValue().hasShelter())
                     .thenComparingInt(e -> e.getValue().measuredTick)
               );

               for (Map.Entry<Long, WindShelter.CaveRegion> entry : oldest) {
                  if (excess <= 0) {
                     break;
                  }

                  if (CAVE_REGIONS.remove(entry.getKey(), entry.getValue())) {
                     excess--;
                  }
               }
            }
         }

         int staticBudget = lowCost ? 1 : 2;

         for (int i = 0; i < staticBudget; i++) {
            Long key = STATIC_REQUESTS.poll();
            if (key == null) {
               break;
            }

            STATIC_PENDING.remove(key);
            WindShelter.StaticEntry entry = STATIC_CACHE.get(key);
            if (entry != null && gameTick - entry.lastUsedTick <= 160) {
               BlockPos pos = BlockPos.of(key);
               if (!level.isOutsideBuildHeight(pos) && level.hasChunkAt(pos)) {
                  entry.exposure = survey(level, pos, lowCost);
                  entry.measuredTick = gameTick;
               }
            }
         }

         int localBudget = lowCost ? 4 : 12;

         for (int i = 0; i < localBudget; i++) {
            Long key = LOCAL_REQUESTS.poll();
            if (key == null) {
               break;
            }

            BlockPos at = BlockPos.of(key);

            try {
               if (!level.isOutsideBuildHeight(at)
                  && level.hasChunkAt(at)
                  && isNearObserver(at.getX(), at.getY(), at.getZ())
                  && !cachedCaveShelter(at.getX(), at.getY(), at.getZ(), gameTick)) {
                  LOCAL_CACHE.put(key, new WindShelter.Entry(survey(level, at, lowCost), gameTick));
               }
            } finally {
               LOCAL_PENDING.remove(key);
            }
         }

         int nearBudget = lowCost ? 5 : 16;

         for (int i = 0; i < nearBudget; i++) {
            Long key = NEAR_REQUESTS.poll();
            if (key == null) {
               break;
            }

            BlockPos at = BlockPos.of(key);

            try {
               if (!level.isOutsideBuildHeight(at)
                  && level.hasChunkAt(at)
                  && isWithinNearRing(at.getX(), at.getY(), at.getZ())
                  && !cachedCaveShelter(at.getX(), at.getY(), at.getZ(), gameTick)) {
                  WindShelter.Entry local = LOCAL_CACHE.get(key);
                  WindShelter.Entry recent = NEAR_CACHE.get(key);
                  if (!isFresh(local, gameTick) && !isFresh(recent, gameTick)) {
                     NEAR_CACHE.put(key, new WindShelter.Entry(survey(level, at, lowCost), gameTick));
                  }
               }
            } finally {
               NEAR_PENDING.remove(key);
            }
         }

         int budget = lowCost ? 1 : 3;

         for (int i = 0; i < budget; i++) {
            Long key = REQUESTS.poll();
            if (key == null) {
               break;
            }

            BlockPos at = BlockPos.of(key);

            try {
               if (!level.isOutsideBuildHeight(at)
                  && level.hasChunkAt(at)
                  && withinUsefulDistance(at.getX(), at.getY(), at.getZ())
                  && !cachedCaveShelter(at.getX(), at.getY(), at.getZ(), gameTick)) {
                  CACHE.put(key, new WindShelter.Entry(survey(level, at, lowCost), gameTick));
               }
            } finally {
               PENDING.remove(key);
            }
         }

         if (gameTick % 20 == 0 || LOCAL_CACHE.size() > 768) {
            trimLocal(gameTick);
         }

         if (gameTick % 20 == 0 || NEAR_CACHE.size() > 2304) {
            trimNear(gameTick);
         }

         if (gameTick % 80 == 0 || CACHE.size() > 768) {
            STATIC_CACHE.entrySet().removeIf(e -> gameTick - e.getValue().lastUsedTick > 160);
            CACHE.entrySet().removeIf(e -> gameTick - e.getValue().tick > 110);
            if (CACHE.size() > 768) {
               int extra = CACHE.size() - 768;

               for (Long key : CACHE.keySet()) {
                  if (extra-- <= 0) {
                     break;
                  }

                  CACHE.remove(key);
               }
            }
         }
      }
   }

   private static void trimLocal(int gameTick) {
      LOCAL_CACHE.entrySet().removeIf(ex -> gameTick - ((WindShelter.Entry)ex.getValue()).lastUsedTick > 165);
      int excess = LOCAL_CACHE.size() - 512;
      if (excess > 0) {
         ArrayList<Map.Entry<Long, WindShelter.Entry>> sorted = new ArrayList<>(LOCAL_CACHE.entrySet());
         sorted.sort(Comparator.comparingInt(ex -> ((WindShelter.Entry)ex.getValue()).lastUsedTick));

         for (Map.Entry<Long, WindShelter.Entry> e : sorted) {
            if (excess <= 0) {
               break;
            }

            if (LOCAL_CACHE.remove(e.getKey(), e.getValue())) {
               excess--;
            }
         }
      }
   }

   private static void trimNear(int gameTick) {
      NEAR_CACHE.entrySet().removeIf(ex -> gameTick - ((WindShelter.Entry)ex.getValue()).lastUsedTick > 165);
      int excess = NEAR_CACHE.size() - 2048;
      if (excess > 0) {
         ArrayList<Map.Entry<Long, WindShelter.Entry>> sorted = new ArrayList<>(NEAR_CACHE.entrySet());
         sorted.sort(Comparator.comparingInt(ex -> ((WindShelter.Entry)ex.getValue()).lastUsedTick));

         for (Map.Entry<Long, WindShelter.Entry> e : sorted) {
            if (excess <= 0) {
               break;
            }

            if (NEAR_CACHE.remove(e.getKey(), e.getValue())) {
               excess--;
            }
         }
      }
   }

   public static void clear() {
      CACHE.clear();
      PENDING.clear();
      REQUESTS.clear();
      NEAR_CACHE.clear();
      NEAR_PENDING.clear();
      NEAR_REQUESTS.clear();
      LOCAL_CACHE.clear();
      LOCAL_PENDING.clear();
      LOCAL_REQUESTS.clear();
      STATIC_CACHE.clear();
      STATIC_PENDING.clear();
      STATIC_REQUESTS.clear();
      CAVE_REGIONS.clear();
      CAVE_PENDING.clear();
      CAVE_LOCAL_PENDING.clear();
      CAVE_LOCAL_REQUESTS.clear();
      CAVE_REQUESTS.clear();
      currentLevel = null;
      tick = 0;
      directQueries = 0;
      directCaveQueries = 0;
      observerReady = false;
      hasSkylight = true;
   }

   private static long key(double x, double y, double z) {
      return BlockPos.asLong(Mth.floor(x), Mth.floor(y), Mth.floor(z));
   }

   private static float survey(ClientLevel level, BlockPos at, boolean cheap) {
      if (!level.dimensionType().hasSkyLight()) {
         return level.dimension() == Level.NETHER ? surveyNetherEnclosure(level, at, cheap) : 1.0F;
      }

      if (!level.hasChunkAt(at)) {
         return 1.0F;
      }

      if (canSeeSkyIgnoringLeaves(level, at)) {
         return 1.0F;
      }

      int distance = cheap ? 4 : 6;
      float open = 0.0F;
      int visible = 0;

      for (Direction dir : Plane.HORIZONTAL) {
         MutableBlockPos sample = at.mutable();
         float openness = 0.0F;

         for (int step = 1; step <= distance; step++) {
            sample.move(dir);
            if (!level.hasChunkAt(sample) || level.isOutsideBuildHeight(sample)) {
               break;
            }

            BlockState state = level.getBlockState(sample);
            boolean porous = state.is(BlockTags.LEAVES) || state.getBlock() instanceof DoorBlock && (Boolean)state.getValue(DoorBlock.OPEN);
            if (!porous && !state.getCollisionShape(level, sample).isEmpty()) {
               break;
            }

            if (canSeeSkyIgnoringLeaves(level, sample)) {
               visible++;
               openness = 1.0F - (step - 1) * 0.055F;
               break;
            }
         }

         open += openness;
      }

      if (visible == 4) {
         return 0.95F;
      }

      float lateral = open / 4.0F;
      return Mth.clamp(lateral * (0.72F + visible * 0.06F), 0.0F, 0.95F);
   }

   private static float surveyNetherEnclosure(ClientLevel level, BlockPos at, boolean cheap) {
      if (level.hasChunkAt(at) && !level.isOutsideBuildHeight(at)) {
         MutableBlockPos probe = at.mutable();
         int roofRise = cheap ? 6 : 8;
         boolean nearRoof = false;

         for (int step = 1; step <= roofRise; step++) {
            probe.set(at.getX(), at.getY() + step, at.getZ());
            if (level.isOutsideBuildHeight(probe) || !level.hasChunkAt(probe)) {
               return 1.0F;
            }

            BlockState state = level.getBlockState(probe);
            if (!state.is(BlockTags.LEAVES) && !state.getCollisionShape(level, probe).isEmpty()) {
               nearRoof = true;
               break;
            }
         }

         if (!nearRoof) {
            return 1.0F;
         }

         int openDirections = 0;
         int distance = cheap ? 4 : 6;

         for (Direction direction : Plane.HORIZONTAL) {
            probe.set(at);
            boolean blocked = false;

            for (int step = 1; step <= distance; step++) {
               probe.move(direction);
               if (level.isOutsideBuildHeight(probe) || !level.hasChunkAt(probe)) {
                  break;
               }

               BlockState state = level.getBlockState(probe);
               boolean porous = state.is(BlockTags.LEAVES) || state.getBlock() instanceof DoorBlock && (Boolean)state.getValue(DoorBlock.OPEN);
               if (!porous && !state.getCollisionShape(level, probe).isEmpty()) {
                  blocked = true;
                  break;
               }
            }

            if (!blocked) {
               openDirections++;
            }
         }
         return switch (openDirections) {
            case 0 -> 0.0F;
            case 1 -> 0.3F;
            case 2 -> 0.62F;
            case 3 -> 0.85F;
            default -> 1.0F;
         };
      } else {
         return 1.0F;
      }
   }

   private static boolean canSeeSkyIgnoringLeaves(ClientLevel level, BlockPos at) {
      if (level.canSeeSky(at)) {
         return true;
      }

      if (!level.isOutsideBuildHeight(at) && level.hasChunkAt(at)) {
         int x = at.getX();
         int z = at.getZ();
         int roofTop = Math.min(level.getMaxBuildHeight(), level.getHeight(Types.MOTION_BLOCKING, x, z));
         MutableBlockPos probe = new MutableBlockPos();

         for (int y = at.getY(); y < roofTop; y++) {
            probe.set(x, y, z);
            BlockState block = level.getBlockState(probe);
            if (!block.is(BlockTags.LEAVES) && (!block.getCollisionShape(level, probe).isEmpty() || block.canOcclude())) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private record CaveRegion(boolean sheltered, int wallInteriorMask, int measuredTick) {
      boolean shelteredAt(int x, int y, int z) {
         if (this.sheltered) {
            return true;
         }

         int bit = x >> 1 & 1 | (z >> 1 & 1) << 1 | (y >> 1 & 1) << 2;
         return (this.wallInteriorMask & 1 << bit) != 0;
      }

      boolean hasShelter() {
         return this.sheltered || this.wallInteriorMask != 0;
      }
   }

   private static final class Entry {
      final float exposure;
      final int tick;
      volatile int lastUsedTick;

      Entry(float exposure, int tick) {
         this.exposure = exposure;
         this.tick = tick;
         this.lastUsedTick = tick;
      }
   }

   private static final class StaticEntry {
      volatile float exposure = 1.0F;
      volatile int measuredTick = Integer.MIN_VALUE;
      volatile int lastUsedTick;
   }
}
