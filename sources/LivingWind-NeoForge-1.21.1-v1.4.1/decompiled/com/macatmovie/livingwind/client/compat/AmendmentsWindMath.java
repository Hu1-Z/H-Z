package com.macatmovie.livingwind.client.compat;

public final class AmendmentsWindMath {
   private AmendmentsWindMath() {
   }

   public static double projection(double windX, double windZ, double axisX, double axisZ) {
      double length = Math.hypot(axisX, axisZ);
      if (!(length < 1.0E-6) && Double.isFinite(length)) {
         double component = (windZ * axisX - windX * axisZ) / length;
         return Double.isFinite(component) ? Math.max(-1.0, Math.min(1.0, component)) : 0.0;
      } else {
         return 0.0;
      }
   }

   public static double impulse(double strength, double multiplier, double exposure, double projectedWind, double flutter) {
      if (!Double.isFinite(strength) || !Double.isFinite(multiplier) || !Double.isFinite(exposure) || !Double.isFinite(projectedWind)) {
         return 0.0;
      } else if (!(strength <= 0.0) && !(multiplier <= 0.0) && !(exposure <= 0.0)) {
         double localWind = Math.min(3.0, Math.max(0.0, strength * multiplier * exposure));
         double variability = 0.9 + 0.1 * Math.sin(flutter);
         return Math.max(-0.16, Math.min(0.16, 0.075 * localWind * Math.max(-1.0, Math.min(1.0, projectedWind)) * variability));
      } else {
         return 0.0;
      }
   }
}
