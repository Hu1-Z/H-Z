package frontline.combat.fcp.entity.vehicle;

import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.Arrays;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4d;
import org.joml.Vector4d;

public final class RigidTerrainRest {
   private static final int COLS = 5;
   private static final int ROWS = 9;
   private static final double MAX_SLOPE = 1.0;
   private static final double HOLD = 0.001;
   private static final float SMOOTHING = 0.1F;
   private static final double GAIN = 1.0;
   private static final float MAX_TILT = 45.0F;
   private static final double MAX_STEP = 1.5;
   private static final double MID_BAND = 0.26;
   private static final int SEARCH_STEPS = 24;
   private static final double GOLDEN = (Math.sqrt(5.0) - 1.0) / 2.0;
   private static final double LEVEL = 1.0E-6;

   private RigidTerrainRest() {
   }

   public static void apply(VehicleEntity vehicle) {
      OBBInfo box = vehicle.getCollisionOBBInfo();
      if (box != null) {
         if (!vehicle.onGround() && vehicle.isInFluidType()) {
            vehicle.setXRot(vehicle.getXRot() * 0.9F);
            vehicle.setZRot(vehicle.getRoll() * 0.9F);
         } else {
            Vec3 c = box.getPosition();
            Vec3 s = box.getSize();
            double bottom = c.y - s.y;
            double searchUp = Math.min(vehicle.maxUpStep(), 1.5);
            double searchDown = Math.max(Math.max(s.x, s.y), s.z);
            Matrix4d flat = vehicle.getWheelsTransform(1.0F);
            Level level = vehicle.level();
            int n = 45;
            int used = 0;
            double[][] grid = new double[5][9];

            for (int i = 0; i < 5; i++) {
               double lx = c.x - s.x + 2.0 * s.x * i / 4.0;

               for (int j = 0; j < 9; j++) {
                  double lz = c.z - s.z + 2.0 * s.z * j / 8.0;
                  Vector4d w = flat.transform(new Vector4d(lx, bottom, lz, 1.0));
                  grid[i][j] = terrainTop(level, w.x, w.z, w.y + searchUp, w.y - searchDown) - w.y;
               }
            }

            double[] xs = new double[n];
            double[] zs = new double[n];
            double[] ts = new double[n];
            double[] flatGrid = new double[n];

            for (int i = 0; i < 5; i++) {
               for (int j = 0; j < 9; j++) {
                  double t = grid[i][j];
                  flatGrid[i * 9 + j] = t;
                  if (!Double.isNaN(t) && !isWall(grid, i, j)) {
                     xs[used] = 2.0 * s.x * i / 4.0 - s.x;
                     zs[used] = 2.0 * s.z * j / 8.0 - s.z;
                     ts[used] = t;
                     used++;
                  }
               }
            }

            if (used >= 3) {
               double gain = Math.max(vehicle.data().compute().getTerrainCompatRotateRate() * 1.0, 0.001);
               double a0 = Math.tan(Math.toRadians(vehicle.getRoll())) / gain;
               double b0 = -Math.tan(Math.toRadians(vehicle.getXRot())) / gain;
               GroundContact contact = (GroundContact)vehicle;
               double[] best = restSlopes(contact.fcp$restMemo(), flatGrid, xs, zs, ts, used, a0, b0);
               double midHeight = -Double.MAX_VALUE;
               double a = Math.tan(Math.toRadians(vehicle.getRoll()));
               double b = -Math.tan(Math.toRadians(vehicle.getXRot()));

               for (int i = 0; i < used; i++) {
                  if (Math.abs(zs[i]) <= s.z * 0.26) {
                     midHeight = Math.max(midHeight, ts[i] - a * xs[i] - b * zs[i]);
                  }
               }

               contact.fcp$setRestHeight(centreHeight(xs, zs, ts, used, best[0], best[1]), midHeight == -Double.MAX_VALUE ? Double.NaN : midHeight);
               float targetXRot = Mth.clamp((float)(-Math.toDegrees(Math.atan(best[1] * gain))), -45.0F, 45.0F);
               float targetRoll = Mth.clamp((float)Math.toDegrees(Math.atan(best[0] * gain)), -45.0F, 45.0F);
               vehicle.setXRot(Mth.rotLerp(0.1F, vehicle.getXRot(), targetXRot));
               vehicle.setZRot(Mth.rotLerp(0.1F, vehicle.getRoll(), targetRoll));
            }
         }
      }
   }

   private static double centreHeight(double[] xs, double[] zs, double[] ts, int n, double a, double b) {
      double h = -Double.MAX_VALUE;

      for (int i = 0; i < n; i++) {
         h = Math.max(h, ts[i] - a * xs[i] - b * zs[i]);
      }

      return h;
   }

   private static double objective(double[] xs, double[] zs, double[] ts, int n, double a, double b, double a0, double b0) {
      double da = a - a0;
      double db = b - b0;
      return centreHeight(xs, zs, ts, n, a, b) + 0.001 * (da * da + db * db);
   }

   private static double[] restSlopes(RigidTerrainRest.RestMemo memo, double[] grid, double[] xs, double[] zs, double[] ts, int used, double a0, double b0) {
      if (used == grid.length && isLevel(ts, used)) {
         return new double[]{0.0, 0.0};
      }

      if (Arrays.equals(memo.grid, grid)) {
         return memo.slopes;
      }

      memo.grid = grid;
      memo.slopes = minimise(xs, zs, ts, used, a0, b0);
      return memo.slopes;
   }

   private static boolean isLevel(double[] ts, int n) {
      for (int i = 1; i < n; i++) {
         if (Math.abs(ts[i] - ts[0]) > 1.0E-6) {
            return false;
         }
      }

      return true;
   }

   private static double[] minimise(double[] xs, double[] zs, double[] ts, int n, double a0, double b0) {
      double lo = -1.0;
      double hi = 1.0;
      double m1 = hi - GOLDEN * (hi - lo);
      double m2 = lo + GOLDEN * (hi - lo);
      double[] r1 = bestOverB(xs, zs, ts, n, m1, a0, b0);
      double[] r2 = bestOverB(xs, zs, ts, n, m2, a0, b0);

      for (int it = 0; it < 24; it++) {
         if (r1[1] <= r2[1]) {
            hi = m2;
            m2 = m1;
            r2 = r1;
            m1 = hi - GOLDEN * (hi - lo);
            r1 = bestOverB(xs, zs, ts, n, m1, a0, b0);
         } else {
            lo = m1;
            m1 = m2;
            r1 = r2;
            m2 = lo + GOLDEN * (hi - lo);
            r2 = bestOverB(xs, zs, ts, n, m2, a0, b0);
         }
      }

      return r1[1] <= r2[1] ? new double[]{m1, r1[0]} : new double[]{m2, r2[0]};
   }

   private static double[] bestOverB(double[] xs, double[] zs, double[] ts, int n, double a, double a0, double b0) {
      double lo = -1.0;
      double hi = 1.0;
      double m1 = hi - GOLDEN * (hi - lo);
      double m2 = lo + GOLDEN * (hi - lo);
      double f1 = objective(xs, zs, ts, n, a, m1, a0, b0);
      double f2 = objective(xs, zs, ts, n, a, m2, a0, b0);

      for (int it = 0; it < 24; it++) {
         if (f1 <= f2) {
            hi = m2;
            m2 = m1;
            f2 = f1;
            m1 = hi - GOLDEN * (hi - lo);
            f1 = objective(xs, zs, ts, n, a, m1, a0, b0);
         } else {
            lo = m1;
            m1 = m2;
            f1 = f2;
            m2 = lo + GOLDEN * (hi - lo);
            f2 = objective(xs, zs, ts, n, a, m2, a0, b0);
         }
      }

      return f1 <= f2 ? new double[]{m1, f1} : new double[]{m2, f2};
   }

   private static boolean isWall(double[][] grid, int i, int j) {
      double t = grid[i][j];
      int[][] near = new int[][]{{i - 1, j}, {i + 1, j}, {i, j - 1}, {i, j + 1}};

      for (int[] p : near) {
         if (p[0] >= 0 && p[0] < 5 && p[1] >= 0 && p[1] < 9) {
            double o = grid[p[0]][p[1]];
            if (!Double.isNaN(o) && t - o > 1.5) {
               return true;
            }
         }
      }

      return false;
   }

   private static double terrainTop(Level level, double x, double z, double fromY, double toY) {
      MutableBlockPos pos = new MutableBlockPos();
      int bx = Mth.floor(x);
      int bz = Mth.floor(z);
      double fx = x - bx;
      double fz = z - bz;

      for (int by = Mth.floor(fromY) + 1; by >= Mth.floor(toY); by--) {
         pos.set(bx, by, bz);
         VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
         if (!shape.isEmpty()) {
            double top = -1.0;

            for (AABB aabb : shape.toAabbs()) {
               if (fx >= aabb.minX && fx <= aabb.maxX && fz >= aabb.minZ && fz <= aabb.maxZ) {
                  top = Math.max(top, aabb.maxY);
               }
            }

            if (top < 0.0) {
               top = shape.max(Axis.Y);
            }

            return by + top > fromY ? Double.NaN : by + top;
         }
      }

      return Double.NaN;
   }

   public static final class RestMemo {
      private double[] grid;
      private double[] slopes;
   }
}
