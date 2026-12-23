package org.admany.taczt.platform.v21.raytrace;

import java.util.Optional;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BulletCollisionMath {
   private static final double EPSILON = 1.0E-7;

   private BulletCollisionMath() {
   }

   public static Optional<Vec3> clip(AABB box, Vec3 start, Vec3 end) {
      double dx = end.x - start.x;
      double dy = end.y - start.y;
      double dz = end.z - start.z;
      double nearest = 1.0;
      if (dx > 1.0E-7 || dx < -1.0E-7) {
         nearest = plane(nearest, (dx > 0.0 ? box.minX : box.maxX) - start.x, dx, start.y, dy, box.minY, box.maxY, start.z, dz, box.minZ, box.maxZ);
      }

      if (dy > 1.0E-7 || dy < -1.0E-7) {
         nearest = plane(nearest, (dy > 0.0 ? box.minY : box.maxY) - start.y, dy, start.z, dz, box.minZ, box.maxZ, start.x, dx, box.minX, box.maxX);
      }

      if (dz > 1.0E-7 || dz < -1.0E-7) {
         nearest = plane(nearest, (dz > 0.0 ? box.minZ : box.maxZ) - start.z, dz, start.x, dx, box.minX, box.maxX, start.y, dy, box.minY, box.maxY);
      }

      return nearest == 1.0 ? Optional.empty() : Optional.of(start.add(nearest * dx, nearest * dy, nearest * dz));
   }

   private static double plane(
      double nearest,
      double offset,
      double direction,
      double firstStart,
      double firstDelta,
      double firstMin,
      double firstMax,
      double secondStart,
      double secondDelta,
      double secondMin,
      double secondMax
   ) {
      double fraction = offset / direction;
      if (fraction > 0.0 && fraction < nearest) {
         double first = firstStart + fraction * firstDelta;
         double second = secondStart + fraction * secondDelta;
         return firstMin - 1.0E-7 < first && first < firstMax + 1.0E-7 && secondMin - 1.0E-7 < second && second < secondMax + 1.0E-7 ? fraction : nearest;
      } else {
         return nearest;
      }
   }

   public static AABB nonPlayerBounds(AABB box, double x, double y, double z, boolean mountedOrTarget) {
      double minX = x < 0.0 ? box.minX + x : box.minX;
      double minY = y < 0.0 ? box.minY + y : box.minY;
      double minZ = z < 0.0 ? box.minZ + z : box.minZ;
      double maxX = x > 0.0 ? box.maxX + x : box.maxX;
      double maxY = y > 0.0 ? box.maxY + y : box.maxY;
      double maxZ = z > 0.0 ? box.maxZ + z : box.maxZ;
      if (mountedOrTarget) {
         double shiftX = -2.5 * x;
         double shiftY = -2.5 * y;
         double shiftZ = -2.5 * z;
         minX += shiftX;
         maxX += shiftX;
         minY += shiftY;
         maxY += shiftY;
         minZ += shiftZ;
         maxZ += shiftZ;
      }

      double shiftX = -5.0 * x;
      double shiftY = -5.0 * y;
      double shiftZ = -5.0 * z;
      return new AABB(minX + shiftX, minY + shiftY, minZ + shiftZ, maxX + shiftX, maxY + shiftY, maxZ + shiftZ);
   }
}
