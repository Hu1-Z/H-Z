package com.macatmovie.livingwind.compat;

public final class CreateWindmillScaling {
   public static final float CALM_RPM = 0.1F;
   private static final float CALM_BLEND_WIND = 0.1F;

   private CreateWindmillScaling() {
   }

   public static float multiplier(float windStrength, float minimum, float maximum) {
      float t = Math.max(0.0F, Math.min(1.0F, windStrength / 2.0F));
      return minimum + (maximum - minimum) * t;
   }

   public static float targetRpm(float vanillaRpm, float windStrength, float minimum, float maximum, float rpmStep) {
      if (vanillaRpm <= 0.0F) {
         return 0.0F;
      }

      if (windStrength <= 0.0F) {
         return 0.1F;
      }

      float target = vanillaRpm * multiplier(windStrength, minimum, maximum);
      if (windStrength < 0.1F) {
         float blend = windStrength / 0.1F;
         blend = blend * blend * (3.0F - 2.0F * blend);
         target = 0.1F + (target - 0.1F) * blend;
      }

      float step = target < 1.0F ? 0.1F : Math.max(0.25F, rpmStep);
      return Math.max(0.1F, Math.round(target / step) * step);
   }

   public static float approachRpm(float current, float target, float maxStep, float minDelta) {
      float threshold = target < 1.0F ? Math.min(0.05F, minDelta) : Math.max(0.01F, minDelta);
      if (Math.abs(target - current) < threshold) {
         return current;
      }

      float delta = Math.max(-Math.max(0.25F, maxStep), Math.min(Math.max(0.25F, maxStep), target - current));
      return current + delta;
   }
}
