package dev.rilith.swinginglanterns.physics;

public final class LanternPhysicsMath {
   private LanternPhysicsMath() {
   }

   public static float modalEnergySq(float firstX, float firstZ, float secondX, float secondZ) {
      return firstX * firstX + firstZ * firstZ + secondX * secondX + secondZ * secondZ;
   }

   public static float magnitudeClampScale(float x, float z, float maxMagnitude) {
      if (!Float.isFinite(maxMagnitude) || maxMagnitude < 0.0F) {
         throw new IllegalArgumentException("maxMagnitude must be finite and non-negative");
      }

      if (maxMagnitude == 0.0F) {
         return 0.0F;
      }

      double magnitudeSq = (double)x * x + (double)z * z;
      double maxMagnitudeSq = (double)maxMagnitude * maxMagnitude;
      return magnitudeSq <= maxMagnitudeSq ? 1.0F : (float)(maxMagnitude / Math.sqrt(magnitudeSq));
   }
}
