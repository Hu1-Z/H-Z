package dev.rilith.swinginglanterns.client.util;

import dev.rilith.swinginglanterns.SwingingLanterns;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.lang.ref.WeakReference;

public final class LanternParticlePoses {
   public static final long MAX_AGE_TICKS = 100L;
   static final long PRUNE_INTERVAL_TICKS = 100L;
   static final long CAPTURE_SELF_CHECK_TICKS = 600L;
   private static final WeakReference<Object> NO_LEVEL = new WeakReference<>(null);
   private static final Long2ObjectOpenHashMap<LanternParticlePoses.Pose> POSES = new Long2ObjectOpenHashMap();
   private static WeakReference<Object> boundLevel = NO_LEVEL;
   private static Thread owner;
   private static long lastPruneTick = Long.MIN_VALUE;
   private static long firstPutTick = Long.MIN_VALUE;
   private static boolean selfCheckReported;

   private LanternParticlePoses() {
   }

   private static boolean onOwnerThread() {
      if (owner == null) {
         owner = Thread.currentThread();
         return true;
      } else {
         return owner == Thread.currentThread();
      }
   }

   public static boolean isEmpty() {
      return POSES.isEmpty();
   }

   public static void bindLevel(Object level) {
      if (onOwnerThread()) {
         if (level != boundLevel.get()) {
            POSES.clear();
            boundLevel = level == null ? NO_LEVEL : new WeakReference<>(level);
            lastPruneTick = Long.MIN_VALUE;
            firstPutTick = Long.MIN_VALUE;
         }
      }
   }

   public static void put(long key, Object block, long gameTime, float[] affine) {
      if (onOwnerThread()) {
         LanternParticlePoses.Pose pose = (LanternParticlePoses.Pose)POSES.get(key);
         if (pose == null) {
            pose = new LanternParticlePoses.Pose();
            POSES.put(key, pose);
         }

         pose.block = block;
         pose.gameTime = gameTime;
         System.arraycopy(affine, 0, pose.matrix, 0, 12);
         if (firstPutTick == Long.MIN_VALUE) {
            firstPutTick = gameTime;
         }

         pruneIfDue(gameTime);
      }
   }

   public static LanternParticlePoses.Pose find(Object level, long key, long gameTime) {
      if (onOwnerThread() && level != null && level == boundLevel.get()) {
         LanternParticlePoses.Pose pose = (LanternParticlePoses.Pose)POSES.get(key);
         if (pose == null) {
            return null;
         } else {
            return isFresh(pose, gameTime) ? pose : null;
         }
      } else {
         return null;
      }
   }

   private static boolean isFresh(LanternParticlePoses.Pose pose, long gameTime) {
      return Math.abs(gameTime - pose.gameTime) <= 100L;
   }

   public static void clear() {
      POSES.clear();
      boundLevel = NO_LEVEL;
      owner = null;
      lastPruneTick = Long.MIN_VALUE;
      firstPutTick = Long.MIN_VALUE;
      selfCheckReported = false;
   }

   static void pruneIfDue(long gameTime) {
      if (lastPruneTick == Long.MIN_VALUE || Math.abs(gameTime - lastPruneTick) >= 100L) {
         lastPruneTick = gameTime;
         POSES.values().removeIf(pose -> !isFresh(pose, gameTime));
         if (!selfCheckReported && !LanternParticleFollow.captureBound() && firstPutTick != Long.MIN_VALUE && gameTime - firstPutTick > 600L) {
            SwingingLanterns.LOGGER
               .warn(
                  "Lantern particle follow inactive: the ClientLevel.doAnimateTick hook did not bind (another mod replaced the Block.animateTick call); lantern particles stay where the still lantern was"
               );
            selfCheckReported = true;
         }

         if (LanternParticleFollow.DEBUG) {
            SwingingLanterns.LOGGER.info(LanternParticleFollow.statsLine(POSES.size()));
         }
      }
   }

   public static final class Pose {
      final float[] matrix = new float[12];
      Object block;
      long gameTime;

      public Object block() {
         return this.block;
      }

      public float[] matrix() {
         return this.matrix;
      }
   }
}
