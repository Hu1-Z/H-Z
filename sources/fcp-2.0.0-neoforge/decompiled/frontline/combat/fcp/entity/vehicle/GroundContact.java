package frontline.combat.fcp.entity.vehicle;

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.math.Axis;
import frontline.combat.fcp.team.VehicleTeamLock;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Matrix4d;
import org.joml.Vector4d;

public interface GroundContact {
   double MAX_SHIFT = 2.0;
   float MAX_TILT = 30.0F;

   float fcp$groundOffset(float var1);

   void fcp$setRestHeight(double var1, double var3);

   RigidTerrainRest.RestMemo fcp$restMemo();

   static boolean applies(VehicleEntity v) {
      if (v.getVehicleType() == VehicleType.HELICOPTER && v.onGround() && VehicleTeamLock.isFcpVehicle(v)) {
         List<Vec3> points = v.computed().getTerrainCompat();
         return points != null && points.size() >= 3;
      } else {
         return false;
      }
   }

   static boolean settle(VehicleEntity v) {
      if (!applies(v)) {
         return false;
      }

      List<Vec3> points = v.computed().getTerrainCompat();
      float pitch = v.getXRot();
      float roll = v.getRoll();
      int n = points.size();
      double[] h = new double[n];
      double[] g = new double[n];
      double[] a = new double[n];
      double[] b = new double[n];
      boolean[] ok = new boolean[n];
      int hits = 0;
      double d = 0.5;

      for (int i = 0; i < n; i++) {
         Vec3 p = points.get(i);
         Vector4d w = pose(v, pitch, roll).transform(new Vector4d(p.x, p.y, p.z, 1.0));
         Double ground = groundBelow(v, w.x, w.y, w.z);
         if (ground != null) {
            ok[i] = true;
            hits++;
            h[i] = w.y;
            g[i] = ground;
            a[i] = (pose(v, pitch + (float)d, roll).transform(new Vector4d(p.x, p.y, p.z, 1.0)).y - w.y) / d;
            b[i] = (pose(v, pitch, roll + (float)d).transform(new Vector4d(p.x, p.y, p.z, 1.0)).y - w.y) / d;
         }
      }

      if (hits < 3) {
         return false;
      }

      double[][] m = new double[3][3];
      double[] r = new double[3];

      for (int i = 0; i < n; i++) {
         if (ok[i]) {
            double[] row = new double[]{a[i], b[i], 1.0};
            double e = g[i] - h[i];

            for (int j = 0; j < 3; j++) {
               r[j] += row[j] * e;

               for (int k = 0; k < 3; k++) {
                  m[j][k] = m[j][k] + row[j] * row[k];
               }
            }
         }
      }

      m[0][0] = m[0][0] + 1.0E-4;
      m[1][1] = m[1][1] + 1.0E-4;
      double[] sol = solve3(m, r);
      if (sol == null) {
         return false;
      }

      float dp = (float)Mth.clamp(sol[0] * 0.5, -3.0, 3.0);
      float dr = (float)Mth.clamp(sol[1] * 0.5, -3.0, 3.0);
      v.setXRot(Mth.clamp(pitch + dp, -30.0F, 30.0F));
      v.setZRot(Mth.clamp(roll + dr, -30.0F, 30.0F));
      return true;
   }

   static float solve(VehicleEntity v) {
      if (!applies(v)) {
         return 0.0F;
      }

      List<Vec3> points = v.computed().getTerrainCompat();
      Matrix4d t = pose(v, v.getXRot(), v.getRoll());
      double lowest = Double.MAX_VALUE;

      for (Vec3 local : points) {
         Vector4d w = t.transform(new Vector4d(local.x, local.y, local.z, 1.0));
         Double ground = groundBelow(v, w.x, w.y, w.z);
         if (ground != null) {
            lowest = Math.min(lowest, w.y - ground);
         }
      }

      return lowest == Double.MAX_VALUE ? 0.0F : (float)Mth.clamp(-lowest, -2.0, 2.0);
   }

   static Matrix4d pose(VehicleEntity v, float pitch, float roll) {
      double h = v.getRotateOffsetHeight();
      return new Matrix4d()
         .translate(v.getX(), v.getY() + h, v.getZ())
         .rotate(Axis.YP.rotationDegrees(-v.getYRot()))
         .rotate(Axis.XP.rotationDegrees(pitch))
         .rotate(Axis.ZP.rotationDegrees(roll))
         .translate(0.0, -h, 0.0);
   }

   private static Double groundBelow(VehicleEntity v, double x, double y, double z) {
      BlockHitResult hit = v.level().clip(new ClipContext(new Vec3(x, y + 2.0, z), new Vec3(x, y - 2.0 - 1.0, z), Block.COLLIDER, Fluid.NONE, v));
      return hit.getType() == Type.MISS ? null : hit.getLocation().y;
   }

   private static double[] solve3(double[][] m, double[] r) {
      double det = det3(m);
      if (Math.abs(det) < 1.0E-12) {
         return null;
      }

      double[] out = new double[3];

      for (int c = 0; c < 3; c++) {
         double[][] mc = new double[3][];

         for (int i = 0; i < 3; i++) {
            mc[i] = (double[])m[i].clone();
            mc[i][c] = r[i];
         }

         out[c] = det3(mc) / det;
      }

      return out;
   }

   private static double det3(double[][] m) {
      return m[0][0] * (m[1][1] * m[2][2] - m[1][2] * m[2][1])
         - m[0][1] * (m[1][0] * m[2][2] - m[1][2] * m[2][0])
         + m[0][2] * (m[1][0] * m[2][1] - m[1][1] * m[2][0]);
   }
}
