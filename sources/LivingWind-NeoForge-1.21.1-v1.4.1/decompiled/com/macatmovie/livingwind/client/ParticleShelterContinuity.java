package com.macatmovie.livingwind.client;

public final class ParticleShelterContinuity {
   private static final int MISS_GRACE_TICKS = 6;
   private static final int PARTIAL_GRACE_TICKS = 3;
   private static final float SHELTER_THRESHOLD = 0.2F;
   private static final float CLEARLY_EXPOSED = 0.65F;

   private ParticleShelterContinuity() {
   }

   public static float easeVisualExposure(float previous, float target) {
      if (Float.isNaN(previous)) {
         return target;
      }

      float step = target < previous ? 0.18F : 0.26F;
      float result = previous + (target - previous) * step;
      return Math.abs(target - result) < 0.005F ? target : result;
   }

   public static float resolve(float measured, int now, int lastShelteredTick, int x, int y, int z, int shelteredX, int shelteredY, int shelteredZ) {
      if (measured >= 0.0F && measured < 0.2F) {
         return 0.0F;
      }

      if (measured >= 0.65F) {
         return measured;
      }

      if (lastShelteredTick >= 0
         && now >= lastShelteredTick
         && now - lastShelteredTick <= 6
         && Math.abs(x - shelteredX) <= 1
         && Math.abs(y - shelteredY) <= 2
         && Math.abs(z - shelteredZ) <= 1) {
         if (measured < 0.0F) {
            return 0.0F;
         }

         if (now - lastShelteredTick <= 3) {
            return 0.0F;
         }
      }

      return measured < 0.0F ? 1.0F : measured;
   }
}
