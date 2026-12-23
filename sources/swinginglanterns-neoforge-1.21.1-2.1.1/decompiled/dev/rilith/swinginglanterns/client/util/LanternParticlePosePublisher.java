package dev.rilith.swinginglanterns.client.util;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class LanternParticlePosePublisher {
   public static final int ANIMATE_TICK_REACH = 32;
   private static final Matrix4f ENTRY = new Matrix4f();
   private static final Matrix4f INVERSE = new Matrix4f();
   private static final Matrix4f LOCAL = new Matrix4f();
   private static final float[] AFFINE = new float[12];
   private static boolean captured;
   private static long capturedPos;
   private static long capturedGameTime;
   private static Object capturedBlock;

   private LanternParticlePosePublisher() {
   }

   public static boolean withinAnimateTickReach(int x, int y, int z, int playerX, int playerY, int playerZ) {
      return Math.abs(x - playerX) <= 32 && Math.abs(y - playerY) <= 32 && Math.abs(z - playerZ) <= 32;
   }

   public static void captureEntry(Object level, long pos, Object block, long gameTime, Matrix4fc entryPose) {
      if (LanternParticleFollow.DISABLED) {
         cancelEntry();
      } else {
         LanternParticlePoses.bindLevel(level);
         ENTRY.set(entryPose);
         capturedPos = pos;
         capturedBlock = block;
         capturedGameTime = gameTime;
         captured = true;
      }
   }

   public static void cancelEntry() {
      captured = false;
      capturedBlock = null;
   }

   public static void publishBody(Matrix4fc bodyPose) {
      if (captured) {
         captured = false;
         Object block = capturedBlock;
         capturedBlock = null;
         if (invertEntry()) {
            INVERSE.mul(bodyPose, LOCAL);
            store(capturedPos, block, capturedGameTime, LOCAL);
         }
      }
   }

   public static void publishBodyAboutPivot(Matrix4fc poseAfterRotations, float px, float py, float pz) {
      if (captured) {
         captured = false;
         Object block = capturedBlock;
         capturedBlock = null;
         if (invertEntry()) {
            INVERSE.mul(poseAfterRotations, LOCAL);
            LOCAL.translate(-px, -py, -pz);
            store(capturedPos, block, capturedGameTime, LOCAL);
         }
      }
   }

   private static boolean invertEntry() {
      float det = ENTRY.determinant3x3();
      if (!(Math.abs(det) > 1.0E-12F)) {
         return false;
      }

      ENTRY.invertAffine(INVERSE);
      return true;
   }

   private static void store(long pos, Object block, long gameTime, Matrix4fc local) {
      AFFINE[0] = local.m00();
      AFFINE[1] = local.m01();
      AFFINE[2] = local.m02();
      AFFINE[3] = local.m10();
      AFFINE[4] = local.m11();
      AFFINE[5] = local.m12();
      AFFINE[6] = local.m20();
      AFFINE[7] = local.m21();
      AFFINE[8] = local.m22();
      AFFINE[9] = local.m30();
      AFFINE[10] = local.m31();
      AFFINE[11] = local.m32();

      for (float value : AFFINE) {
         if (!Float.isFinite(value)) {
            return;
         }
      }

      LanternParticlePoses.put(pos, block, gameTime, AFFINE);
   }
}
