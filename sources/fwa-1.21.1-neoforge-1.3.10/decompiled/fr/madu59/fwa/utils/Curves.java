package fr.madu59.fwa.utils;

public class Curves {
   public static double ease(double t, Enum<?> type, boolean isForward) {
      return isForward ? ease(t, type) : 1.0 - ease(1.0 - t, type);
   }

   public static double ease(double t, Enum<?> type) {
      if (type instanceof Curves.Classic c) {
         switch (c) {
            case EASE_IN_OUT_CUBIC:
               return t < 0.5 ? 4.0 * t * t * t : 1.0 - Math.pow(-2.0 * t + 2.0, 3.0) / 2.0;
            default:
               return t;
         }
      } else if (type instanceof Curves.Door c) {
         switch (c) {
            case DEFAULT:
               return wrap(1.0 - Math.pow(1.0 - t, 5.0));
            case SPRINGY:
               return wrap(1.0 + 2.70158 * Math.pow(t - 1.0, 3.0) + 1.70158 * Math.pow(t - 1.0, 2.0));
            default:
               return t;
         }
      } else {
         return t;
      }
   }

   public static double unease(double t, Enum<?> type) {
      if (type instanceof Curves.Classic c) {
         switch (c) {
            default:
               return t;
         }
      } else if (type instanceof Curves.Door c) {
         switch (c) {
            case DEFAULT:
               return 1.0 - Math.pow(1.0 - t, 0.2);
            case SPRINGY:
               return solveSpringyUnease(t);
            default:
               return t;
         }
      } else {
         return t;
      }
   }

   public static float smooth(float t) {
      return t * t * (3.0F - 2.0F * t);
   }

   private static double wrap(double value) {
      if (value >= 0.0 && value <= 1.0) {
         return value;
      } else {
         return value < 0.0 ? -value : 1.0 - (value - 1.0);
      }
   }

   private static double solveSpringyUnease(double target) {
      double x = target;

      for (int i = 0; i < 8; i++) {
         double current = ease(x, Curves.Door.SPRINGY);
         double error = current - target;
         if (Math.abs(error) < 1.0E-6) {
            break;
         }

         double h = 1.0E-5;
         double derivative = (ease(x + h, Curves.Door.SPRINGY) - ease(x - h, Curves.Door.SPRINGY)) / (2.0 * h);
         if (Math.abs(derivative) < 1.0E-6) {
            break;
         }

         x -= error / derivative;
      }

      return Math.max(0.0, Math.min(1.0, x));
   }

   public static double getSpeedCoeff(Curves.Speed speed) {
      switch (speed) {
         case SLOW:
            return 0.65;
         case FAST:
            return 1.5;
         default:
            return 1.0;
      }
   }

   public enum Classic {
      LINEAR,
      EASE_IN_OUT_CUBIC;
   }

   public enum Door {
      DEFAULT,
      SPRINGY,
      LINEAR;
   }

   public enum Speed {
      SLOW,
      DEFAULT,
      FAST;
   }
}
