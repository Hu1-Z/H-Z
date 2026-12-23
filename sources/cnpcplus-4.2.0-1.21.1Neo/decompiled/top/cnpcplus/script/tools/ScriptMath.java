package top.cnpcplus.script.tools;

public final class ScriptMath {
   public Position position(double x, double y, double z) {
      return new Position(x, y, z);
   }

   public ScriptMath.BlockPosition blockPosition(int x, int y, int z) {
      return new ScriptMath.BlockPosition(x, y, z);
   }

   public ScriptMath.Ray ray(Position start, Position direction) {
      return new ScriptMath.Ray(start, direction);
   }

   public ScriptMath.Box box(Position a, Position b) {
      return new ScriptMath.Box(
         new Position(Math.min(a.x(), b.x()), Math.min(a.y(), b.y()), Math.min(a.z(), b.z())),
         new Position(Math.max(a.x(), b.x()), Math.max(a.y(), b.y()), Math.max(a.z(), b.z()))
      );
   }

   public ScriptMath.LineSegment segment(Position start, Position end) {
      return new ScriptMath.LineSegment(start, end);
   }

   public ScriptMath.Sphere sphere(Position center, double radius) {
      if (Double.isFinite(radius) && !(radius < 0.0)) {
         return new ScriptMath.Sphere(center, radius);
      } else {
         throw new IllegalArgumentException("radius must be finite and nonnegative");
      }
   }

   public double clamp(double value, double min, double max) {
      if (min > max) {
         throw new IllegalArgumentException("min must be <= max");
      } else {
         return Math.max(min, Math.min(max, value));
      }
   }

   public double lerp(double start, double end, double amount) {
      return start + (end - start) * amount;
   }

   public double inverseLerp(double start, double end, double value) {
      return start == end ? 0.0 : (value - start) / (end - start);
   }

   public double mapRange(double value, double inMin, double inMax, double outMin, double outMax) {
      return this.lerp(outMin, outMax, this.inverseLerp(inMin, inMax, value));
   }

   public double normalizeDegrees(double angle) {
      double rest = angle % 360.0;
      return rest < 0.0 ? rest + 360.0 : rest + 0.0;
   }

   public double wrapDegrees(double angle) {
      double rest = this.normalizeDegrees(angle);
      return rest >= 180.0 ? rest - 360.0 : rest;
   }

   public double approach(double current, double target, double maxDelta) {
      return current + this.clamp(target - current, -maxDelta, maxDelta);
   }

   public double smoothStep(double edge0, double edge1, double value) {
      double t = this.clamp(this.inverseLerp(edge0, edge1, value), 0.0, 1.0);
      return t * t * (3.0 - 2.0 * t);
   }

   public boolean containsPoint(ScriptMath.Box box, Position point) {
      return this.closestPoint(box, point).equals(point);
   }

   public boolean intersects(ScriptMath.Box first, ScriptMath.Box second) {
      return first.min.x() <= second.max.x()
         && first.max.x() >= second.min.x()
         && first.min.y() <= second.max.y()
         && first.max.y() >= second.min.y()
         && first.min.z() <= second.max.z()
         && first.max.z() >= second.min.z();
   }

   public Position closestPoint(ScriptMath.Box box, Position point) {
      return new Position(
         this.clamp(point.x(), box.min.x(), box.max.x()), this.clamp(point.y(), box.min.y(), box.max.y()), this.clamp(point.z(), box.min.z(), box.max.z())
      );
   }

   public double distanceTo(ScriptMath.Box box, Position point) {
      return this.closestPoint(box, point).distance(point);
   }

   public Position closestPointOnSegment(ScriptMath.LineSegment line, Position point) {
      Position offset = line.end.subtract(line.start);
      return offset.isZero() ? line.start : line.start.add(offset.scale(this.clamp(point.subtract(line.start).dot(offset) / offset.lengthSquared(), 0.0, 1.0)));
   }

   public double distanceToSegment(ScriptMath.LineSegment line, Position point) {
      return this.closestPointOnSegment(line, point).distance(point);
   }

   public boolean containsPoint(ScriptMath.Sphere sphere, Position point) {
      return sphere.center.distanceSquared(point) <= sphere.radius * sphere.radius;
   }

   public boolean intersects(ScriptMath.Sphere first, ScriptMath.Sphere second) {
      double radius = first.radius + second.radius;
      return first.center.distanceSquared(second.center) <= radius * radius;
   }

   public OperationResult<Double> intersectRayAABB(ScriptMath.Ray ray, ScriptMath.Box box) {
      Position direction = ray.direction.normalize();
      if (!direction.isZero() && ray.origin.isFinite()) {
         double[] start = new double[]{ray.origin.x(), ray.origin.y(), ray.origin.z()};
         double[] delta = new double[]{direction.x(), direction.y(), direction.z()};
         double[] min = new double[]{box.min.x(), box.min.y(), box.min.z()};
         double[] max = new double[]{box.max.x(), box.max.y(), box.max.z()};
         double near = 0.0;
         double far = Double.POSITIVE_INFINITY;

         for (int axis = 0; axis < 3; axis++) {
            if (delta[axis] == 0.0) {
               if (start[axis] < min[axis] || start[axis] > max[axis]) {
                  return OperationResult.failure("MATH", "MISS");
               }
            } else {
               double a = (min[axis] - start[axis]) / delta[axis];
               double b = (max[axis] - start[axis]) / delta[axis];
               near = Math.max(near, Math.min(a, b));
               far = Math.min(far, Math.max(a, b));
               if (near > far) {
                  return OperationResult.failure("MATH", "MISS");
               }
            }
         }

         return OperationResult.success(near);
      } else {
         return OperationResult.failure("MATH", "INVALID_RAY");
      }
   }

   public record BlockPosition(int x, int y, int z) {
   }

   public record Box(Position min, Position max) {
   }

   public record LineSegment(Position start, Position end) {
   }

   public record Ray(Position origin, Position direction) {
   }

   public record Sphere(Position center, double radius) {
   }
}
