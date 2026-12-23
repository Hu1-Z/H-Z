package dev.rilith.swinginglanterns.client.util;

public final class LanternParticleFollow {
   public static final boolean DISABLED = Boolean.getBoolean("swinginglanterns.disableParticleFollow");
   static final boolean DEBUG = Boolean.getBoolean("swinginglanterns.debugParticleFollow");
   static final double REACH = 1.0;
   private static boolean armed;
   private static Thread owner;
   private static double originX;
   private static double originY;
   private static double originZ;
   private static float m00;
   private static float m01;
   private static float m02;
   private static float m10;
   private static float m11;
   private static float m12;
   private static float m20;
   private static float m21;
   private static float m22;
   private static float m30;
   private static float m31;
   private static float m32;
   private static int served;
   private static double outX;
   private static double outY;
   private static double outZ;
   private static boolean captureBound;
   private static long armedCount;
   private static long movedCount;
   private static long outOfReachCount;

   private LanternParticleFollow() {
   }

   public static void arm(float[] m, int bx, int by, int bz) {
      if (!DISABLED) {
         m00 = m[0];
         m01 = m[1];
         m02 = m[2];
         m10 = m[3];
         m11 = m[4];
         m12 = m[5];
         m20 = m[6];
         m21 = m[7];
         m22 = m[8];
         m30 = m[9];
         m31 = m[10];
         m32 = m[11];
         originX = bx;
         originY = by;
         originZ = bz;
         served = 0;
         owner = Thread.currentThread();
         armed = true;
         armedCount++;
      }
   }

   public static void disarm() {
      armed = false;
      served = 0;
   }

   public static boolean isArmed() {
      return armed && Thread.currentThread() == owner;
   }

   public static void markCaptureBound() {
      captureBound = true;
   }

   public static boolean captureBound() {
      return captureBound;
   }

   public static void clear() {
      disarm();
      owner = null;
   }

   static String statsLine(int poses) {
      return String.format(
         "Particle follow: armed=%d moved=%d outOfReach=%d poses=%d captureBound=%b", armedCount, movedCount, outOfReachCount, poses, captureBound
      );
   }

   public static double component(int index, double x, double y, double z) {
      int bit = 1 << index;
      if (served == 0 || (served & bit) != 0) {
         compute(x, y, z);
         served = 0;
      }

      served |= bit;
      double result = index == 0 ? outX : (index == 1 ? outY : outZ);
      if (served == 7) {
         served = 0;
      }

      return result;
   }

   private static void compute(double x, double y, double z) {
      double lx = x - originX;
      double ly = y - originY;
      double lz = z - originZ;
      if (lx >= -1.0 && lx <= 2.0 && ly >= -1.0 && ly <= 2.0 && lz >= -1.0 && lz <= 2.0) {
         outX = originX + (m00 * lx + m10 * ly + m20 * lz + m30);
         outY = originY + (m01 * lx + m11 * ly + m21 * lz + m31);
         outZ = originZ + (m02 * lx + m12 * ly + m22 * lz + m32);
         movedCount++;
      } else {
         outX = x;
         outY = y;
         outZ = z;
         outOfReachCount++;
      }
   }
}
