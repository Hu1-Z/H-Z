package org.admany.taczt.platform.forge.raytrace;

import java.util.Optional;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BulletCollisionMath {
   private static final double EPSILON = 1.0E-7;

   private BulletCollisionMath() {
   }

   public static Optional<Vec3> clip(AABB box, Vec3 start, Vec3 end) {
      double dx = end.f_82479_ - start.f_82479_;
      double dy = end.f_82480_ - start.f_82480_;
      double dz = end.f_82481_ - start.f_82481_;
      double nearest = 1.0;
      if (dx > 1.0E-7 || dx < -1.0E-7) {
         nearest = plane(
            nearest,
            (dx > 0.0 ? box.f_82288_ : box.f_82291_) - start.f_82479_,
            dx,
            start.f_82480_,
            dy,
            box.f_82289_,
            box.f_82292_,
            start.f_82481_,
            dz,
            box.f_82290_,
            box.f_82293_
         );
      }

      if (dy > 1.0E-7 || dy < -1.0E-7) {
         nearest = plane(
            nearest,
            (dy > 0.0 ? box.f_82289_ : box.f_82292_) - start.f_82480_,
            dy,
            start.f_82481_,
            dz,
            box.f_82290_,
            box.f_82293_,
            start.f_82479_,
            dx,
            box.f_82288_,
            box.f_82291_
         );
      }

      if (dz > 1.0E-7 || dz < -1.0E-7) {
         nearest = plane(
            nearest,
            (dz > 0.0 ? box.f_82290_ : box.f_82293_) - start.f_82481_,
            dz,
            start.f_82479_,
            dx,
            box.f_82288_,
            box.f_82291_,
            start.f_82480_,
            dy,
            box.f_82289_,
            box.f_82292_
         );
      }

      return nearest == 1.0 ? Optional.empty() : Optional.of(start.m_82520_(nearest * dx, nearest * dy, nearest * dz));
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
      double minX = x < 0.0 ? box.f_82288_ + x : box.f_82288_;
      double minY = y < 0.0 ? box.f_82289_ + y : box.f_82289_;
      double minZ = z < 0.0 ? box.f_82290_ + z : box.f_82290_;
      double maxX = x > 0.0 ? box.f_82291_ + x : box.f_82291_;
      double maxY = y > 0.0 ? box.f_82292_ + y : box.f_82292_;
      double maxZ = z > 0.0 ? box.f_82293_ + z : box.f_82293_;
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
