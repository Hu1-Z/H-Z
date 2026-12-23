package com.raiiiden.packengine.client;

public final class CameraAnimationState {
   private static final long MAX_AGE_MS = 250L;
   private static float pitchRad;
   private static float yawRad;
   private static float rollRad;
   private static long lastUpdateMs = 0L;

   private CameraAnimationState() {
   }

   public static void update(float pitchRad, float yawRad, float rollRad) {
      CameraAnimationState.pitchRad = pitchRad;
      CameraAnimationState.yawRad = yawRad;
      CameraAnimationState.rollRad = rollRad;
      lastUpdateMs = System.currentTimeMillis();
   }

   public static boolean isFresh() {
      return System.currentTimeMillis() - lastUpdateMs <= 250L;
   }

   public static float pitchRad() {
      return pitchRad;
   }

   public static float yawRad() {
      return yawRad;
   }

   public static float rollRad() {
      return rollRad;
   }
}
