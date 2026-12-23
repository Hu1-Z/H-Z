package de.articdive.jnoise.generators.noisegen.opensimplex;

class OpenSimplex2F {
   private static final long PRIME_X = 5910200641878280303L;
   private static final long PRIME_Y = 6452764530575939509L;
   private static final long PRIME_Z = 6614699811220273867L;
   private static final long PRIME_W = 6254464313819354443L;
   private static final long HASH_MULTIPLIER = 6026932503003350773L;
   private static final long SEED_FLIP_3D = -5968755714895566377L;
   private static final long SEED_OFFSET_4D = 1045921697555224141L;
   private static final double ROOT2OVER2 = 0.7071067811865476;
   private static final double SKEW_2D = 0.366025403784439;
   private static final double UNSKEW_2D = -0.21132486540518713;
   private static final double ROOT3OVER3 = 0.577350269189626;
   private static final double FALLBACK_ROTATE_3D = 0.6666666666666666;
   private static final double ROTATE_3D_ORTHOGONALIZER = -0.21132486540518713;
   private static final float SKEW_4D = -0.1381966F;
   private static final float UNSKEW_4D = 0.309017F;
   private static final float LATTICE_STEP_4D = 0.2F;
   private static final int N_GRADS_2D_EXPONENT = 7;
   private static final int N_GRADS_3D_EXPONENT = 8;
   private static final int N_GRADS_4D_EXPONENT = 9;
   private static final int N_GRADS_2D = 128;
   private static final int N_GRADS_3D = 256;
   private static final int N_GRADS_4D = 512;
   private static final double NORMALIZER_2D = 0.01001634121365712;
   private static final double NORMALIZER_3D = 0.07969837668935331;
   private static final double NORMALIZER_4D = 0.0220065933241897;
   private static final float RSQUARED_2D = 0.5F;
   private static final float RSQUARED_3D = 0.6F;
   private static final float RSQUARED_4D = 0.6F;
   private static final float[] GRADIENTS_2D = new float[256];
   private static final float[] GRADIENTS_3D = new float[1024];
   private static final float[] GRADIENTS_4D = new float[2048];

   public static float noise2(long seed, double x, double y) {
      double s = 0.366025403784439 * (x + y);
      double xs = x + s;
      double ys = y + s;
      return noise2_UnskewedBase(seed, xs, ys);
   }

   public static float noise2_ImproveX(long seed, double x, double y) {
      double xx = x * 0.7071067811865476;
      double yy = y * 1.2247448713915896;
      return noise2_UnskewedBase(seed, yy + xx, yy - xx);
   }

   private static float noise2_UnskewedBase(long seed, double xs, double ys) {
      int xsb = fastFloor(xs);
      int ysb = fastFloor(ys);
      float xi = (float)(xs - xsb);
      float yi = (float)(ys - ysb);
      long xsbp = xsb * 5910200641878280303L;
      long ysbp = ysb * 6452764530575939509L;
      float t = (xi + yi) * -0.21132487F;
      float dx0 = xi + t;
      float dy0 = yi + t;
      float value = 0.0F;
      float a0 = 0.5F - dx0 * dx0 - dy0 * dy0;
      if (a0 > 0.0F) {
         value = a0 * a0 * (a0 * a0) * grad(seed, xsbp, ysbp, dx0, dy0);
      }

      float a1 = -3.1547005F * t + (-0.6666667F + a0);
      if (a1 > 0.0F) {
         float dx1 = dx0 - 0.57735026F;
         float dy1 = dy0 - 0.57735026F;
         value += a1 * a1 * (a1 * a1) * grad(seed, xsbp + 5910200641878280303L, ysbp + 6452764530575939509L, dx1, dy1);
      }

      if (dy0 > dx0) {
         float dx2 = dx0 - -0.21132487F;
         float dy2 = dy0 - 0.7886751F;
         float a2 = 0.5F - dx2 * dx2 - dy2 * dy2;
         if (a2 > 0.0F) {
            value += a2 * a2 * (a2 * a2) * grad(seed, xsbp, ysbp + 6452764530575939509L, dx2, dy2);
         }
      } else {
         float dx2 = dx0 - 0.7886751F;
         float dy2 = dy0 - -0.21132487F;
         float a2 = 0.5F - dx2 * dx2 - dy2 * dy2;
         if (a2 > 0.0F) {
            value += a2 * a2 * (a2 * a2) * grad(seed, xsbp + 5910200641878280303L, ysbp, dx2, dy2);
         }
      }

      return value;
   }

   public static float noise3_ImproveXY(long seed, double x, double y, double z) {
      double xy = x + y;
      double s2 = xy * -0.21132486540518713;
      double zz = z * 0.577350269189626;
      double xr = x + s2 + zz;
      double yr = y + s2 + zz;
      double zr = xy * -0.577350269189626 + zz;
      return noise3_UnrotatedBase(seed, xr, yr, zr);
   }

   public static float noise3_ImproveXZ(long seed, double x, double y, double z) {
      double xz = x + z;
      double s2 = xz * -0.21132486540518713;
      double yy = y * 0.577350269189626;
      double xr = x + s2 + yy;
      double zr = z + s2 + yy;
      double yr = xz * -0.577350269189626 + yy;
      return noise3_UnrotatedBase(seed, xr, yr, zr);
   }

   public static float noise3_Fallback(long seed, double x, double y, double z) {
      double r = 0.6666666666666666 * (x + y + z);
      double xr = r - x;
      double yr = r - y;
      double zr = r - z;
      return noise3_UnrotatedBase(seed, xr, yr, zr);
   }

   private static float noise3_UnrotatedBase(long seed, double xr, double yr, double zr) {
      int xrb = fastRound(xr);
      int yrb = fastRound(yr);
      int zrb = fastRound(zr);
      float xri = (float)(xr - xrb);
      float yri = (float)(yr - yrb);
      float zri = (float)(zr - zrb);
      int xNSign = (int)(-1.0F - xri) | 1;
      int yNSign = (int)(-1.0F - yri) | 1;
      int zNSign = (int)(-1.0F - zri) | 1;
      float ax0 = xNSign * -xri;
      float ay0 = yNSign * -yri;
      float az0 = zNSign * -zri;
      long xrbp = xrb * 5910200641878280303L;
      long yrbp = yrb * 6452764530575939509L;
      long zrbp = zrb * 6614699811220273867L;
      float value = 0.0F;
      float a = 0.6F - xri * xri - (yri * yri + zri * zri);
      int l = 0;

      while (true) {
         if (a > 0.0F) {
            value += a * a * (a * a) * grad(seed, xrbp, yrbp, zrbp, xri, yri, zri);
         }

         if (ax0 >= ay0 && ax0 >= az0) {
            float b = a + ax0 + ax0;
            if (b > 1.0F) {
               value += --b * b * (b * b) * grad(seed, xrbp - xNSign * 5910200641878280303L, yrbp, zrbp, xri + xNSign, yri, zri);
            }
         } else if (ay0 > ax0 && ay0 >= az0) {
            float b = a + ay0 + ay0;
            if (b > 1.0F) {
               value += --b * b * (b * b) * grad(seed, xrbp, yrbp - yNSign * 6452764530575939509L, zrbp, xri, yri + yNSign, zri);
            }
         } else {
            float b = a + az0 + az0;
            if (b > 1.0F) {
               value += --b * b * (b * b) * grad(seed, xrbp, yrbp, zrbp - zNSign * 6614699811220273867L, xri, yri, zri + zNSign);
            }
         }

         if (l == 1) {
            return value;
         }

         ax0 = 0.5F - ax0;
         ay0 = 0.5F - ay0;
         az0 = 0.5F - az0;
         xri = xNSign * ax0;
         yri = yNSign * ay0;
         zri = zNSign * az0;
         a += 0.75F - ax0 - (ay0 + az0);
         xrbp += xNSign >> 1 & 5910200641878280303L;
         yrbp += yNSign >> 1 & 6452764530575939509L;
         zrbp += zNSign >> 1 & 6614699811220273867L;
         xNSign = -xNSign;
         yNSign = -yNSign;
         zNSign = -zNSign;
         seed ^= -5968755714895566377L;
         l++;
      }
   }

   public static float noise4_ImproveXYZ_ImproveXY(long seed, double x, double y, double z, double w) {
      double xy = x + y;
      double s2 = xy * -0.211324865405187;
      double zz = z * 0.2886751345948129;
      double ww = w * 0.2236067977499788;
      double xr = x + (zz + ww + s2);
      double yr = y + (zz + ww + s2);
      double zr = xy * -0.577350269189626 + (zz + ww);
      double wr = z * -0.866025403784439 + ww;
      return noise4_UnskewedBase(seed, xr, yr, zr, wr);
   }

   public static float noise4_ImproveXYZ_ImproveXZ(long seed, double x, double y, double z, double w) {
      double xz = x + z;
      double s2 = xz * -0.211324865405187;
      double yy = y * 0.2886751345948129;
      double ww = w * 0.2236067977499788;
      double xr = x + (yy + ww + s2);
      double zr = z + (yy + ww + s2);
      double yr = xz * -0.577350269189626 + (yy + ww);
      double wr = y * -0.866025403784439 + ww;
      return noise4_UnskewedBase(seed, xr, yr, zr, wr);
   }

   public static float noise4_ImproveXYZ(long seed, double x, double y, double z, double w) {
      double xyz = x + y + z;
      double ww = w * 0.2236067977499788;
      double s2 = xyz * -0.16666666666666666 + ww;
      double xs = x + s2;
      double ys = y + s2;
      double zs = z + s2;
      double ws = -0.5 * xyz + ww;
      return noise4_UnskewedBase(seed, xs, ys, zs, ws);
   }

   public static float noise4_ImproveXY_ImproveZW(long seed, double x, double y, double z, double w) {
      double s2 = (x + y) * -0.17827565795139938 + (z + w) * 0.21562339328884284;
      double t2 = (z + w) * -0.4039497625802071 + (x + y) * -0.3751990830100753;
      double xs = x + s2;
      double ys = y + s2;
      double zs = z + t2;
      double ws = w + t2;
      return noise4_UnskewedBase(seed, xs, ys, zs, ws);
   }

   public static float noise4_Fallback(long seed, double x, double y, double z, double w) {
      double s = -0.1381966F * (x + y + z + w);
      double xs = x + s;
      double ys = y + s;
      double zs = z + s;
      double ws = w + s;
      return noise4_UnskewedBase(seed, xs, ys, zs, ws);
   }

   private static float noise4_UnskewedBase(long seed, double xs, double ys, double zs, double ws) {
      int xsb = fastFloor(xs);
      int ysb = fastFloor(ys);
      int zsb = fastFloor(zs);
      int wsb = fastFloor(ws);
      float xsi = (float)(xs - xsb);
      float ysi = (float)(ys - ysb);
      float zsi = (float)(zs - zsb);
      float wsi = (float)(ws - wsb);
      float siSum = xsi + ysi + (zsi + wsi);
      int startingLattice = (int)(siSum * 1.25);
      seed += startingLattice * 1045921697555224141L;
      float startingLatticeOffset = startingLattice * -0.2F;
      xsi += startingLatticeOffset;
      ysi += startingLatticeOffset;
      zsi += startingLatticeOffset;
      wsi += startingLatticeOffset;
      float ssi = (siSum + startingLatticeOffset * 4.0F) * 0.309017F;
      long xsvp = xsb * 5910200641878280303L;
      long ysvp = ysb * 6452764530575939509L;
      long zsvp = zsb * 6614699811220273867L;
      long wsvp = wsb * 6254464313819354443L;
      float value = 0.0F;
      int i = 0;

      while (true) {
         double score0 = 1.0 + ssi * -3.2360678915486614;
         if (xsi >= ysi && xsi >= zsi && xsi >= wsi && xsi >= score0) {
            xsvp += 5910200641878280303L;
            xsi--;
            ssi -= 0.309017F;
         } else if (ysi > xsi && ysi >= zsi && ysi >= wsi && ysi >= score0) {
            ysvp += 6452764530575939509L;
            ysi--;
            ssi -= 0.309017F;
         } else if (zsi > xsi && zsi > ysi && zsi >= wsi && zsi >= score0) {
            zsvp += 6614699811220273867L;
            zsi--;
            ssi -= 0.309017F;
         } else if (wsi > xsi && wsi > ysi && wsi > zsi && wsi >= score0) {
            wsvp += 6254464313819354443L;
            wsi--;
            ssi -= 0.309017F;
         }

         float dx = xsi + ssi;
         float dy = ysi + ssi;
         float dz = zsi + ssi;
         float dw = wsi + ssi;
         float a = dx * dx + dy * dy + (dz * dz + dw * dw);
         if (a < 0.6F) {
            a -= 0.6F;
            a *= a;
            value += a * a * grad(seed, xsvp, ysvp, zsvp, wsvp, dx, dy, dz, dw);
         }

         if (i == 4) {
            return value;
         }

         xsi += 0.2F;
         ysi += 0.2F;
         zsi += 0.2F;
         wsi += 0.2F;
         ssi += 0.2472136F;
         seed -= 1045921697555224141L;
         if (i == startingLattice) {
            xsvp -= 5910200641878280303L;
            ysvp -= 6452764530575939509L;
            zsvp -= 6614699811220273867L;
            wsvp -= 6254464313819354443L;
            seed += 5229608487776120705L;
         }

         i++;
      }
   }

   private static float grad(long seed, long xsvp, long ysvp, float dx, float dy) {
      long hash = seed ^ xsvp ^ ysvp;
      hash *= 6026932503003350773L;
      hash ^= hash >> 58;
      int gi = (int)hash & 254;
      return GRADIENTS_2D[gi | 0] * dx + GRADIENTS_2D[gi | 1] * dy;
   }

   private static float grad(long seed, long xrvp, long yrvp, long zrvp, float dx, float dy, float dz) {
      long hash = seed ^ xrvp ^ yrvp ^ zrvp;
      hash *= 6026932503003350773L;
      hash ^= hash >> 58;
      int gi = (int)hash & 1020;
      return GRADIENTS_3D[gi | 0] * dx + GRADIENTS_3D[gi | 1] * dy + GRADIENTS_3D[gi | 2] * dz;
   }

   private static float grad(long seed, long xsvp, long ysvp, long zsvp, long wsvp, float dx, float dy, float dz, float dw) {
      long hash = seed ^ xsvp ^ ysvp ^ zsvp ^ wsvp;
      hash *= 6026932503003350773L;
      hash ^= hash >> 57;
      int gi = (int)hash & 2044;
      return GRADIENTS_4D[gi | 0] * dx + GRADIENTS_4D[gi | 1] * dy + (GRADIENTS_4D[gi | 2] * dz + GRADIENTS_4D[gi | 3] * dw);
   }

   private static int fastFloor(double x) {
      int xi = (int)x;
      return x < xi ? xi - 1 : xi;
   }

   private static int fastRound(double x) {
      return x < 0.0 ? (int)(x - 0.5) : (int)(x + 0.5);
   }

   static {
      float[] grad2 = new float[]{
         0.38268343F,
         0.9238795F,
         0.9238795F,
         0.38268343F,
         0.9238795F,
         -0.38268343F,
         0.38268343F,
         -0.9238795F,
         -0.38268343F,
         -0.9238795F,
         -0.9238795F,
         -0.38268343F,
         -0.9238795F,
         0.38268343F,
         -0.38268343F,
         0.9238795F,
         0.13052619F,
         0.9914449F,
         0.6087614F,
         0.7933533F,
         0.7933533F,
         0.6087614F,
         0.9914449F,
         0.13052619F,
         0.9914449F,
         -0.13052619F,
         0.7933533F,
         -0.6087614F,
         0.6087614F,
         -0.7933533F,
         0.13052619F,
         -0.9914449F,
         -0.13052619F,
         -0.9914449F,
         -0.6087614F,
         -0.7933533F,
         -0.7933533F,
         -0.6087614F,
         -0.9914449F,
         -0.13052619F,
         -0.9914449F,
         0.13052619F,
         -0.7933533F,
         0.6087614F,
         -0.6087614F,
         0.7933533F,
         -0.13052619F,
         0.9914449F
      };

      for (int i = 0; i < grad2.length; i++) {
         grad2[i] = (float)(grad2[i] / 0.01001634121365712);
      }

      int i = 0;

      for (int j = 0; i < GRADIENTS_2D.length; j++) {
         if (j == grad2.length) {
            j = 0;
         }

         GRADIENTS_2D[i] = grad2[j];
         i++;
      }

      float[] grad3 = new float[]{
         2.2247448F,
         2.2247448F,
         -1.0F,
         0.0F,
         2.2247448F,
         2.2247448F,
         1.0F,
         0.0F,
         3.0862665F,
         1.1721513F,
         0.0F,
         0.0F,
         1.1721513F,
         3.0862665F,
         0.0F,
         0.0F,
         -2.2247448F,
         2.2247448F,
         -1.0F,
         0.0F,
         -2.2247448F,
         2.2247448F,
         1.0F,
         0.0F,
         -1.1721513F,
         3.0862665F,
         0.0F,
         0.0F,
         -3.0862665F,
         1.1721513F,
         0.0F,
         0.0F,
         -1.0F,
         -2.2247448F,
         -2.2247448F,
         0.0F,
         1.0F,
         -2.2247448F,
         -2.2247448F,
         0.0F,
         0.0F,
         -3.0862665F,
         -1.1721513F,
         0.0F,
         0.0F,
         -1.1721513F,
         -3.0862665F,
         0.0F,
         -1.0F,
         -2.2247448F,
         2.2247448F,
         0.0F,
         1.0F,
         -2.2247448F,
         2.2247448F,
         0.0F,
         0.0F,
         -1.1721513F,
         3.0862665F,
         0.0F,
         0.0F,
         -3.0862665F,
         1.1721513F,
         0.0F,
         -2.2247448F,
         -2.2247448F,
         -1.0F,
         0.0F,
         -2.2247448F,
         -2.2247448F,
         1.0F,
         0.0F,
         -3.0862665F,
         -1.1721513F,
         0.0F,
         0.0F,
         -1.1721513F,
         -3.0862665F,
         0.0F,
         0.0F,
         -2.2247448F,
         -1.0F,
         -2.2247448F,
         0.0F,
         -2.2247448F,
         1.0F,
         -2.2247448F,
         0.0F,
         -1.1721513F,
         0.0F,
         -3.0862665F,
         0.0F,
         -3.0862665F,
         0.0F,
         -1.1721513F,
         0.0F,
         -2.2247448F,
         -1.0F,
         2.2247448F,
         0.0F,
         -2.2247448F,
         1.0F,
         2.2247448F,
         0.0F,
         -3.0862665F,
         0.0F,
         1.1721513F,
         0.0F,
         -1.1721513F,
         0.0F,
         3.0862665F,
         0.0F,
         -1.0F,
         2.2247448F,
         -2.2247448F,
         0.0F,
         1.0F,
         2.2247448F,
         -2.2247448F,
         0.0F,
         0.0F,
         1.1721513F,
         -3.0862665F,
         0.0F,
         0.0F,
         3.0862665F,
         -1.1721513F,
         0.0F,
         -1.0F,
         2.2247448F,
         2.2247448F,
         0.0F,
         1.0F,
         2.2247448F,
         2.2247448F,
         0.0F,
         0.0F,
         3.0862665F,
         1.1721513F,
         0.0F,
         0.0F,
         1.1721513F,
         3.0862665F,
         0.0F,
         2.2247448F,
         -2.2247448F,
         -1.0F,
         0.0F,
         2.2247448F,
         -2.2247448F,
         1.0F,
         0.0F,
         1.1721513F,
         -3.0862665F,
         0.0F,
         0.0F,
         3.0862665F,
         -1.1721513F,
         0.0F,
         0.0F,
         2.2247448F,
         -1.0F,
         -2.2247448F,
         0.0F,
         2.2247448F,
         1.0F,
         -2.2247448F,
         0.0F,
         3.0862665F,
         0.0F,
         -1.1721513F,
         0.0F,
         1.1721513F,
         0.0F,
         -3.0862665F,
         0.0F,
         2.2247448F,
         -1.0F,
         2.2247448F,
         0.0F,
         2.2247448F,
         1.0F,
         2.2247448F,
         0.0F,
         1.1721513F,
         0.0F,
         3.0862665F,
         0.0F,
         3.0862665F,
         0.0F,
         1.1721513F,
         0.0F
      };

      for (int ix = 0; ix < grad3.length; ix++) {
         grad3[ix] = (float)(grad3[ix] / 0.07969837668935331);
      }

      int ix = 0;

      for (int j = 0; ix < GRADIENTS_3D.length; j++) {
         if (j == grad3.length) {
            j = 0;
         }

         GRADIENTS_3D[ix] = grad3[j];
         ix++;
      }

      float[] grad4 = new float[]{
         -0.6740059F,
         -0.32398477F,
         -0.32398477F,
         0.5794685F,
         -0.7504884F,
         -0.40046722F,
         0.15296486F,
         0.502986F,
         -0.7504884F,
         0.15296486F,
         -0.40046722F,
         0.502986F,
         -0.8828162F,
         0.08164729F,
         0.08164729F,
         0.4553054F,
         -0.4553054F,
         -0.08164729F,
         -0.08164729F,
         0.8828162F,
         -0.502986F,
         -0.15296486F,
         0.40046722F,
         0.7504884F,
         -0.502986F,
         0.40046722F,
         -0.15296486F,
         0.7504884F,
         -0.5794685F,
         0.32398477F,
         0.32398477F,
         0.6740059F,
         -0.6740059F,
         -0.32398477F,
         0.5794685F,
         -0.32398477F,
         -0.7504884F,
         -0.40046722F,
         0.502986F,
         0.15296486F,
         -0.7504884F,
         0.15296486F,
         0.502986F,
         -0.40046722F,
         -0.8828162F,
         0.08164729F,
         0.4553054F,
         0.08164729F,
         -0.4553054F,
         -0.08164729F,
         0.8828162F,
         -0.08164729F,
         -0.502986F,
         -0.15296486F,
         0.7504884F,
         0.40046722F,
         -0.502986F,
         0.40046722F,
         0.7504884F,
         -0.15296486F,
         -0.5794685F,
         0.32398477F,
         0.6740059F,
         0.32398477F,
         -0.6740059F,
         0.5794685F,
         -0.32398477F,
         -0.32398477F,
         -0.7504884F,
         0.502986F,
         -0.40046722F,
         0.15296486F,
         -0.7504884F,
         0.502986F,
         0.15296486F,
         -0.40046722F,
         -0.8828162F,
         0.4553054F,
         0.08164729F,
         0.08164729F,
         -0.4553054F,
         0.8828162F,
         -0.08164729F,
         -0.08164729F,
         -0.502986F,
         0.7504884F,
         -0.15296486F,
         0.40046722F,
         -0.502986F,
         0.7504884F,
         0.40046722F,
         -0.15296486F,
         -0.5794685F,
         0.6740059F,
         0.32398477F,
         0.32398477F,
         0.5794685F,
         -0.6740059F,
         -0.32398477F,
         -0.32398477F,
         0.502986F,
         -0.7504884F,
         -0.40046722F,
         0.15296486F,
         0.502986F,
         -0.7504884F,
         0.15296486F,
         -0.40046722F,
         0.4553054F,
         -0.8828162F,
         0.08164729F,
         0.08164729F,
         0.8828162F,
         -0.4553054F,
         -0.08164729F,
         -0.08164729F,
         0.7504884F,
         -0.502986F,
         -0.15296486F,
         0.40046722F,
         0.7504884F,
         -0.502986F,
         0.40046722F,
         -0.15296486F,
         0.6740059F,
         -0.5794685F,
         0.32398477F,
         0.32398477F,
         -0.753341F,
         -0.3796829F,
         -0.3796829F,
         -0.3796829F,
         -0.78216845F,
         -0.43214726F,
         -0.43214726F,
         0.121284805F,
         -0.78216845F,
         -0.43214726F,
         0.121284805F,
         -0.43214726F,
         -0.78216845F,
         0.121284805F,
         -0.43214726F,
         -0.43214726F,
         -0.85865086F,
         -0.5086297F,
         0.04480237F,
         0.04480237F,
         -0.85865086F,
         0.04480237F,
         -0.5086297F,
         0.04480237F,
         -0.85865086F,
         0.04480237F,
         0.04480237F,
         -0.5086297F,
         -0.9982829F,
         -0.033819415F,
         -0.033819415F,
         -0.033819415F,
         -0.3796829F,
         -0.753341F,
         -0.3796829F,
         -0.3796829F,
         -0.43214726F,
         -0.78216845F,
         -0.43214726F,
         0.121284805F,
         -0.43214726F,
         -0.78216845F,
         0.121284805F,
         -0.43214726F,
         0.121284805F,
         -0.78216845F,
         -0.43214726F,
         -0.43214726F,
         -0.5086297F,
         -0.85865086F,
         0.04480237F,
         0.04480237F,
         0.04480237F,
         -0.85865086F,
         -0.5086297F,
         0.04480237F,
         0.04480237F,
         -0.85865086F,
         0.04480237F,
         -0.5086297F,
         -0.033819415F,
         -0.9982829F,
         -0.033819415F,
         -0.033819415F,
         -0.3796829F,
         -0.3796829F,
         -0.753341F,
         -0.3796829F,
         -0.43214726F,
         -0.43214726F,
         -0.78216845F,
         0.121284805F,
         -0.43214726F,
         0.121284805F,
         -0.78216845F,
         -0.43214726F,
         0.121284805F,
         -0.43214726F,
         -0.78216845F,
         -0.43214726F,
         -0.5086297F,
         0.04480237F,
         -0.85865086F,
         0.04480237F,
         0.04480237F,
         -0.5086297F,
         -0.85865086F,
         0.04480237F,
         0.04480237F,
         0.04480237F,
         -0.85865086F,
         -0.5086297F,
         -0.033819415F,
         -0.033819415F,
         -0.9982829F,
         -0.033819415F,
         -0.3796829F,
         -0.3796829F,
         -0.3796829F,
         -0.753341F,
         -0.43214726F,
         -0.43214726F,
         0.121284805F,
         -0.78216845F,
         -0.43214726F,
         0.121284805F,
         -0.43214726F,
         -0.78216845F,
         0.121284805F,
         -0.43214726F,
         -0.43214726F,
         -0.78216845F,
         -0.5086297F,
         0.04480237F,
         0.04480237F,
         -0.85865086F,
         0.04480237F,
         -0.5086297F,
         0.04480237F,
         -0.85865086F,
         0.04480237F,
         0.04480237F,
         -0.5086297F,
         -0.85865086F,
         -0.033819415F,
         -0.033819415F,
         -0.033819415F,
         -0.9982829F,
         -0.32398477F,
         -0.6740059F,
         -0.32398477F,
         0.5794685F,
         -0.40046722F,
         -0.7504884F,
         0.15296486F,
         0.502986F,
         0.15296486F,
         -0.7504884F,
         -0.40046722F,
         0.502986F,
         0.08164729F,
         -0.8828162F,
         0.08164729F,
         0.4553054F,
         -0.08164729F,
         -0.4553054F,
         -0.08164729F,
         0.8828162F,
         -0.15296486F,
         -0.502986F,
         0.40046722F,
         0.7504884F,
         0.40046722F,
         -0.502986F,
         -0.15296486F,
         0.7504884F,
         0.32398477F,
         -0.5794685F,
         0.32398477F,
         0.6740059F,
         -0.32398477F,
         -0.32398477F,
         -0.6740059F,
         0.5794685F,
         -0.40046722F,
         0.15296486F,
         -0.7504884F,
         0.502986F,
         0.15296486F,
         -0.40046722F,
         -0.7504884F,
         0.502986F,
         0.08164729F,
         0.08164729F,
         -0.8828162F,
         0.4553054F,
         -0.08164729F,
         -0.08164729F,
         -0.4553054F,
         0.8828162F,
         -0.15296486F,
         0.40046722F,
         -0.502986F,
         0.7504884F,
         0.40046722F,
         -0.15296486F,
         -0.502986F,
         0.7504884F,
         0.32398477F,
         0.32398477F,
         -0.5794685F,
         0.6740059F,
         -0.32398477F,
         -0.6740059F,
         0.5794685F,
         -0.32398477F,
         -0.40046722F,
         -0.7504884F,
         0.502986F,
         0.15296486F,
         0.15296486F,
         -0.7504884F,
         0.502986F,
         -0.40046722F,
         0.08164729F,
         -0.8828162F,
         0.4553054F,
         0.08164729F,
         -0.08164729F,
         -0.4553054F,
         0.8828162F,
         -0.08164729F,
         -0.15296486F,
         -0.502986F,
         0.7504884F,
         0.40046722F,
         0.40046722F,
         -0.502986F,
         0.7504884F,
         -0.15296486F,
         0.32398477F,
         -0.5794685F,
         0.6740059F,
         0.32398477F,
         -0.32398477F,
         -0.32398477F,
         0.5794685F,
         -0.6740059F,
         -0.40046722F,
         0.15296486F,
         0.502986F,
         -0.7504884F,
         0.15296486F,
         -0.40046722F,
         0.502986F,
         -0.7504884F,
         0.08164729F,
         0.08164729F,
         0.4553054F,
         -0.8828162F,
         -0.08164729F,
         -0.08164729F,
         0.8828162F,
         -0.4553054F,
         -0.15296486F,
         0.40046722F,
         0.7504884F,
         -0.502986F,
         0.40046722F,
         -0.15296486F,
         0.7504884F,
         -0.502986F,
         0.32398477F,
         0.32398477F,
         0.6740059F,
         -0.5794685F,
         -0.32398477F,
         0.5794685F,
         -0.6740059F,
         -0.32398477F,
         -0.40046722F,
         0.502986F,
         -0.7504884F,
         0.15296486F,
         0.15296486F,
         0.502986F,
         -0.7504884F,
         -0.40046722F,
         0.08164729F,
         0.4553054F,
         -0.8828162F,
         0.08164729F,
         -0.08164729F,
         0.8828162F,
         -0.4553054F,
         -0.08164729F,
         -0.15296486F,
         0.7504884F,
         -0.502986F,
         0.40046722F,
         0.40046722F,
         0.7504884F,
         -0.502986F,
         -0.15296486F,
         0.32398477F,
         0.6740059F,
         -0.5794685F,
         0.32398477F,
         -0.32398477F,
         0.5794685F,
         -0.32398477F,
         -0.6740059F,
         -0.40046722F,
         0.502986F,
         0.15296486F,
         -0.7504884F,
         0.15296486F,
         0.502986F,
         -0.40046722F,
         -0.7504884F,
         0.08164729F,
         0.4553054F,
         0.08164729F,
         -0.8828162F,
         -0.08164729F,
         0.8828162F,
         -0.08164729F,
         -0.4553054F,
         -0.15296486F,
         0.7504884F,
         0.40046722F,
         -0.502986F,
         0.40046722F,
         0.7504884F,
         -0.15296486F,
         -0.502986F,
         0.32398477F,
         0.6740059F,
         0.32398477F,
         -0.5794685F,
         0.5794685F,
         -0.32398477F,
         -0.6740059F,
         -0.32398477F,
         0.502986F,
         -0.40046722F,
         -0.7504884F,
         0.15296486F,
         0.502986F,
         0.15296486F,
         -0.7504884F,
         -0.40046722F,
         0.4553054F,
         0.08164729F,
         -0.8828162F,
         0.08164729F,
         0.8828162F,
         -0.08164729F,
         -0.4553054F,
         -0.08164729F,
         0.7504884F,
         -0.15296486F,
         -0.502986F,
         0.40046722F,
         0.7504884F,
         0.40046722F,
         -0.502986F,
         -0.15296486F,
         0.6740059F,
         0.32398477F,
         -0.5794685F,
         0.32398477F,
         0.5794685F,
         -0.32398477F,
         -0.32398477F,
         -0.6740059F,
         0.502986F,
         -0.40046722F,
         0.15296486F,
         -0.7504884F,
         0.502986F,
         0.15296486F,
         -0.40046722F,
         -0.7504884F,
         0.4553054F,
         0.08164729F,
         0.08164729F,
         -0.8828162F,
         0.8828162F,
         -0.08164729F,
         -0.08164729F,
         -0.4553054F,
         0.7504884F,
         -0.15296486F,
         0.40046722F,
         -0.502986F,
         0.7504884F,
         0.40046722F,
         -0.15296486F,
         -0.502986F,
         0.6740059F,
         0.32398477F,
         0.32398477F,
         -0.5794685F,
         0.033819415F,
         0.033819415F,
         0.033819415F,
         0.9982829F,
         -0.04480237F,
         -0.04480237F,
         0.5086297F,
         0.85865086F,
         -0.04480237F,
         0.5086297F,
         -0.04480237F,
         0.85865086F,
         -0.121284805F,
         0.43214726F,
         0.43214726F,
         0.78216845F,
         0.5086297F,
         -0.04480237F,
         -0.04480237F,
         0.85865086F,
         0.43214726F,
         -0.121284805F,
         0.43214726F,
         0.78216845F,
         0.43214726F,
         0.43214726F,
         -0.121284805F,
         0.78216845F,
         0.3796829F,
         0.3796829F,
         0.3796829F,
         0.753341F,
         0.033819415F,
         0.033819415F,
         0.9982829F,
         0.033819415F,
         -0.04480237F,
         0.04480237F,
         0.85865086F,
         0.5086297F,
         -0.04480237F,
         0.5086297F,
         0.85865086F,
         -0.04480237F,
         -0.121284805F,
         0.43214726F,
         0.78216845F,
         0.43214726F,
         0.5086297F,
         -0.04480237F,
         0.85865086F,
         -0.04480237F,
         0.43214726F,
         -0.121284805F,
         0.78216845F,
         0.43214726F,
         0.43214726F,
         0.43214726F,
         0.78216845F,
         -0.121284805F,
         0.3796829F,
         0.3796829F,
         0.753341F,
         0.3796829F,
         0.033819415F,
         0.9982829F,
         0.033819415F,
         0.033819415F,
         -0.04480237F,
         0.85865086F,
         -0.04480237F,
         0.5086297F,
         -0.04480237F,
         0.85865086F,
         0.5086297F,
         -0.04480237F,
         -0.121284805F,
         0.78216845F,
         0.43214726F,
         0.43214726F,
         0.5086297F,
         0.85865086F,
         -0.04480237F,
         -0.04480237F,
         0.43214726F,
         0.78216845F,
         -0.121284805F,
         0.43214726F,
         0.43214726F,
         0.78216845F,
         0.43214726F,
         -0.121284805F,
         0.3796829F,
         0.753341F,
         0.3796829F,
         0.3796829F,
         0.9982829F,
         0.033819415F,
         0.033819415F,
         0.033819415F,
         0.85865086F,
         -0.04480237F,
         -0.04480237F,
         0.5086297F,
         0.85865086F,
         -0.04480237F,
         0.5086297F,
         -0.04480237F,
         0.78216845F,
         -0.121284805F,
         0.43214726F,
         0.43214726F,
         0.85865086F,
         0.5086297F,
         -0.04480237F,
         -0.04480237F,
         0.78216845F,
         0.43214726F,
         -0.121284805F,
         0.43214726F,
         0.78216845F,
         0.43214726F,
         0.43214726F,
         -0.121284805F,
         0.753341F,
         0.3796829F,
         0.3796829F,
         0.3796829F
      };

      for (int ixx = 0; ixx < grad4.length; ixx++) {
         grad4[ixx] = (float)(grad4[ixx] / 0.0220065933241897);
      }

      int ixx = 0;

      for (int j = 0; ixx < GRADIENTS_4D.length; j++) {
         if (j == grad4.length) {
            j = 0;
         }

         GRADIENTS_4D[ixx] = grad4[j];
         ixx++;
      }
   }
}
