package com.raiiiden.fracturepoint.client.render;

import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class Dents {
   public static final int STRIDE = 7;
   private static final float PX = 0.0625F;
   private static final float CELL = 0.025F;
   private static final int MAX_CUTS = 24;

   private Dents() {
   }

   public static void displacement(float x, float y, float z, float[] dents, Vector3f out) {
      out.set(0.0F);

      for (int i = 0; i + 7 <= dents.length; i += 7) {
         float dx = x - dents[i];
         float dy = y - dents[i + 1];
         float dz = z - dents[i + 2];
         float r = dents[i + 3];
         float s2 = (dx * dx + dy * dy + dz * dz) / (r * r);
         if (!(s2 >= 1.0F)) {
            float fall = (1.0F - s2) * (1.0F - s2);
            float px = x * 16.0F;
            float py = y * 16.0F;
            float pz = z * 16.0F;
            float crumple = 0.3F + 1.4F * noise(px * 1.4F + dents[i] * 16.0F, py * 1.4F, pz * 1.4F + dents[i + 2] * 16.0F);
            float k = fall * crumple;
            float px2 = dents[i + 4];
            float py2 = dents[i + 5];
            float pz2 = dents[i + 6];
            float depth = (float)Math.sqrt(px2 * px2 + py2 * py2 + pz2 * pz2) * fall * 0.45F;
            float wx = noise(px * 1.6F + 3.0F, py * 1.6F, pz * 1.6F) - 0.5F;
            float wy = noise(px * 1.6F, py * 1.6F + 7.0F, pz * 1.6F) - 0.5F;
            float wz = noise(px * 1.6F, py * 1.6F, pz * 1.6F + 11.0F) - 0.5F;
            out.add(px2 * k + wx * depth, py2 * k + wy * depth, pz2 * k + wz * depth);
         }
      }
   }

   public static boolean touched(float[] box, float[] dents) {
      for (int i = 0; i + 7 <= dents.length; i += 7) {
         float dx = Math.max(0.0F, Math.max(box[0] - dents[i], dents[i] - box[3]));
         float dy = Math.max(0.0F, Math.max(box[1] - dents[i + 1], dents[i + 1] - box[4]));
         float dz = Math.max(0.0F, Math.max(box[2] - dents[i + 2], dents[i + 2] - box[5]));
         if (dx * dx + dy * dy + dz * dz < dents[i + 3] * dents[i + 3]) {
            return true;
         }
      }

      return false;
   }

   public static boolean cut(float[] pos, float[] uv, float nx, float ny, float nz, Matrix4f toBone, Matrix4f fromBone, float[] dents, Dents.Sink sink) {
      float[] bone = new float[12];
      float[] box = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
      Vector3f p = new Vector3f();

      for (int c = 0; c < 4; c++) {
         toBone.transformPosition(pos[c * 3], pos[c * 3 + 1], pos[c * 3 + 2], p);
         bone[c * 3] = p.x;
         bone[c * 3 + 1] = p.y;
         bone[c * 3 + 2] = p.z;
         box[0] = Math.min(box[0], p.x);
         box[1] = Math.min(box[1], p.y);
         box[2] = Math.min(box[2], p.z);
         box[3] = Math.max(box[3], p.x);
         box[4] = Math.max(box[4], p.y);
         box[5] = Math.max(box[5], p.z);
      }

      if (!touched(box, dents)) {
         return false;
      }

      int ns = cuts(bone, 0, 3);
      int nt = cuts(bone, 0, 9);
      float[] grid = new float[(ns + 1) * (nt + 1) * 5];
      Vector3f push = new Vector3f();

      for (int j = 0; j <= nt; j++) {
         float t = (float)j / nt;

         for (int i = 0; i <= ns; i++) {
            float s = (float)i / ns;
            int g = (j * (ns + 1) + i) * 5;

            for (int c = 0; c < 3; c++) {
               float a = bone[c] + (bone[3 + c] - bone[c]) * s;
               float d = bone[9 + c] + (bone[6 + c] - bone[9 + c]) * s;
               grid[g + c] = a + (d - a) * t;
            }

            for (int c = 0; c < 2; c++) {
               float a = uv[c] + (uv[2 + c] - uv[c]) * s;
               float d = uv[6 + c] + (uv[4 + c] - uv[6 + c]) * s;
               grid[g + 3 + c] = a + (d - a) * t;
            }

            displacement(grid[g], grid[g + 1], grid[g + 2], dents, push);
            fromBone.transformPosition(grid[g] + push.x, grid[g + 1] + push.y, grid[g + 2] + push.z, p);
            grid[g] = p.x;
            grid[g + 1] = p.y;
            grid[g + 2] = p.z;
         }
      }

      Vector3f n = new Vector3f();

      for (int j = 0; j < nt; j++) {
         for (int i = 0; i < ns; i++) {
            int[] corners = new int[]{(j * (ns + 1) + i) * 5, (j * (ns + 1) + i + 1) * 5, ((j + 1) * (ns + 1) + i + 1) * 5, ((j + 1) * (ns + 1) + i) * 5};
            float ax = grid[corners[2]] - grid[corners[0]];
            float ay = grid[corners[2] + 1] - grid[corners[0] + 1];
            float az = grid[corners[2] + 2] - grid[corners[0] + 2];
            float bx = grid[corners[3]] - grid[corners[1]];
            float by = grid[corners[3] + 1] - grid[corners[1] + 1];
            float bz = grid[corners[3] + 2] - grid[corners[1] + 2];
            n.set(ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx);
            if (n.lengthSquared() < 1.0E-14F) {
               n.set(nx, ny, nz);
            } else {
               n.normalize();
               if (n.x * nx + n.y * ny + n.z * nz < 0.0F) {
                  n.negate();
               }
            }

            for (int g : corners) {
               sink.vertex(grid[g], grid[g + 1], grid[g + 2], grid[g + 3], grid[g + 4], n.x, n.y, n.z);
            }
         }
      }

      return true;
   }

   private static int cuts(float[] q, int a, int b) {
      float dx = q[b] - q[a];
      float dy = q[b + 1] - q[a + 1];
      float dz = q[b + 2] - q[a + 2];
      float length = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
      return (int)Math.max(1.0, Math.min(24.0, Math.ceil(length / 0.025F)));
   }

   static float noise(float x, float y, float z) {
      int ix = (int)Math.floor(x);
      int iy = (int)Math.floor(y);
      int iz = (int)Math.floor(z);
      float fx = x - ix;
      float fy = y - iy;
      float fz = z - iz;
      fx = fx * fx * (3.0F - 2.0F * fx);
      fy = fy * fy * (3.0F - 2.0F * fy);
      fz = fz * fz * (3.0F - 2.0F * fz);
      float a = lerp(fx, hash(ix, iy, iz), hash(ix + 1, iy, iz));
      float b = lerp(fx, hash(ix, iy + 1, iz), hash(ix + 1, iy + 1, iz));
      float c = lerp(fx, hash(ix, iy, iz + 1), hash(ix + 1, iy, iz + 1));
      float d = lerp(fx, hash(ix, iy + 1, iz + 1), hash(ix + 1, iy + 1, iz + 1));
      return lerp(fz, lerp(fy, a, b), lerp(fy, c, d));
   }

   static float hash(int x, int y, int z) {
      int h = x * 374761393 + y * 668265263 + z * 1274126177;
      h = (h ^ h >>> 13) * 1103515245;
      h ^= h >>> 16;
      return (h & 16777215) / 1.6777216E7F;
   }

   private static float lerp(float t, float a, float b) {
      return a + (b - a) * t;
   }

   public interface Sink {
      void vertex(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8);
   }
}
