package top.cnpcplus.drop.fx;

import java.util.List;
import net.minecraft.util.RandomSource;

public enum ShapeType {
   CIRCLE {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         for (int i = 0; i < count; i++) {
            double a = (Math.PI * 2) * i / count;
            out.add(new double[]{Math.cos(a), Math.sin(a)});
         }
      }
   },
   SQUARE {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         ShapeType.perimeterOf(count, 4, a -> ShapeType.squarePoint(a), out);
      }
   },
   TRIANGLE {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         ShapeType.perimeterOf(count, 3, a -> ShapeType.regularPolygonPoint(a, 3), out);
      }
   },
   PENTAGON {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         ShapeType.perimeterOf(count, 5, a -> ShapeType.regularPolygonPoint(a, 5), out);
      }
   },
   HEXAGON {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         ShapeType.perimeterOf(count, 6, a -> ShapeType.regularPolygonPoint(a, 6), out);
      }
   },
   PENTA_STAR {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         ShapeType.starOf(count, 5, 0.45, out);
      }
   },
   HEX_STAR {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         ShapeType.starOf(count, 6, 0.55, out);
      }
   },
   DIAMOND {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         for (int i = 0; i < count; i++) {
            double t = (Math.PI * 2) * i / count;
            double c = Math.abs(Math.cos(t));
            double s = Math.abs(Math.sin(t));
            double d = c + s;
            out.add(new double[]{Math.cos(t) / d, Math.sin(t) / d});
         }
      }
   },
   RECT_FRAME {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         double hw = 1.0;
         double hh = 0.6;
         double per = 4.0 * (hw + hh);

         for (int i = 0; i < count; i++) {
            double d = per * i / count;
            double x;
            double z;
            if (d < 2.0 * hw) {
               x = -hw + d;
               z = -hh;
            } else if (d < 2.0 * hw + hh) {
               x = hw;
               z = -hh + (d - 2.0 * hw);
            } else if (d < 4.0 * hw + hh) {
               x = hw - (d - 2.0 * hw - hh);
               z = hh;
            } else {
               x = -hw;
               z = hh - (d - 4.0 * hw - hh);
            }

            out.add(new double[]{x, z});
         }
      }
   },
   ELLIPSE {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         for (int i = 0; i < count; i++) {
            double a = (Math.PI * 2) * i / count;
            out.add(new double[]{Math.cos(a), Math.sin(a) * 0.6});
         }
      }
   },
   HEART {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         for (int i = 0; i < count; i++) {
            double t = (Math.PI * 2) * i / count;
            double x = 16.0 * Math.pow(Math.sin(t), 3.0);
            double z = -(13.0 * Math.cos(t) - 5.0 * Math.cos(2.0 * t) - 2.0 * Math.cos(3.0 * t) - Math.cos(4.0 * t));
            out.add(new double[]{x / 17.0, z / 17.0});
         }
      }
   },
   SPIRAL {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         double turns = 1.5;

         for (int i = 0; i < count; i++) {
            double f = (double)i / Math.max(1, count - 1);
            double a = (Math.PI * 2) * turns * f;
            double r = f;
            out.add(new double[]{Math.cos(a) * r, Math.sin(a) * r});
         }
      }
   },
   DOUBLE_SPIRAL {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         double turns = 1.5;

         for (int i = 0; i < count; i++) {
            double f = (double)i / Math.max(1, count - 1);
            double a = (Math.PI * 2) * turns * f;
            double r = f;
            out.add(new double[]{Math.cos(a) * r, Math.sin(a) * r});
            out.add(new double[]{Math.cos(a + Math.PI) * r, Math.sin(a + Math.PI) * r});
         }
      }
   },
   LINE {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         for (int i = 0; i < count; i++) {
            double f = count == 1 ? 0.0 : (double)i / (count - 1);
            out.add(new double[]{-1.0 + 2.0 * f, 0.0});
         }
      }
   },
   CROSS {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         int half = count / 2;

         for (int i = 0; i < half; i++) {
            double f = half == 1 ? 0.0 : (double)i / (half - 1);
            out.add(new double[]{-1.0 + 2.0 * f, 0.0});
            out.add(new double[]{0.0, -1.0 + 2.0 * f});
         }
      }
   },
   X_SHAPE {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         int half = count / 2;

         for (int i = 0; i < half; i++) {
            double f = half == 1 ? 0.0 : (double)i / (half - 1);
            double v = -1.0 + 2.0 * f;
            out.add(new double[]{v, v});
            out.add(new double[]{v, -v});
         }
      }
   },
   T_SHAPE {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         int half = count / 2;

         for (int i = 0; i < half; i++) {
            double f = half == 1 ? 0.0 : (double)i / (half - 1);
            out.add(new double[]{-1.0 + 2.0 * f, -0.5});
            if (i > 0) {
               out.add(new double[]{0.0, -0.5 + f});
            }
         }
      }
   },
   L_SHAPE {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         int half = count / 2;

         for (int i = 0; i < half; i++) {
            double f = half == 1 ? 0.0 : (double)i / (half - 1);
            out.add(new double[]{-0.6, -0.5 + f});
            out.add(new double[]{-0.6 + f, 0.5});
         }
      }
   },
   ARROW {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         int shaft = count / 2;
         int head = count - shaft;

         for (int i = 0; i < shaft; i++) {
            double f = shaft == 1 ? 0.0 : (double)i / (shaft - 1);
            out.add(new double[]{-1.0 + 0.7 * f, 0.0});
         }

         for (int i = 0; i < head / 2; i++) {
            double f = head < 2 ? 0.0 : (double)i / Math.max(1, head / 2 - 1);
            out.add(new double[]{0.4 + 0.6 * f, -0.6 * f});
            out.add(new double[]{0.4 + 0.6 * f, 0.6 * f});
         }
      }
   },
   WAVE {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         for (int i = 0; i < count; i++) {
            double f = (double)i / Math.max(1, count - 1);
            out.add(new double[]{-1.0 + 2.0 * f, Math.sin(f * Math.PI * 3.0) * 0.5});
         }
      }
   },
   GRID {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         for (int i = 0; i < count; i++) {
            int gx = rnd.nextInt(5);
            int gz = rnd.nextInt(5);
            out.add(new double[]{-1.0 + gx * 0.5, -1.0 + gz * 0.5});
         }
      }
   },
   DISC {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         for (int i = 0; i < count; i++) {
            double a = (Math.PI * 2) * rnd.nextDouble();
            double r = Math.sqrt(rnd.nextDouble());
            out.add(new double[]{Math.cos(a) * r, Math.sin(a) * r});
         }
      }
   },
   SQUARE_FILL {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         for (int i = 0; i < count; i++) {
            out.add(new double[]{rnd.nextDouble() * 2.0 - 1.0, rnd.nextDouble() * 2.0 - 1.0});
         }
      }
   },
   RANDOM {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         DISC.sample(count, rnd, out);
      }
   },
   RING_DOTS {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         int n = Math.min(count, 16);

         for (int i = 0; i < n; i++) {
            double a = (Math.PI * 2) * i / n;
            out.add(new double[]{Math.cos(a), Math.sin(a)});
         }

         for (int i = n; i < count; i++) {
            double a = (Math.PI * 2) * rnd.nextDouble();
            out.add(new double[]{Math.cos(a), Math.sin(a)});
         }
      }
   },
   DIAMOND_STAR {
      @Override
      public void sample(int count, RandomSource rnd, List<double[]> out) {
         ShapeType.starOf(count, 4, 0.4, out);
      }
   };

   public abstract void sample(int var1, RandomSource var2, List<double[]> var3);

   private static void perimeterOf(int count, int sides, ShapeType.UnitPointFn fn, List<double[]> out) {
      for (int i = 0; i < count; i++) {
         out.add(fn.at((double)i / count));
      }
   }

   private static double[] regularPolygonPoint(double a, int n) {
      double seg = 1.0 / n;
      int side = Math.min(n - 1, (int)(a / seg));
      double local = a - side * seg;
      double a0 = (-Math.PI / 2) + (Math.PI * 2) * side / n;
      double a1 = (-Math.PI / 2) + (Math.PI * 2) * (side + 1) / n;
      double x0 = Math.cos(a0);
      double z0 = Math.sin(a0);
      double x1 = Math.cos(a1);
      double z1 = Math.sin(a1);
      return new double[]{x0 + (x1 - x0) * local, z0 + (z1 - z0) * local};
   }

   private static double[] squarePoint(double a) {
      return regularPolygonPoint(a + 0.125, 4);
   }

   private static void starOf(int count, int n, double inner, List<double[]> out) {
      int tips = n * 2;

      for (int i = 0; i < count; i++) {
         double t = (double)i / count * tips;
         int seg = (int)t;
         double f = t - seg;
         double r0 = seg % 2 == 0 ? 1.0 : inner;
         double r1 = (seg + 1) % 2 == 0 ? 1.0 : inner;
         double a0 = (-Math.PI / 2) + (Math.PI * 2) * seg / tips;
         double a1 = (-Math.PI / 2) + (Math.PI * 2) * (seg + 1) / tips;
         double x = lerp(Math.cos(a0) * r0, Math.cos(a1) * r1, f);
         double z = lerp(Math.sin(a0) * r0, Math.sin(a1) * r1, f);
         out.add(new double[]{x, z});
      }
   }

   private static double lerp(double a, double b, double f) {
      return a + (b - a) * f;
   }

   private interface UnitPointFn {
      double[] at(double var1);
   }
}
