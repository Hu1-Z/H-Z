package dev.rilith.swinginglanterns.physics;

public final class LanternWindForce {
   public static final float MAX_TILT_DEGREES = 24.0F;
   public static final float MAX_FORCE_TILT_DEGREES = 38.0F;

   private LanternWindForce() {
   }

   public static double accelX(double gravityRadians, float tiltZ) {
      return gravityRadians * Math.tan(Math.toRadians(clampForceTilt(tiltZ)));
   }

   public static double accelZ(double gravityRadians, float tiltX) {
      return -gravityRadians * Math.tan(Math.toRadians(clampForceTilt(tiltX)));
   }

   public static float clampTilt(float tiltDegrees) {
      return Math.max(-24.0F, Math.min(24.0F, tiltDegrees));
   }

   private static float clampForceTilt(float tiltDegrees) {
      return Math.max(-38.0F, Math.min(38.0F, tiltDegrees));
   }
}
