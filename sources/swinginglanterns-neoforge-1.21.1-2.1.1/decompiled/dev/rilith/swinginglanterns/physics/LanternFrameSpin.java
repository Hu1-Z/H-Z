package dev.rilith.swinginglanterns.physics;

public final class LanternFrameSpin {
   private static final double MAX_ANGLE_PER_TICK = Math.toRadians(150.0);
   private static final double MAX_SPIN_PER_TICK = 1.4;
   private static final double RIGIDITY_TOLERANCE = 0.02;

   private LanternFrameSpin() {
   }

   public static boolean deltaRotationToSpin(double[] columnX, double[] columnY, double[] columnZ, double[] out) {
      if (columnX != null
         && columnY != null
         && columnZ != null
         && out != null
         && columnX.length >= 3
         && columnY.length >= 3
         && columnZ.length >= 3
         && out.length >= 3) {
         for (int i = 0; i < 3; i++) {
            if (!isFinite(columnX[i]) || !isFinite(columnY[i]) || !isFinite(columnZ[i])) {
               return false;
            }
         }

         double r00 = 1.0 + columnX[0];
         double r01 = columnY[0];
         double r02 = columnZ[0];
         double r10 = columnX[1];
         double r11 = 1.0 + columnY[1];
         double r12 = columnZ[1];
         double r20 = columnX[2];
         double r21 = columnY[2];
         double r22 = 1.0 + columnZ[2];
         if (!isRotation(r00, r01, r02, r10, r11, r12, r20, r21, r22)) {
            return false;
         } else {
            double axisX = 0.5 * (r21 - r12);
            double axisY = 0.5 * (r02 - r20);
            double axisZ = 0.5 * (r10 - r01);
            double sine = Math.sqrt(axisX * axisX + axisY * axisY + axisZ * axisZ);
            double cosine = 0.5 * (r00 + r11 + r22 - 1.0);
            double angle = Math.atan2(sine, cosine);
            if (!isFinite(angle) || Math.abs(angle) > MAX_ANGLE_PER_TICK) {
               return false;
            } else if (sine <= 1.0E-12) {
               out[0] = out[1] = out[2] = 0.0;
               return true;
            } else {
               double scale = angle / sine;
               double spinX = axisX * scale;
               double spinY = axisY * scale;
               double spinZ = axisZ * scale;
               double magnitude = Math.sqrt(spinX * spinX + spinY * spinY + spinZ * spinZ);
               if (isFinite(magnitude) && !(magnitude > 1.4)) {
                  out[0] = spinX;
                  out[1] = spinY;
                  out[2] = spinZ;
                  return true;
               } else {
                  return false;
               }
            }
         }
      } else {
         return false;
      }
   }

   public static void centrifugalAt(double spinX, double spinY, double spinZ, double pointX, double pointY, double pointZ, double[] out) {
      double spinSquared = spinX * spinX + spinY * spinY + spinZ * spinZ;
      double along = spinX * pointX + spinY * pointY + spinZ * pointZ;
      out[0] = spinSquared * pointX - along * spinX;
      out[1] = spinSquared * pointY - along * spinY;
      out[2] = spinSquared * pointZ - along * spinZ;
   }

   private static boolean isRotation(double r00, double r01, double r02, double r10, double r11, double r12, double r20, double r21, double r22) {
      return !offBy(r00 * r00 + r10 * r10 + r20 * r20, 1.0) && !offBy(r01 * r01 + r11 * r11 + r21 * r21, 1.0) && !offBy(r02 * r02 + r12 * r12 + r22 * r22, 1.0)
         ? !offBy(r00 * r01 + r10 * r11 + r20 * r21, 0.0) && !offBy(r00 * r02 + r10 * r12 + r20 * r22, 0.0) && !offBy(r01 * r02 + r11 * r12 + r21 * r22, 0.0)
         : false;
   }

   private static boolean offBy(double value, double target) {
      return Math.abs(value - target) > 0.02;
   }

   private static boolean isFinite(double value) {
      return !Double.isNaN(value) && !Double.isInfinite(value);
   }
}
