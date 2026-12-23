package dev.rilith.swinginglanterns.client.render;

import dev.rilith.swinginglanterns.physics.BoundedRecentEventQueue;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class ProjectileImpactTracker {
   private static final int MAX_STORED_IMPACTS = 1024;
   private static final int MAX_IMPACTS_PER_LANTERN = 16;
   private static final long STALE_IMPACT_TTL_TICKS = 20L;
   private static final double HIT_POINT_DEDUP_EPSILON_SQ = 1.0E-8;
   private static final Map<Level, ProjectileImpactTracker.WorldImpacts> RECENT_IMPACTS = new WeakHashMap<>();

   private ProjectileImpactTracker() {
   }

   public static synchronized void recordImpact(
      Level world,
      BlockPos lanternPos,
      double velocityX,
      double velocityY,
      double velocityZ,
      float fallbackDirectionX,
      float fallbackDirectionZ,
      double hitX,
      double hitY,
      double hitZ,
      int targetOffsetX,
      int targetOffsetY,
      int targetOffsetZ,
      int linkIndex,
      int sourceEntityId,
      long worldTime
   ) {
      if (world != null
         && lanternPos != null
         && Double.isFinite(velocityX)
         && Double.isFinite(velocityY)
         && Double.isFinite(velocityZ)
         && Float.isFinite(fallbackDirectionX)
         && Float.isFinite(fallbackDirectionZ)
         && Double.isFinite(hitX)
         && Double.isFinite(hitY)
         && Double.isFinite(hitZ)) {
         float directionLengthSq = fallbackDirectionX * fallbackDirectionX + fallbackDirectionZ * fallbackDirectionZ;
         if (directionLengthSq > 1.0E-8F) {
            float inverseLength = (float)(1.0 / Math.sqrt(directionLengthSq));
            fallbackDirectionX *= inverseLength;
            fallbackDirectionZ *= inverseLength;
         } else {
            fallbackDirectionX = 0.0F;
            fallbackDirectionZ = 0.0F;
         }

         ProjectileImpactTracker.Impact impact = new ProjectileImpactTracker.Impact(
            worldTime,
            velocityX,
            velocityY,
            velocityZ,
            fallbackDirectionX,
            fallbackDirectionZ,
            hitX,
            hitY,
            hitZ,
            targetOffsetX,
            targetOffsetY,
            targetOffsetZ,
            linkIndex,
            sourceEntityId
         );
         ProjectileImpactTracker.WorldImpacts worldImpacts = getOrCreateWorldImpacts(world);
         pruneStale(worldImpacts, worldTime);
         long key = lanternPos.asLong();
         BoundedRecentEventQueue<ProjectileImpactTracker.Impact> queue = (BoundedRecentEventQueue<ProjectileImpactTracker.Impact>)worldImpacts.impacts.get(key);
         if (queue == null) {
            queue = new BoundedRecentEventQueue<>(16, ProjectileImpactTracker.Impact::tick);
            worldImpacts.impacts.put(key, queue);
         }

         int sizeBefore = queue.size();
         if (queue.offerIfNotDuplicate(impact, ProjectileImpactTracker::isDuplicateCallback)) {
            worldImpacts.impactCount = worldImpacts.impactCount + (queue.size() - sizeBefore);

            while (worldImpacts.impactCount > 1024) {
               evictOldest(worldImpacts);
            }
         }
      }
   }

   public static void recordImpact(Level world, BlockPos pos, float horizontalSpeed, float directionX, float directionZ, long worldTime) {
      float clampedSpeed = Math.max(0.0F, horizontalSpeed);
      recordImpact(
         world,
         pos,
         directionX * clampedSpeed,
         0.0,
         directionZ * clampedSpeed,
         directionX,
         directionZ,
         pos == null ? 0.0 : pos.getX() + 0.5,
         pos == null ? 0.0 : pos.getY() + 0.5,
         pos == null ? 0.0 : pos.getZ() + 0.5,
         0,
         0,
         0,
         -1,
         -1,
         worldTime
      );
   }

   public static List<ProjectileImpactTracker.Impact> consumeImpacts(Level world, BlockPos pos, long worldTime, int maxAgeTicks) {
      return consumeImpacts(world, pos, worldTime, maxAgeTicks, 16);
   }

   public static synchronized List<ProjectileImpactTracker.Impact> consumeImpacts(Level world, BlockPos pos, long worldTime, int maxAgeTicks, int maxCount) {
      if (world != null && pos != null && maxAgeTicks > 0 && maxCount > 0) {
         ProjectileImpactTracker.WorldImpacts worldImpacts = RECENT_IMPACTS.get(world);
         if (worldImpacts == null) {
            return List.of();
         }

         long key = pos.asLong();
         BoundedRecentEventQueue<ProjectileImpactTracker.Impact> queue = (BoundedRecentEventQueue<ProjectileImpactTracker.Impact>)worldImpacts.impacts.get(key);
         if (queue == null) {
            return List.of();
         }

         int sizeBefore = queue.size();
         List<ProjectileImpactTracker.Impact> drained = queue.drainRecent(worldTime, maxAgeTicks, maxCount);
         worldImpacts.impactCount = worldImpacts.impactCount - (sizeBefore - queue.size());
         removeEmptyQueue(world, worldImpacts, key, queue);
         return drained;
      } else {
         return List.of();
      }
   }

   public static ProjectileImpactTracker.Impact consumeImpact(Level world, BlockPos pos, long worldTime, int maxAgeTicks) {
      List<ProjectileImpactTracker.Impact> impacts = consumeImpacts(world, pos, worldTime, maxAgeTicks, 1);
      return impacts.isEmpty() ? null : impacts.get(0);
   }

   public static synchronized void clear(Level world) {
      if (world != null) {
         RECENT_IMPACTS.remove(world);
      }
   }

   public static synchronized void clear() {
      RECENT_IMPACTS.clear();
   }

   private static ProjectileImpactTracker.WorldImpacts getOrCreateWorldImpacts(Level world) {
      ProjectileImpactTracker.WorldImpacts impacts = RECENT_IMPACTS.get(world);
      if (impacts == null) {
         impacts = new ProjectileImpactTracker.WorldImpacts();
         RECENT_IMPACTS.put(world, impacts);
      }

      return impacts;
   }

   private static void pruneStale(ProjectileImpactTracker.WorldImpacts worldImpacts, long worldTime) {
      Iterator<Entry<BoundedRecentEventQueue<ProjectileImpactTracker.Impact>>> iterator = worldImpacts.impacts.long2ObjectEntrySet().iterator();

      while (iterator.hasNext()) {
         BoundedRecentEventQueue<ProjectileImpactTracker.Impact> queue = (BoundedRecentEventQueue<ProjectileImpactTracker.Impact>)iterator.next().getValue();
         worldImpacts.impactCount = worldImpacts.impactCount - queue.prune(worldTime, 20L);
         if (queue.isEmpty()) {
            iterator.remove();
         }
      }
   }

   private static void evictOldest(ProjectileImpactTracker.WorldImpacts worldImpacts) {
      long oldestKey = 0L;
      long oldestTick = Long.MAX_VALUE;
      boolean found = false;
      ObjectIterator queue = worldImpacts.impacts.long2ObjectEntrySet().iterator();

      while (queue.hasNext()) {
         Entry<BoundedRecentEventQueue<ProjectileImpactTracker.Impact>> entry = (Entry<BoundedRecentEventQueue<ProjectileImpactTracker.Impact>>)queue.next();
         long tick = ((BoundedRecentEventQueue)entry.getValue()).oldestTimestamp();
         if (!found || tick < oldestTick) {
            oldestKey = entry.getLongKey();
            oldestTick = tick;
            found = true;
         }
      }

      if (!found) {
         worldImpacts.impactCount = 0;
      } else {
         BoundedRecentEventQueue<ProjectileImpactTracker.Impact> queuex = (BoundedRecentEventQueue<ProjectileImpactTracker.Impact>)worldImpacts.impacts
            .get(oldestKey);
         if (queuex != null && queuex.pollOldest() != null) {
            worldImpacts.impactCount--;
         }

         if (queuex != null && queuex.isEmpty()) {
            worldImpacts.impacts.remove(oldestKey);
         }
      }
   }

   private static void removeEmptyQueue(
      Level world, ProjectileImpactTracker.WorldImpacts worldImpacts, long key, BoundedRecentEventQueue<ProjectileImpactTracker.Impact> queue
   ) {
      if (queue.isEmpty()) {
         worldImpacts.impacts.remove(key);
         if (worldImpacts.impacts.isEmpty()) {
            RECENT_IMPACTS.remove(world);
         }
      }
   }

   private static boolean isDuplicateCallback(ProjectileImpactTracker.Impact existing, ProjectileImpactTracker.Impact incoming) {
      if (existing.sourceEntityId() >= 0
         && incoming.sourceEntityId() >= 0
         && existing.sourceEntityId() == incoming.sourceEntityId()
         && existing.tick() == incoming.tick()
         && existing.targetOffsetX() == incoming.targetOffsetX()
         && existing.targetOffsetY() == incoming.targetOffsetY()
         && existing.targetOffsetZ() == incoming.targetOffsetZ()
         && existing.linkIndex() == incoming.linkIndex()) {
         double dx = existing.hitX() - incoming.hitX();
         double dy = existing.hitY() - incoming.hitY();
         double dz = existing.hitZ() - incoming.hitZ();
         return dx * dx + dy * dy + dz * dz <= 1.0E-8;
      } else {
         return false;
      }
   }

   public record Impact(
      long tick,
      double velocityX,
      double velocityY,
      double velocityZ,
      float directionX,
      float directionZ,
      double hitX,
      double hitY,
      double hitZ,
      int targetOffsetX,
      int targetOffsetY,
      int targetOffsetZ,
      int linkIndex,
      int sourceEntityId
   ) {
      public float horizontalSpeed() {
         return (float)Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
      }

      public double speed() {
         return Math.sqrt(this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ);
      }

      public boolean hitChain() {
         return this.linkIndex >= 0;
      }
   }

   private static final class WorldImpacts {
      private final Long2ObjectOpenHashMap<BoundedRecentEventQueue<ProjectileImpactTracker.Impact>> impacts = new Long2ObjectOpenHashMap();
      private int impactCount;
   }
}
