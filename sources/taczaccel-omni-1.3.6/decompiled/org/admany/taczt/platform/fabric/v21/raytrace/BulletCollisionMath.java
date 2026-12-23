package org.admany.taczt.platform.fabric.v21.raytrace;

import java.util.Optional;
import net.minecraft.class_238;
import net.minecraft.class_243;

public final class BulletCollisionMath {
   private static final double EPSILON = 1.0E-7;

   private BulletCollisionMath() {
   }

   public static Optional<class_243> clip(class_238 box, class_243 start, class_243 end) {
      double dx = end.field_1352 - start.field_1352;
      double dy = end.field_1351 - start.field_1351;
      double dz = end.field_1350 - start.field_1350;
      double nearest = 1.0;
      if (dx > 1.0E-7 || dx < -1.0E-7) {
         nearest = plane(
            nearest,
            (dx > 0.0 ? box.field_1323 : box.field_1320) - start.field_1352,
            dx,
            start.field_1351,
            dy,
            box.field_1322,
            box.field_1325,
            start.field_1350,
            dz,
            box.field_1321,
            box.field_1324
         );
      }

      if (dy > 1.0E-7 || dy < -1.0E-7) {
         nearest = plane(
            nearest,
            (dy > 0.0 ? box.field_1322 : box.field_1325) - start.field_1351,
            dy,
            start.field_1350,
            dz,
            box.field_1321,
            box.field_1324,
            start.field_1352,
            dx,
            box.field_1323,
            box.field_1320
         );
      }

      if (dz > 1.0E-7 || dz < -1.0E-7) {
         nearest = plane(
            nearest,
            (dz > 0.0 ? box.field_1321 : box.field_1324) - start.field_1350,
            dz,
            start.field_1352,
            dx,
            box.field_1323,
            box.field_1320,
            start.field_1351,
            dy,
            box.field_1322,
            box.field_1325
         );
      }

      return nearest == 1.0 ? Optional.empty() : Optional.of(start.method_1031(nearest * dx, nearest * dy, nearest * dz));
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

   public static class_238 nonPlayerBounds(class_238 box, double x, double y, double z, boolean mountedOrTarget) {
      double minX = x < 0.0 ? box.field_1323 + x : box.field_1323;
      double minY = y < 0.0 ? box.field_1322 + y : box.field_1322;
      double minZ = z < 0.0 ? box.field_1321 + z : box.field_1321;
      double maxX = x > 0.0 ? box.field_1320 + x : box.field_1320;
      double maxY = y > 0.0 ? box.field_1325 + y : box.field_1325;
      double maxZ = z > 0.0 ? box.field_1324 + z : box.field_1324;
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
      return new class_238(minX + shiftX, minY + shiftY, minZ + shiftZ, maxX + shiftX, maxY + shiftY, maxZ + shiftZ);
   }
}
