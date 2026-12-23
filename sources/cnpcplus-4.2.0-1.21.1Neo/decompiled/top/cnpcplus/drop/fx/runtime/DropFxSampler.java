package top.cnpcplus.drop.fx.runtime;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.RandomSource;
import top.cnpcplus.drop.fx.DropFxCaps;
import top.cnpcplus.drop.fx.ShapePreset;

public final class DropFxSampler {
   private static final Map<ShapePreset, double[]> CACHE = new HashMap<>();
   private static final Deque<ShapePreset> LRU = new ArrayDeque<>();
   private static final RandomSource PREVIEW_RND = RandomSource.create(42L);

   private DropFxSampler() {
   }

   public static double[] points(ShapePreset preset) {
      double[] hit = CACHE.get(preset);
      if (hit != null) {
         touch(preset);
         return hit;
      } else {
         double[] pts = compute(preset, PREVIEW_RND);
         put(preset, pts);
         return pts;
      }
   }

   public static void prefetch(ShapePreset preset) {
      try {
         double[] pts = compute(preset, RandomSource.create(preset.hashCode()));
         put(preset, pts);
      } catch (Throwable var2) {
      }
   }

   private static double[] compute(ShapePreset p, RandomSource rnd) {
      int n = DropFxCaps.pointsFor(p.density);
      List<double[]> unit = new ArrayList<>(n);
      p.type.sample(Math.max(1, n), rnd, unit);
      double r = Math.abs(p.radius);
      double unitShift = (p.inset ? -1.0 : 1.0) * p.insetAmount * 0.1;
      double[] out = new double[unit.size() * 3];

      for (int i = 0; i < unit.size(); i++) {
         double ux = unit.get(i)[0];
         double uz = unit.get(i)[1];
         double len = Math.sqrt(ux * ux + uz * uz);
         double mx = ux;
         double mz = uz;
         if (len > 1.0E-6) {
            mx = ux + ux / len * unitShift;
            mz = uz + uz / len * unitShift;
         }

         out[i * 3] = mx * r;
         out[i * 3 + 1] = 0.0;
         out[i * 3 + 2] = mz * r;
      }

      return out;
   }

   private static void touch(ShapePreset k) {
      LRU.remove(k);
      LRU.addLast(k);
   }

   private static synchronized void put(ShapePreset k, double[] v) {
      if (CACHE.put(k, v) == null) {
         LRU.addLast(k);
      }

      while (CACHE.size() > 512) {
         ShapePreset old = LRU.pollFirst();
         if (old == null) {
            break;
         }

         CACHE.remove(old);
      }
   }
}
