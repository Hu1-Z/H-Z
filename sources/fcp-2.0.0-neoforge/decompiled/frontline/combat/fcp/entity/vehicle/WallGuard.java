package frontline.combat.fcp.entity.vehicle;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3d;

public final class WallGuard {
   private static final double WALL_ABOVE = 1.0;
   private static final double TOLERANCE = 0.05;
   private static final int PASSES = 3;

   private WallGuard() {
   }

   public static void pushOutOfWalls(VehicleEntity vehicle) {
      for (int pass = 0; pass < 3; pass++) {
         OBB box = vehicle.getCollisionOBB();
         if (box == null) {
            return;
         }

         Vector3d push = deepestWallPush(vehicle, box);
         if (push == null) {
            return;
         }

         double depth = Math.sqrt(push.x * push.x + push.z * push.z);
         if (depth <= 0.05) {
            return;
         }

         double k = (depth - 0.05) / depth;
         vehicle.setPos(vehicle.getX() + push.x * k, vehicle.getY(), vehicle.getZ() + push.z * k);
         vehicle.updateOBB();
         vehicle.refreshBoundingBoxFromOBBs();
      }
   }

   private static Vector3d deepestWallPush(VehicleEntity vehicle, OBB obb) {
      Level level = vehicle.level();
      AABB box = OBB.Companion.getWorldAABB(obb);
      Vector3d[] ax = obb.getAxes();
      Vector3d e = obb.extents();
      Vector3d up = ax[1];
      double ux = obb.center.x - up.x * e.y;
      double uy = obb.center.y - up.y * e.y;
      double uz = obb.center.z - up.z * e.y;
      double bottom = box.minY;
      Vector3d best = null;
      double deepest = 0.0;
      MutableBlockPos pos = new MutableBlockPos();

      for (int x = (int)Math.floor(box.minX); x <= (int)Math.floor(box.maxX); x++) {
         for (int z = (int)Math.floor(box.minZ); z <= (int)Math.floor(box.maxZ); z++) {
            for (int y = (int)Math.floor(bottom + 1.0); y <= (int)Math.floor(box.maxY); y++) {
               pos.set(x, y, z);
               VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
               if (!shape.isEmpty()) {
                  for (AABB part : shape.toAabbs()) {
                     AABB a = part.move(x, y, z);
                     double cx = (a.minX + a.maxX) / 2.0;
                     double cz = (a.minZ + a.maxZ) / 2.0;
                     double underside = Math.abs(up.y) < 0.001 ? bottom : uy - (up.x * (cx - ux) + up.z * (cz - uz)) / up.y;
                     if (!(a.maxY <= underside + 1.0)) {
                        Vector3d mtv = OBB.Companion.computeObbAabbMtv(obb, a);
                        if (mtv != null) {
                           double side = Math.sqrt(mtv.x * mtv.x + mtv.z * mtv.z);
                           if (side > Math.abs(mtv.y) && side > deepest) {
                              deepest = side;
                              best = new Vector3d(mtv.x, 0.0, mtv.z);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return best;
   }
}
