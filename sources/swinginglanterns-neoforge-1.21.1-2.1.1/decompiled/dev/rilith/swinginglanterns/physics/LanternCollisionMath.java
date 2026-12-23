package dev.rilith.swinginglanterns.physics;

public final class LanternCollisionMath {
   private static final double EPSILON = 1.0E-9;
   private static final int CONVEX_SEARCH_STEPS = 18;

   private LanternCollisionMath() {
   }

   public static boolean capsuleAabb(
      double ax,
      double ay,
      double az,
      double bx,
      double by,
      double bz,
      double radius,
      double minX,
      double minY,
      double minZ,
      double maxX,
      double maxY,
      double maxZ,
      LanternCollisionMath.Contact out
   ) {
      if (out == null) {
         throw new IllegalArgumentException("out must not be null");
      }

      out.clear();
      if (finite3(ax, ay, az)
         && finite3(bx, by, bz)
         && Double.isFinite(radius)
         && finite3(minX, minY, minZ)
         && finite3(maxX, maxY, maxZ)
         && !(radius < 0.0)
         && !(minX > maxX)
         && !(minY > maxY)
         && !(minZ > maxZ)) {
         double dx = bx - ax;
         double dy = by - ay;
         double dz = bz - az;
         double low = 0.0;
         double high = 1.0;

         for (int i = 0; i < 18; i++) {
            double left = (2.0 * low + high) / 3.0;
            double right = (low + 2.0 * high) / 3.0;
            double leftDistance = pointAabbDistanceSq(ax + dx * left, ay + dy * left, az + dz * left, minX, minY, minZ, maxX, maxY, maxZ);
            double rightDistance = pointAabbDistanceSq(ax + dx * right, ay + dy * right, az + dz * right, minX, minY, minZ, maxX, maxY, maxZ);
            if (leftDistance <= rightDistance) {
               high = right;
            } else {
               low = left;
            }
         }

         double t = (low + high) * 0.5;
         double px = ax + dx * t;
         double py = ay + dy * t;
         double pz = az + dz * t;
         double qx = clamp(px, minX, maxX);
         double qy = clamp(py, minY, maxY);
         double qz = clamp(pz, minZ, maxZ);
         double nx = px - qx;
         double ny = py - qy;
         double nz = pz - qz;
         double distanceSq = nx * nx + ny * ny + nz * nz;
         double radiusSq = radius * radius;
         if (distanceSq >= radiusSq) {
            return false;
         }

         double distance = Math.sqrt(distanceSq);
         if (distance > 1.0E-9) {
            double inverseDistance = 1.0 / distance;
            out.normalX = nx * inverseDistance;
            out.normalY = ny * inverseDistance;
            out.normalZ = nz * inverseDistance;
            out.penetration = radius - distance;
         } else {
            setInsideBoxNormal(px, py, pz, radius, minX, minY, minZ, maxX, maxY, maxZ, out);
         }

         out.pointX = qx;
         out.pointY = qy;
         out.pointZ = qz;
         out.firstT = t;
         return out.penetration > 0.0;
      } else {
         return false;
      }
   }

   public static boolean capsuleCapsule(
      double p1x,
      double p1y,
      double p1z,
      double q1x,
      double q1y,
      double q1z,
      double firstRadius,
      double p2x,
      double p2y,
      double p2z,
      double q2x,
      double q2y,
      double q2z,
      double secondRadius,
      LanternCollisionMath.Contact out
   ) {
      if (out == null) {
         throw new IllegalArgumentException("out must not be null");
      }

      out.clear();
      if (finite3(p1x, p1y, p1z)
         && finite3(q1x, q1y, q1z)
         && Double.isFinite(firstRadius)
         && finite3(p2x, p2y, p2z)
         && finite3(q2x, q2y, q2z)
         && Double.isFinite(secondRadius)
         && !(firstRadius < 0.0)
         && !(secondRadius < 0.0)) {
         double d1x = q1x - p1x;
         double d1y = q1y - p1y;
         double d1z = q1z - p1z;
         double d2x = q2x - p2x;
         double d2y = q2y - p2y;
         double d2z = q2z - p2z;
         double rx = p1x - p2x;
         double ry = p1y - p2y;
         double rz = p1z - p2z;
         double a = dot(d1x, d1y, d1z, d1x, d1y, d1z);
         double e = dot(d2x, d2y, d2z, d2x, d2y, d2z);
         double f = dot(d2x, d2y, d2z, rx, ry, rz);
         double s;
         double t;
         if (a <= 1.0E-9 && e <= 1.0E-9) {
            s = 0.0;
            t = 0.0;
         } else if (a <= 1.0E-9) {
            s = 0.0;
            t = clamp(f / e, 0.0, 1.0);
         } else {
            double c = dot(d1x, d1y, d1z, rx, ry, rz);
            if (e <= 1.0E-9) {
               t = 0.0;
               s = clamp(-c / a, 0.0, 1.0);
            } else {
               double b = dot(d1x, d1y, d1z, d2x, d2y, d2z);
               double denominator = a * e - b * b;
               s = Math.abs(denominator) > 1.0E-9 ? clamp((b * f - c * e) / denominator, 0.0, 1.0) : 0.0;
               t = (b * s + f) / e;
               if (t < 0.0) {
                  t = 0.0;
                  s = clamp(-c / a, 0.0, 1.0);
               } else if (t > 1.0) {
                  t = 1.0;
                  s = clamp((b - c) / a, 0.0, 1.0);
               }
            }
         }

         double firstX = p1x + d1x * s;
         double firstY = p1y + d1y * s;
         double firstZ = p1z + d1z * s;
         double secondX = p2x + d2x * t;
         double secondY = p2y + d2y * t;
         double secondZ = p2z + d2z * t;
         double nx = firstX - secondX;
         double ny = firstY - secondY;
         double nz = firstZ - secondZ;
         double distanceSq = nx * nx + ny * ny + nz * nz;
         double combinedRadius = firstRadius + secondRadius;
         if (distanceSq >= combinedRadius * combinedRadius) {
            return false;
         }

         double distance = Math.sqrt(distanceSq);
         if (distance > 1.0E-9) {
            double inverseDistance = 1.0 / distance;
            out.normalX = nx * inverseDistance;
            out.normalY = ny * inverseDistance;
            out.normalZ = nz * inverseDistance;
         } else {
            double basisX = Math.abs(d1x) + Math.abs(d1z) > 1.0E-9 ? -d1z : 1.0;
            double basisY = 0.0;
            double basisZ = Math.abs(d1x) + Math.abs(d1z) > 1.0E-9 ? d1x : 0.0;
            double basisLength = Math.sqrt(basisX * basisX + basisY * basisY + basisZ * basisZ);
            out.normalX = basisX / basisLength;
            out.normalY = basisY;
            out.normalZ = basisZ / basisLength;
         }

         out.penetration = combinedRadius - distance;
         out.pointX = (firstX + secondX) * 0.5;
         out.pointY = (firstY + secondY) * 0.5;
         out.pointZ = (firstZ + secondZ) * 0.5;
         out.firstT = s;
         out.secondT = t;
         return out.penetration > 0.0;
      } else {
         return false;
      }
   }

   public static double pointAabbDistanceSq(double x, double y, double z, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
      double dx = x < minX ? minX - x : Math.max(0.0, x - maxX);
      double dy = y < minY ? minY - y : Math.max(0.0, y - maxY);
      double dz = z < minZ ? minZ - z : Math.max(0.0, z - maxZ);
      return dx * dx + dy * dy + dz * dz;
   }

   private static void setInsideBoxNormal(
      double x,
      double y,
      double z,
      double radius,
      double minX,
      double minY,
      double minZ,
      double maxX,
      double maxY,
      double maxZ,
      LanternCollisionMath.Contact out
   ) {
      double distance = x - minX;
      out.normalX = -1.0;
      out.penetration = radius + distance;
      if (maxX - x < distance) {
         distance = maxX - x;
         out.normalX = 1.0;
         out.normalY = 0.0;
         out.normalZ = 0.0;
         out.penetration = radius + distance;
      }

      if (y - minY < distance) {
         distance = y - minY;
         out.normalX = 0.0;
         out.normalY = -1.0;
         out.normalZ = 0.0;
         out.penetration = radius + distance;
      }

      if (maxY - y < distance) {
         distance = maxY - y;
         out.normalX = 0.0;
         out.normalY = 1.0;
         out.normalZ = 0.0;
         out.penetration = radius + distance;
      }

      if (z - minZ < distance) {
         distance = z - minZ;
         out.normalX = 0.0;
         out.normalY = 0.0;
         out.normalZ = -1.0;
         out.penetration = radius + distance;
      }

      if (maxZ - z < distance) {
         out.normalX = 0.0;
         out.normalY = 0.0;
         out.normalZ = 1.0;
         out.penetration = radius + maxZ - z;
      }
   }

   public static double[] rayCapsule(
      double originX,
      double originY,
      double originZ,
      double directionX,
      double directionY,
      double directionZ,
      double maxDistance,
      double ax,
      double ay,
      double az,
      double bx,
      double by,
      double bz,
      double radius
   ) {
      if (finite3(originX, originY, originZ)
         && finite3(directionX, directionY, directionZ)
         && finite3(ax, ay, az)
         && finite3(bx, by, bz)
         && Double.isFinite(maxDistance)
         && !(maxDistance <= 0.0)
         && radius > 0.0) {
         double abX = bx - ax;
         double abY = by - ay;
         double abZ = bz - az;
         double aoX = ax - originX;
         double aoY = ay - originY;
         double aoZ = az - originZ;
         double dd = dot(directionX, directionY, directionZ, directionX, directionY, directionZ);
         if (!(dd > 0.0)) {
            return null;
         }

         double abAb = dot(abX, abY, abZ, abX, abY, abZ);
         double dAb = dot(directionX, directionY, directionZ, abX, abY, abZ);
         double dAo = dot(directionX, directionY, directionZ, aoX, aoY, aoZ);
         double abAo = dot(abX, abY, abZ, aoX, aoY, aoZ);
         double determinant = dd * abAb - dAb * dAb;
         double segmentS;
         if (!(Math.abs(determinant) < 1.0E-12) && !(abAb < 1.0E-12)) {
            double rayT = (dAo * abAb - abAo * dAb) / determinant;
            segmentS = (dAo * dAb - dd * abAo) / determinant;
         } else {
            segmentS = 0.0;
            double rayT = dAo / dd;
         }

         segmentS = clamp(segmentS, 0.0, 1.0);
         double closestX = ax + abX * segmentS;
         double closestY = ay + abY * segmentS;
         double closestZ = az + abZ * segmentS;
         double var75 = dot(directionX, directionY, directionZ, closestX - originX, closestY - originY, closestZ - originZ) / dd;
         var75 = clamp(var75, 0.0, maxDistance);
         double rayX = originX + directionX * var75;
         double rayY = originY + directionY * var75;
         double rayZ = originZ + directionZ * var75;
         double dx = rayX - closestX;
         double dy = rayY - closestY;
         double dz = rayZ - closestZ;
         return dx * dx + dy * dy + dz * dz > radius * radius ? null : new double[]{var75, segmentS};
      } else {
         return null;
      }
   }

   private static double dot(double ax, double ay, double az, double bx, double by, double bz) {
      return ax * bx + ay * by + az * bz;
   }

   private static double clamp(double value, double min, double max) {
      return value < min ? min : Math.min(value, max);
   }

   private static boolean finite3(double x, double y, double z) {
      return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z);
   }

   public static final class Contact {
      public double normalX;
      public double normalY;
      public double normalZ;
      public double penetration;
      public double pointX;
      public double pointY;
      public double pointZ;
      public double firstT;
      public double secondT;

      public void clear() {
         this.normalX = 0.0;
         this.normalY = 0.0;
         this.normalZ = 0.0;
         this.penetration = 0.0;
         this.pointX = 0.0;
         this.pointY = 0.0;
         this.pointZ = 0.0;
         this.firstT = 0.0;
         this.secondT = 0.0;
      }
   }
}
