package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

public final class FwaWindMotion {
   private static final ConcurrentHashMap<FwaWindMotion.MotionKey, FwaWindMotion.MotionEntry> MOTIONS = new ConcurrentHashMap<>();
   private static final int MAX_MOTIONS = 512;
   private static final long UNUSED_NANOS = 30000000000L;
   private static volatile long lastPruneNs;

   public static FwaWindMotion.Smoother smootherFor(BlockPos pos, FwaWindMotion.ObjectType type) {
      long now = System.nanoTime();
      FwaWindMotion.MotionKey key = new FwaWindMotion.MotionKey(pos.asLong(), type);
      FwaWindMotion.MotionEntry entry = MOTIONS.computeIfAbsent(key, k -> new FwaWindMotion.MotionEntry(now));
      entry.lastSeenNs = now;
      if (now - lastPruneNs > 10000000000L && (MOTIONS.size() > 512 || now - lastPruneNs > 30000000000L)) {
         lastPruneNs = now;
         MOTIONS.entrySet().removeIf(e -> now - e.getValue().lastSeenNs > 30000000000L);
         if (MOTIONS.size() > 512) {
            int extra = MOTIONS.size() - 512;

            for (FwaWindMotion.MotionKey stale : MOTIONS.keySet()) {
               if (extra-- <= 0) {
                  break;
               }

               MOTIONS.remove(stale);
            }
         }
      }

      return entry.motion;
   }

   public static void reset() {
      MOTIONS.clear();
      lastPruneNs = 0L;
   }

   private FwaWindMotion() {
   }

   public static FwaWindMotion.Angles swingingForTick(
      BlockPos pos, float originalX, float originalZ, float originalSpin, FwaWindMotion.ObjectType type, double nowTick
   ) {
      return ClientWindConfig.FWA_WIND_COMPAT.get() && ClientWindState.hasServerState() && !(ClientWindConfig.FWA_WIND_IMPACT.get() <= 0.0)
         ? smootherFor(pos, type).swingAtTick(pos, originalX, originalZ, originalSpin, type, nowTick)
         : new FwaWindMotion.Angles(originalX, originalZ, originalSpin);
   }

   public static FwaWindMotion.Angles swinging(
      BlockPos pos, float originalX, float originalZ, float originalSpin, FwaWindMotion.ObjectType type, FwaWindMotion.Smoother motion
   ) {
      if ((Boolean)ClientWindConfig.FWA_WIND_COMPAT.get() && ClientWindState.hasServerState()) {
         float multiplier = (type == FwaWindMotion.ObjectType.CHAIN
               ? (Double)ClientWindConfig.FWA_CHAIN_INTENSITY.get()
               : (Double)ClientWindConfig.FWA_LANTERN_INTENSITY.get())
            .floatValue();
         float impact = ((Double)ClientWindConfig.FWA_WIND_IMPACT.get()).floatValue();
         float wind = localWind(pos);
         if (impact <= 0.0F) {
            return new FwaWindMotion.Angles(originalX, originalZ, originalSpin);
         }

         if (multiplier <= 0.0F) {
            return new FwaWindMotion.Angles(originalX * 0.15F, originalZ * 0.15F, originalSpin * 0.15F);
         }

         float magnitude = Mth.clamp(wind / 2.0F, 0.0F, 1.2F);
         float secondary = 0.14F + magnitude * 0.35F;
         float gust = Math.min(0.6F, ClientWindState.gustStrength() * 0.22F);
         float amplitude = (type == FwaWindMotion.ObjectType.LANTERN ? 20.0F : 15.0F) * multiplier * impact * (float)Math.pow(magnitude, 1.12) * (1.0F + gust);
         amplitude = Mth.clamp(amplitude, 0.0F, type == FwaWindMotion.ObjectType.LANTERN ? 65.0F : 55.0F);
         float phaseOffset = pos.getX() * 0.16F + pos.getZ() * 0.19F;
         float pulse = 0.67F + 0.33F * motion.pulse(phaseOffset, 0.85F + magnitude * 0.85F);
         float wx = WindMath.windX(1.0F, ClientWindState.directionDegrees());
         float wz = WindMath.windZ(1.0F, ClientWindState.directionDegrees());
         float x = originalX * secondary - wz * amplitude * pulse;
         float z = originalZ * secondary + wx * amplitude * pulse;
         float spin = originalSpin * (0.18F + magnitude * 0.35F);
         return new FwaWindMotion.Angles(x, z, spin);
      } else {
         return new FwaWindMotion.Angles(originalX, originalZ, originalSpin);
      }
   }

   private static float localWind(BlockPos pos) {
      if (!ClientWindState.hasServerState()) {
         return 0.0F;
      }

      float exposure = WindShelter.exposureForStaticAnimation(pos);
      return ClientWindState.altitudeStrength() * exposure;
   }

   public record Angles(float x, float z, float spin) {
   }

   private static final class MotionEntry {
      final FwaWindMotion.Smoother motion = new FwaWindMotion.Smoother();
      volatile long lastSeenNs;

      MotionEntry(long now) {
         this.lastSeenNs = now;
      }
   }

   private record MotionKey(long pos, FwaWindMotion.ObjectType type) {
   }

   public enum ObjectType {
      CHAIN,
      LANTERN;
   }

   public static final class Smoother {
      private boolean initialized;
      private long previousNs;
      private long previousPhaseNs;
      private boolean phaseInitialized;
      private double phase;
      private float x;
      private float z;
      private float spin;
      private boolean cachedSwingTick;
      private long swingTickBits;
      private FwaWindMotion.Angles cachedSwing;

      public FwaWindMotion.Angles swingAtTick(BlockPos pos, float baseX, float baseZ, float baseSpin, FwaWindMotion.ObjectType type, double nowTick) {
         long tickBits = Double.doubleToLongBits(nowTick);
         if (this.cachedSwingTick && this.swingTickBits == tickBits) {
            return this.cachedSwing;
         }

         FwaWindMotion.Angles original = new FwaWindMotion.Angles(baseX, baseZ, baseSpin);
         this.begin(original);
         FwaWindMotion.Angles updated = this.update(FwaWindMotion.swinging(pos, baseX, baseZ, baseSpin, type, this));
         this.swingTickBits = tickBits;
         this.cachedSwing = updated;
         this.cachedSwingTick = true;
         return updated;
      }

      public float pulse(float offset, float radiansPerSecond) {
         return this.pulse(offset, radiansPerSecond, System.nanoTime());
      }

      public float pulse(float offset, float radiansPerSecond, long nowNs) {
         if (!this.phaseInitialized) {
            this.phaseInitialized = true;
            this.previousPhaseNs = nowNs;
            this.phase = offset;
         } else {
            double seconds = Math.max(0.0, Math.min((nowNs - this.previousPhaseNs) * 1.0E-9, 0.1));
            this.previousPhaseNs = nowNs;
            this.phase = (this.phase + radiansPerSecond * seconds) % (Math.PI * 2);
         }

         return (float)Math.sin(this.phase);
      }

      public void begin(FwaWindMotion.Angles original) {
         if (!this.initialized) {
            this.initialized = true;
            this.previousNs = System.nanoTime();
            this.x = original.x();
            this.z = original.z();
            this.spin = original.spin();
         }
      }

      public FwaWindMotion.Angles update(FwaWindMotion.Angles target) {
         return this.update(target, System.nanoTime());
      }

      public FwaWindMotion.Angles update(FwaWindMotion.Angles target, long nowNs) {
         if (!this.initialized) {
            this.initialized = true;
            this.previousNs = nowNs;
            this.x = target.x();
            this.z = target.z();
            this.spin = target.spin();
            return target;
         }

         double seconds = (nowNs - this.previousNs) * 1.0E-9;
         this.previousNs = nowNs;
         if (!(seconds > 1.5) && !(seconds < 0.0)) {
            double alpha = 1.0 - Math.exp(-Math.min(seconds, 0.1) / 0.22);
            this.x = this.x + (target.x() - this.x) * (float)alpha;
            this.z = this.z + (target.z() - this.z) * (float)alpha;
            this.spin = this.spin + (target.spin() - this.spin) * (float)alpha;
         } else {
            this.x = target.x();
            this.z = target.z();
            this.spin = target.spin();
         }

         return new FwaWindMotion.Angles(this.x, this.z, this.spin);
      }

      public void reset() {
         this.initialized = false;
         this.phaseInitialized = false;
         this.cachedSwingTick = false;
      }
   }
}
