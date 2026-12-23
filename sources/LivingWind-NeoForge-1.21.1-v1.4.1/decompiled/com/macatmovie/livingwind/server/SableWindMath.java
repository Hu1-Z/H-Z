package com.macatmovie.livingwind.server;

public final class SableWindMath {
   private SableWindMath() {
   }

   public static double projectedArea(double hx, double hy, double hz, double dx, double dy, double dz) {
      return 4.0 * (hx * hy * Math.abs(dz) + hy * hz * Math.abs(dx) + hx * hz * Math.abs(dy));
   }

   public static double pressure(double coefficient, double multiplier, double windStrength, double area, double catchRatio, double forceCap) {
      if (coefficient > 0.0 && multiplier > 0.0 && windStrength > 0.0 && area > 0.0 && catchRatio > 0.0 && forceCap > 0.0) {
         double result = coefficient * multiplier * windStrength * windStrength * area * catchRatio;
         return Double.isFinite(result) ? Math.min(result, forceCap) : forceCap;
      } else {
         return 0.0;
      }
   }

   public static double windX(double directionDegrees) {
      return -Math.sin(Math.toRadians(directionDegrees));
   }

   public static double windZ(double directionDegrees) {
      return Math.cos(Math.toRadians(directionDegrees));
   }
}
