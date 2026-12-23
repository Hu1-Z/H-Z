package dev.rilith.swinginglanterns.client.ui.preview;

public final class PreviewMath {
   private static final float EPSILON = 1.0E-7F;

   private PreviewMath() {
   }

   public static void identity(float[] m, int o) {
      for (int i = 0; i < 16; i++) {
         m[o + i] = 0.0F;
      }

      m[o] = 1.0F;
      m[o + 5] = 1.0F;
      m[o + 10] = 1.0F;
      m[o + 15] = 1.0F;
   }

   public static void copy(float[] src, int so, float[] dst, int d) {
      System.arraycopy(src, so, dst, d, 16);
   }

   public static void mul(float[] a, int ao, float[] b, int bo, float[] out, int oo) {
      float a00 = a[ao];
      float a10 = a[ao + 1];
      float a20 = a[ao + 2];
      float a30 = a[ao + 3];
      float a01 = a[ao + 4];
      float a11 = a[ao + 5];
      float a21 = a[ao + 6];
      float a31 = a[ao + 7];
      float a02 = a[ao + 8];
      float a12 = a[ao + 9];
      float a22 = a[ao + 10];
      float a32 = a[ao + 11];
      float a03 = a[ao + 12];
      float a13 = a[ao + 13];
      float a23 = a[ao + 14];
      float a33 = a[ao + 15];

      for (int c = 0; c < 4; c++) {
         float b0 = b[bo + c * 4];
         float b1 = b[bo + c * 4 + 1];
         float b2 = b[bo + c * 4 + 2];
         float b3 = b[bo + c * 4 + 3];
         out[oo + c * 4] = a00 * b0 + a01 * b1 + a02 * b2 + a03 * b3;
         out[oo + c * 4 + 1] = a10 * b0 + a11 * b1 + a12 * b2 + a13 * b3;
         out[oo + c * 4 + 2] = a20 * b0 + a21 * b1 + a22 * b2 + a23 * b3;
         out[oo + c * 4 + 3] = a30 * b0 + a31 * b1 + a32 * b2 + a33 * b3;
      }
   }

   public static void translate(float[] m, int o, float x, float y, float z) {
      m[o + 12] = m[o + 12] + (m[o] * x + m[o + 4] * y + m[o + 8] * z);
      m[o + 13] = m[o + 13] + (m[o + 1] * x + m[o + 5] * y + m[o + 9] * z);
      m[o + 14] = m[o + 14] + (m[o + 2] * x + m[o + 6] * y + m[o + 10] * z);
      m[o + 15] = m[o + 15] + (m[o + 3] * x + m[o + 7] * y + m[o + 11] * z);
   }

   public static void scale(float[] m, int o, float x, float y, float z) {
      for (int r = 0; r < 4; r++) {
         m[o + r] = m[o + r] * x;
         m[o + 4 + r] = m[o + 4 + r] * y;
         m[o + 8 + r] = m[o + 8 + r] * z;
      }
   }

   public static void rotateX(float[] m, int o, float radians) {
      float c = (float)Math.cos(radians);
      float s = (float)Math.sin(radians);

      for (int r = 0; r < 4; r++) {
         float y = m[o + 4 + r];
         float z = m[o + 8 + r];
         m[o + 4 + r] = y * c + z * s;
         m[o + 8 + r] = z * c - y * s;
      }
   }

   public static void rotateY(float[] m, int o, float radians) {
      float c = (float)Math.cos(radians);
      float s = (float)Math.sin(radians);

      for (int r = 0; r < 4; r++) {
         float x = m[o + r];
         float z = m[o + 8 + r];
         m[o + r] = x * c - z * s;
         m[o + 8 + r] = x * s + z * c;
      }
   }

   public static void rotateZ(float[] m, int o, float radians) {
      float c = (float)Math.cos(radians);
      float s = (float)Math.sin(radians);

      for (int r = 0; r < 4; r++) {
         float x = m[o + r];
         float y = m[o + 4 + r];
         m[o + r] = x * c + y * s;
         m[o + 4 + r] = y * c - x * s;
      }
   }

   public static void rotateDownTo(float[] m, int o, float x, float y, float z) {
      float length = (float)Math.sqrt(x * x + y * y + z * z);
      if (length > 1.0E-7F && Float.isFinite(length)) {
         x /= length;
         y /= length;
         z /= length;
         float cos = -y;
         float ax = -z;
         float az = x;
         float sin = (float)Math.sqrt(ax * ax + az * az);
         if (!(sin < 1.0E-6F)) {
            ax /= sin;
            az /= sin;
            applyAxisAngle(m, o, ax, 0.0F, az, cos, sin);
         } else if (!(cos > 0.0F)) {
            rotateX(m, o, (float) Math.PI);
         }
      }
   }

   public static void rotate(float[] m, int o, float radians, float ax, float ay, float az) {
      applyAxisAngle(m, o, ax, ay, az, (float)Math.cos(radians), (float)Math.sin(radians));
   }

   private static void applyAxisAngle(float[] m, int o, float ax, float ay, float az, float c, float s) {
      float t = 1.0F - c;
      float r00 = c + ax * ax * t;
      float r10 = ay * ax * t + az * s;
      float r20 = az * ax * t - ay * s;
      float r01 = ax * ay * t - az * s;
      float r11 = c + ay * ay * t;
      float r21 = az * ay * t + ax * s;
      float r02 = ax * az * t + ay * s;
      float r12 = ay * az * t - ax * s;
      float r22 = c + az * az * t;

      for (int r = 0; r < 4; r++) {
         float m0 = m[o + r];
         float m1 = m[o + 4 + r];
         float m2 = m[o + 8 + r];
         m[o + r] = m0 * r00 + m1 * r10 + m2 * r20;
         m[o + 4 + r] = m0 * r01 + m1 * r11 + m2 * r21;
         m[o + 8 + r] = m0 * r02 + m1 * r12 + m2 * r22;
      }
   }

   public static float transformX(float[] m, int o, float x, float y, float z) {
      return m[o] * x + m[o + 4] * y + m[o + 8] * z + m[o + 12];
   }

   public static float transformY(float[] m, int o, float x, float y, float z) {
      return m[o + 1] * x + m[o + 5] * y + m[o + 9] * z + m[o + 13];
   }

   public static float transformZ(float[] m, int o, float x, float y, float z) {
      return m[o + 2] * x + m[o + 6] * y + m[o + 10] * z + m[o + 14];
   }

   public static boolean isFinite(float[] m, int o) {
      for (int i = 0; i < 16; i++) {
         if (!Float.isFinite(m[o + i])) {
            return false;
         }
      }

      return true;
   }
}
