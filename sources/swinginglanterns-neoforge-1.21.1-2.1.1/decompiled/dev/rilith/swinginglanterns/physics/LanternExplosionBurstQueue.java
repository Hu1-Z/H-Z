package dev.rilith.swinginglanterns.physics;

import java.util.ArrayList;
import java.util.List;

public final class LanternExplosionBurstQueue {
   public static final long MAX_AGE_TICKS = 4L;
   public static final double MAX_IMPACT_IMPULSE = 0.32;
   private static final int CAPACITY = 8;
   private static final List<LanternExplosionBurstQueue.Burst> BURSTS = new ArrayList<>(8);
   private static long sequence = 0L;

   private LanternExplosionBurstQueue() {
   }

   public static synchronized long record(double x, double y, double z, double radius, double speed, long tick) {
      if (radius > 0.0 && speed > 0.0 && Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)) {
         pruneOlderThan(tick);
         if (BURSTS.size() >= 8) {
            BURSTS.remove(0);
         }

         BURSTS.add(new LanternExplosionBurstQueue.Burst(x, y, z, radius, speed, tick, ++sequence));
         return sequence;
      } else {
         return sequence;
      }
   }

   public static synchronized List<LanternExplosionBurstQueue.Burst> since(long lastSeenSequence, long nowTick) {
      if (BURSTS.isEmpty()) {
         return List.of();
      }

      pruneOlderThan(nowTick);
      List<LanternExplosionBurstQueue.Burst> fresh = null;

      for (LanternExplosionBurstQueue.Burst burst : BURSTS) {
         if (burst.sequence() > lastSeenSequence) {
            if (fresh == null) {
               fresh = new ArrayList<>(BURSTS.size());
            }

            fresh.add(burst);
         }
      }

      return fresh == null ? List.of() : fresh;
   }

   public static synchronized long currentSequence() {
      return sequence;
   }

   public static synchronized void clear() {
      BURSTS.clear();
   }

   public static double speedAt(double distance, double radius, double speed) {
      if (radius > 0.0 && distance <= radius && Double.isFinite(distance)) {
         double falloff = speed * (1.0 - distance / radius);
         return falloff > 1.0E-4 ? falloff : 0.0;
      } else {
         return 0.0;
      }
   }

   public static double impactImpulseScale(double speed, double forceMultiplier) {
      double mass = Math.max(0.045, Math.min(0.16, 0.045 + speed * 0.022));
      return mass * Math.max(0.15, forceMultiplier);
   }

   private static void pruneOlderThan(long nowTick) {
      BURSTS.removeIf(burst -> {
         long age = nowTick - burst.tick();
         return age > 4L || age < 0L;
      });
   }

   public record Burst(double x, double y, double z, double radius, double speed, long tick, long sequence) {
   }
}
