package frontline.combat.fcp.entity.vehicle;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Vector3d;

public final class SafeDismount {
   private static final double MAX_RISE = 1.5;
   private static final double MAX_SHIFT = 1.5;
   private static final double STEP = 0.25;

   private SafeDismount() {
   }

   public static Vec3 vet(VehicleEntity vehicle, LivingEntity passenger, Vec3 wanted, boolean grounded) {
      Vec3[] from = new Vec3[]{passenger.getEyePosition(), vehicle.position()};
      Vec3 start = wanted;
      if (grounded && vehicle.onGround() && start.y < vehicle.getY()) {
         start = new Vec3(start.x, vehicle.getY(), start.z);
      }

      if (start == wanted && fits(vehicle, passenger, from, wanted)) {
         return wanted;
      }

      Vec3 found = nearest(vehicle, passenger, from, start, around(start));
      if (found != null) {
         return found;
      }

      AABB body = hitboxBounds(vehicle);
      double gap = passenger.getBbWidth() / 2.0F + 0.3;
      double y = vehicle.getY();
      double cx = clamp(start.x, body.minX, body.maxX);
      double cz = clamp(start.z, body.minZ, body.maxZ);
      List<Vec3> edge = new ArrayList<>(
         List.of(new Vec3(body.minX - gap, y, cz), new Vec3(body.maxX + gap, y, cz), new Vec3(cx, y, body.minZ - gap), new Vec3(cx, y, body.maxZ + gap))
      );

      for (Vec3 e : List.copyOf(edge)) {
         edge.addAll(around(e));
      }

      found = nearest(vehicle, passenger, from, start, edge);
      return found != null ? found : new Vec3(vehicle.getX(), body.maxY, vehicle.getZ());
   }

   private static List<Vec3> around(Vec3 c) {
      List<Vec3> out = new ArrayList<>();

      for (double dx = -1.5; dx <= 1.500000001; dx += 0.25) {
         for (double dz = -1.5; dz <= 1.500000001; dz += 0.25) {
            if (dx * dx + dz * dz <= 2.250000001) {
               for (double dy = 0.0; dy <= 1.500000001; dy += 0.25) {
                  out.add(c.add(dx, dy, dz));
               }
            }
         }
      }

      return out;
   }

   private static Vec3 nearest(VehicleEntity vehicle, LivingEntity passenger, Vec3[] from, Vec3 to, List<Vec3> candidates) {
      candidates.sort(Comparator.comparingDouble(px -> px.distanceToSqr(to)));

      for (Vec3 p : candidates) {
         if (fits(vehicle, passenger, from, p)) {
            return p;
         }
      }

      return null;
   }

   private static boolean fits(VehicleEntity vehicle, LivingEntity passenger, Vec3[] from, Vec3 pos) {
      if (!DismountHelper.canDismountTo(vehicle.level(), pos, passenger, Pose.STANDING)) {
         return false;
      }

      AABB box = passenger.getLocalBoundsForPose(Pose.STANDING).move(pos);

      for (OBB obb : hitboxes(vehicle)) {
         if (OBB.isColliding(obb, box)) {
            return false;
         }
      }

      Vec3 body = pos.add(0.0, box.getYsize() * 0.5, 0.0);

      for (Vec3 origin : from) {
         if (vehicle.level().clip(new ClipContext(origin, body, Block.COLLIDER, Fluid.NONE, passenger)).getType() != Type.MISS) {
            return false;
         }
      }

      return true;
   }

   private static double clamp(double v, double lo, double hi) {
      return Math.max(lo, Math.min(hi, v));
   }

   private static List<OBB> hitboxes(VehicleEntity vehicle) {
      List<OBB> obbs = vehicle.getOBBs();
      return obbs == null ? List.of() : obbs;
   }

   private static AABB hitboxBounds(VehicleEntity vehicle) {
      double x0 = Double.MAX_VALUE;
      double y0 = Double.MAX_VALUE;
      double z0 = Double.MAX_VALUE;
      double x1 = -Double.MAX_VALUE;
      double y1 = -Double.MAX_VALUE;
      double z1 = -Double.MAX_VALUE;

      for (OBB obb : hitboxes(vehicle)) {
         for (Vector3d v : obb.getVertices()) {
            x0 = Math.min(x0, v.x);
            y0 = Math.min(y0, v.y);
            z0 = Math.min(z0, v.z);
            x1 = Math.max(x1, v.x);
            y1 = Math.max(y1, v.y);
            z1 = Math.max(z1, v.z);
         }
      }

      return x0 == Double.MAX_VALUE ? vehicle.getBoundingBox() : new AABB(x0, y0, z0, x1, y1, z1);
   }
}
