package com.moulberry.axiom.utils;

import com.moulberry.axiom.exceptions.FaultyImplementationError;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;

public class PositionUtils {
   public static final long MIN_POSITION_LONG = class_2338.method_10064(-33554432, -2048, -33554432);

   public static class_2350 getNearestDirection(double x, double y, double z) {
      class_2350 direction = class_2350.field_11043;
      double largestDot = Float.MIN_VALUE;

      for (class_2350 candidate : class_2350.values()) {
         double dot = x * candidate.method_10148() + y * candidate.method_10164() + z * candidate.method_10165();
         if (dot > largestDot) {
            largestDot = dot;
            direction = candidate;
         }
      }

      return direction;
   }

   public static class_2350[] orderedByNearest(class_243 look) {
      double absX = Math.abs(look.field_1352);
      double absY = Math.abs(look.field_1351);
      double absZ = Math.abs(look.field_1350);
      class_2350 directionX = look.field_1352 > 0.0 ? class_2350.field_11034 : class_2350.field_11039;
      class_2350 directionY = look.field_1351 > 0.0 ? class_2350.field_11036 : class_2350.field_11033;
      class_2350 directionZ = look.field_1350 > 0.0 ? class_2350.field_11035 : class_2350.field_11043;
      if (absX > absZ) {
         if (absY > absX) {
            return new class_2350[]{directionY, directionX, directionZ, directionZ.method_10153(), directionX.method_10153(), directionY.method_10153()};
         } else {
            return absZ > absY
               ? new class_2350[]{directionX, directionZ, directionY, directionY.method_10153(), directionZ.method_10153(), directionX.method_10153()}
               : new class_2350[]{directionX, directionY, directionZ, directionZ.method_10153(), directionY.method_10153(), directionX.method_10153()};
         }
      } else if (absY > absZ) {
         return new class_2350[]{directionY, directionZ, directionX, directionX.method_10153(), directionZ.method_10153(), directionY.method_10153()};
      } else {
         return absX > absY
            ? new class_2350[]{directionZ, directionX, directionY, directionY.method_10153(), directionX.method_10153(), directionZ.method_10153()}
            : new class_2350[]{directionZ, directionY, directionX, directionX.method_10153(), directionY.method_10153(), directionZ.method_10153()};
      }
   }

   public static class_2350 directionFromDelta(int x, int y, int z) {
      if (x == 0) {
         if (y == 0) {
            if (z > 0) {
               return class_2350.field_11035;
            }

            if (z < 0) {
               return class_2350.field_11043;
            }
         } else if (z == 0) {
            if (y > 0) {
               return class_2350.field_11036;
            }

            return class_2350.field_11033;
         }
      } else if (y == 0 && z == 0) {
         if (x > 0) {
            return class_2350.field_11034;
         }

         return class_2350.field_11039;
      }

      return null;
   }

   public static class_2338 findClosestPoint(class_2338 min, class_2338 max, class_2338 point) {
      return new class_2338(
         Math.max(min.method_10263(), Math.min(max.method_10263(), point.method_10263())),
         Math.max(min.method_10264(), Math.min(max.method_10264(), point.method_10264())),
         Math.max(min.method_10260(), Math.min(max.method_10260(), point.method_10260()))
      );
   }

   public static class_2338 findFurthestPoint(class_2338 min, class_2338 max, class_2338 point) {
      class_2338 furthest = null;
      int furthestDistanceSq = Integer.MIN_VALUE;

      for (int i = 0; i < 8; i++) {
         int x = (i & 1) == 0 ? min.method_10263() : max.method_10263();
         int y = (i & 2) == 0 ? min.method_10264() : max.method_10264();
         int z = (i & 4) == 0 ? min.method_10260() : max.method_10260();
         int dx = x - point.method_10263();
         int dy = y - point.method_10264();
         int dz = z - point.method_10260();
         int distanceSq = dx * dx + dy * dy + dz * dz;
         if (furthest == null || distanceSq > furthestDistanceSq) {
            furthest = new class_2338(x, y, z);
            furthestDistanceSq = distanceSq;
         }
      }

      return furthest;
   }

   static {
      if (MIN_POSITION_LONG != -9223371899415820288L) {
         throw new FaultyImplementationError("BlockPos representation changed!");
      }
   }
}
