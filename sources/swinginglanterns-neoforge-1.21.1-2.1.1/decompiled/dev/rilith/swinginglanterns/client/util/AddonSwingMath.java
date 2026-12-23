package dev.rilith.swinginglanterns.client.util;

public final class AddonSwingMath {
   private AddonSwingMath() {
   }

   public static void windDirection(float tiltXDegrees, float tiltZDegrees, double hingeX, double hingeZ, double maxAngleRadians, float[] out) {
      double tiltX = Math.toRadians(tiltXDegrees);
      double tiltZ = Math.toRadians(tiltZDegrees);
      if (hingeX == 0.0 && hingeZ == 0.0) {
         double cosX = Math.cos(tiltX);
         double x = cosX * Math.sin(tiltZ);
         double y = -cosX * Math.cos(tiltZ);
         double z = -Math.sin(tiltX);
         if (maxAngleRadians > 0.0 && -y < Math.cos(maxAngleRadians)) {
            double horizontal = Math.sqrt(x * x + z * z);
            if (horizontal > 1.0E-9) {
               double scale = Math.sin(maxAngleRadians) / horizontal;
               x *= scale;
               z *= scale;
               y = -Math.cos(maxAngleRadians);
            }
         }

         out[0] = (float)x;
         out[1] = (float)y;
         out[2] = (float)z;
      } else {
         double angle = tiltX * hingeX + tiltZ * hingeZ;
         if (maxAngleRadians > 0.0) {
            angle = Math.max(-maxAngleRadians, Math.min(maxAngleRadians, angle));
         }

         double sin = Math.sin(angle);
         out[0] = (float)(hingeZ * sin);
         out[1] = (float)(-Math.cos(angle));
         out[2] = (float)(-hingeX * sin);
      }
   }

   public static void hingedServerPush(int towardX, int towardZ, double hingeX, double hingeZ, double[] out) {
      double acrossX = -hingeZ;
      double acrossZ = hingeX;
      double across = towardX * acrossX + towardZ * acrossZ;
      double side;
      if (Math.abs(across) < 0.5) {
         double along = towardX * hingeX + towardZ * hingeZ;
         side = along >= 0.0 ? 1.0 : -1.0;
      } else {
         side = Math.signum(across);
      }

      out[0] = acrossX * side;
      out[1] = acrossZ * side;
   }

   public static void acrossHinge(double pushX, double pushZ, double hingeX, double hingeZ, double[] out) {
      double pushLength = Math.sqrt(pushX * pushX + pushZ * pushZ);
      double hingeLength = Math.sqrt(hingeX * hingeX + hingeZ * hingeZ);
      if (!(pushLength > 1.0E-9) || !Double.isFinite(pushLength)) {
         out[0] = 0.0;
         out[1] = 0.0;
      } else if (hingeLength > 1.0E-9 && Double.isFinite(hingeLength)) {
         double hx = hingeX / hingeLength;
         double hz = hingeZ / hingeLength;
         double acrossX = -hz;
         double acrossZ = hx;
         double across = (pushX * acrossX + pushZ * acrossZ) / pushLength;
         double side;
         if (Math.abs(across) < 0.5) {
            double along = (pushX * hx + pushZ * hz) / pushLength;
            side = along >= 0.0 ? 1.0 : -1.0;
         } else {
            side = Math.signum(across);
         }

         out[0] = acrossX * side;
         out[1] = acrossZ * side;
      } else {
         out[0] = pushX / pushLength;
         out[1] = pushZ / pushLength;
      }
   }
}
