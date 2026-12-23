package com.macatmovie.livingwind.wind;

import net.minecraft.util.Mth;

public final class WindMath {
   private WindMath() {
   }

   public static float normalizeDegrees(float degrees) {
      float d = degrees % 360.0F;
      return d < 0.0F ? d + 360.0F : d;
   }

   public static float shortestDeltaDegrees(float from, float to) {
      return Mth.wrapDegrees(to - from);
   }

   public static float approach(float current, float target, float amount) {
      return current < target ? Math.min(current + amount, target) : Math.max(current - amount, target);
   }

   public static float approachDegrees(float current, float target, float amount) {
      float delta = shortestDeltaDegrees(current, target);
      return Math.abs(delta) <= amount ? normalizeDegrees(target) : normalizeDegrees(current + Math.copySign(amount, delta));
   }

   public static float visualDriftBoost(float strength) {
      return 1.0F + 0.6F * (float)Math.pow(Mth.clamp(strength / 2.0F, 0.0F, 1.0F), 1.1);
   }

   public static float windX(float strength, float directionDegrees) {
      return (float)(-Math.sin(Math.toRadians(directionDegrees)) * strength);
   }

   public static float windZ(float strength, float directionDegrees) {
      return (float)(Math.cos(Math.toRadians(directionDegrees)) * strength);
   }
}
