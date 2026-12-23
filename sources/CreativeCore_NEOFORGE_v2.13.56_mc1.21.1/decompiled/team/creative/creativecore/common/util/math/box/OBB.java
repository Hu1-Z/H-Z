package team.creative.creativecore.common.util.math.box;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.AABB;
import org.joml.Vector2d;
import team.creative.creativecore.common.util.math.Maths;
import team.creative.creativecore.common.util.math.base.Axis;
import team.creative.creativecore.common.util.math.base.Facing;
import team.creative.creativecore.common.util.math.origin.IVecOrigin;
import team.creative.creativecore.common.util.math.utils.BooleanUtils;
import team.creative.creativecore.common.util.math.vec.Vec2d;
import team.creative.creativecore.common.util.math.vec.Vec3d;
import team.creative.creativecore.common.util.math.vec.VectorUtils;

public class OBB extends ABB {
   public IVecOrigin origin;

   private static boolean isPointBetween(Vec2d start, Vec2d end, Vec2d between) {
      return Math.abs((end.x - start.x) * (between.y - start.y) - (end.y - start.y) * (between.x - start.x)) < 5.0E-4F;
   }

   public static Vec2d[] cut(Vec2d[] coords, OBB.DoubleBoundsChecker[] planes) {
      for (int i = 0; i < planes.length; i++) {
         coords = cut(coords, planes[i]);
         if (coords == null || coords.length < 3) {
            return null;
         }
      }

      return coords;
   }

   public static Vec2d[] cut(Vec2d[] coords, OBB.DoubleBoundsChecker predicate) {
      boolean allTheSame = true;
      Boolean allValue = null;
      Boolean[] cutted = new Boolean[coords.length];

      for (int i = 0; i < cutted.length; i++) {
         cutted[i] = predicate.test(coords[i]);
         if (allTheSame) {
            if (i == 0) {
               allValue = cutted[i];
            } else if (allValue == null) {
               allValue = cutted[i];
            } else if (allValue != cutted[i] && cutted[i] != null) {
               allTheSame = false;
            }
         }
      }

      if (!allTheSame) {
         List<Vec2d> right = new ArrayList<>();
         Boolean beforeCutted = cutted[cutted.length - 1];
         Vec2d beforeVec = coords[coords.length - 1];

         for (int i = 0; i < coords.length; i++) {
            Vec2d vec = coords[i];
            if (BooleanUtils.isTrue(cutted[i])) {
               if (BooleanUtils.isFalse(beforeCutted)) {
                  Vec2d intersection = predicate.intersect(vec, beforeVec);
                  if (intersection != null) {
                     right.add(intersection);
                  }
               }

               right.add(vec.copy());
            } else if (BooleanUtils.isFalse(cutted[i])) {
               if (BooleanUtils.isTrue(beforeCutted)) {
                  Vec2d intersection = predicate.intersect(vec, beforeVec);
                  if (intersection != null) {
                     right.add(intersection);
                  }
               }
            } else {
               right.add(vec.copy());
            }

            beforeCutted = cutted[i];
            beforeVec = vec;
         }

         if (isPointBetween(right.get(right.size() - 2), right.get(0), right.get(right.size() - 1))) {
            right.remove(right.size() - 1);
         }

         if (right.size() >= 3 && isPointBetween(right.get(right.size() - 1), right.get(1), right.get(0))) {
            right.remove(0);
         }

         return right.size() < 3 ? null : right.toArray(new Vec2d[0]);
      } else if (allValue == null) {
         return null;
      } else {
         return allValue ? coords : null;
      }
   }

   private static int getCornerOffset(double value, double min, double max) {
      if (value <= min) {
         return -1;
      } else {
         return value >= max ? 1 : 0;
      }
   }

   public static double calculateDistanceFromPlane(
      boolean positive, double closestValue, Vec2d vec, double firstAxisValue, double secondAxisValue, double outerCornerAxis
   ) {
      double valueAxis = outerCornerAxis + (firstAxisValue - outerCornerAxis) * vec.x + (secondAxisValue - outerCornerAxis) * vec.y;
      return positive ? valueAxis - closestValue : closestValue - valueAxis;
   }

   public OBB(ABB bb, IVecOrigin origin) {
      super(bb);
      this.origin = origin;
   }

   public OBB(AABB bb, IVecOrigin origin) {
      super(bb);
      this.origin = origin;
   }

   public OBB copy() {
      return new OBB(this, this.origin);
   }

   @Override
   public boolean intersectsPrecise(AABB bb) {
      return false;
   }

   public double calculateDistanceRotated(AABB other, Axis axis, double offset) {
      boolean positive = offset > 0.0;
      Facing facing = Facing.get(axis, !positive);
      double closestValue = this.get(other, facing.opposite());
      Axis one = axis.one();
      Axis two = axis.two();
      double minOne = min(other, one);
      double minTwo = min(other, two);
      double maxOne = max(other, one);
      double maxTwo = max(other, two);
      Vec3d[] corners = this.getOuterCorner(facing, this.origin.pose(), minOne, minTwo, maxOne, maxTwo);
      Vec3d outerCorner = corners[0];
      double outerCornerOne = outerCorner.get(one);
      double outerCornerTwo = outerCorner.get(two);
      double outerCornerAxis = outerCorner.get(axis);
      int outerCornerOffsetOne = getCornerOffset(outerCornerOne, minOne, maxOne);
      int outerCornerOffsetTwo = getCornerOffset(outerCornerTwo, minTwo, maxTwo);
      if (outerCornerOffsetOne == 0 && outerCornerOffsetTwo == 0) {
         return positive ? outerCornerAxis - closestValue : closestValue - outerCornerAxis;
      }

      Vector2d[] directions = new Vector2d[3];
      double minDistance = Double.MAX_VALUE;
      Vec2d[] vectors = new Vec2d[]{
         new Vec2d(minOne - outerCornerOne, minTwo - outerCornerTwo),
         new Vec2d(maxOne - outerCornerOne, minTwo - outerCornerTwo),
         new Vec2d(maxOne - outerCornerOne, maxTwo - outerCornerTwo),
         new Vec2d(minOne - outerCornerOne, maxTwo - outerCornerTwo)
      };
      Vec2d[] vectorsRelative = new Vec2d[]{new Vec2d(), new Vec2d(), new Vec2d(), new Vec2d()};
      directions[0] = new Vector2d(corners[1].get(one) - outerCornerOne, corners[1].get(two) - outerCornerTwo);
      directions[1] = new Vector2d(corners[2].get(one) - outerCornerOne, corners[2].get(two) - outerCornerTwo);
      directions[2] = new Vector2d(corners[3].get(one) - outerCornerOne, corners[3].get(two) - outerCornerTwo);

      label104:
      for (int i = 0; i < 3; i++) {
         int indexFirst = i;
         int indexSecond = i == 2 ? 0 : i + 1;
         Vector2d first = directions[indexFirst];
         Vector2d second = directions[indexSecond];
         if (first.x == 0.0 || second.y == 0.0) {
            int temp = indexFirst;
            indexFirst = indexSecond;
            indexSecond = temp;
            first = directions[indexFirst];
            second = directions[indexSecond];
         }

         double firstAxisValue = corners[indexFirst + 1].get(axis);
         double secondAxisValue = corners[indexSecond + 1].get(axis);
         boolean allInside = true;

         for (int j = 0; j < 4; j++) {
            Vec2d vector = vectors[j];
            double t = (vector.x * second.y - vector.y * second.x) / (first.x * second.y - first.y * second.x);
            if (Double.isNaN(t) || Double.isInfinite(t)) {
               continue label104;
            }

            double s = (vector.y - t * first.y) / second.y;
            if (Double.isNaN(s) || Double.isInfinite(s)) {
               continue label104;
            }

            if (t <= 0.0 || t >= 1.0 || s <= 0.0 || s >= 1.0) {
               allInside = false;
            }

            vectorsRelative[j].set(t, s);
         }

         if (allInside) {
            for (int j = 0; j < vectorsRelative.length; j++) {
               double distance = calculateDistanceFromPlane(positive, closestValue, vectorsRelative[j], firstAxisValue, secondAxisValue, outerCornerAxis);
               minDistance = Math.min(distance, minDistance);
            }
         } else {
            Vec2d[] points = cut(vectorsRelative, OBB.DoubleBoundsChecker.STANDARD_BOUNDS);
            if (points != null) {
               for (int j = 0; j < points.length; j++) {
                  double distance = calculateDistanceFromPlane(positive, closestValue, points[j], firstAxisValue, secondAxisValue, outerCornerAxis);
                  minDistance = Math.min(distance, minDistance);
               }
            }
         }
      }

      return minDistance == Double.MAX_VALUE ? -1.0 : minDistance;
   }

   @Override
   public double calculateAxisOffset(Axis axis, Axis one, Axis two, AABB other, double offset) {
      if (offset == 0.0) {
         return offset;
      } else if (Math.abs(offset) < 1.0E-7) {
         return 0.0;
      } else {
         double distance = this.calculateDistanceRotated(other, axis, offset);
         if (distance < 0.0 && !Maths.equals(distance, 0.0)) {
            return offset;
         } else if (offset > 0.0) {
            return distance < offset ? distance : offset;
         } else if (offset < 0.0) {
            return -distance > offset ? -distance : offset;
         } else {
            return offset;
         }
      }
   }

   @Override
   public String toString() {
      return "OBB[" + this.minX + ", " + this.minY + ", " + this.minZ + "] -> [" + this.maxX + ", " + this.maxY + ", " + this.maxZ + "]";
   }

   public interface DoubleBoundsChecker {
      OBB.DoubleBoundsChecker ZERO_X = new OBB.DoubleBoundsChecker() {
         @Override
         public Boolean test(Vec2d value) {
            return VectorUtils.equals(value.x, 0.0) ? null : value.x > 0.0;
         }

         @Override
         public Vec2d intersect(Vec2d start, Vec2d end) {
            double directionX = end.x - start.x;
            double directionY = end.y - start.y;
            return new Vec2d(0.0, start.y + directionY * (0.0 - start.x) / directionX);
         }
      };
      OBB.DoubleBoundsChecker ONE_X = new OBB.DoubleBoundsChecker() {
         @Override
         public Boolean test(Vec2d value) {
            return VectorUtils.equals(value.x, 1.0) ? null : value.x < 1.0;
         }

         @Override
         public Vec2d intersect(Vec2d start, Vec2d end) {
            double directionX = end.x - start.x;
            double directionY = end.y - start.y;
            return new Vec2d(1.0, start.y + directionY * (1.0 - start.x) / directionX);
         }
      };
      OBB.DoubleBoundsChecker ZERO_Y = new OBB.DoubleBoundsChecker() {
         @Override
         public Boolean test(Vec2d value) {
            return VectorUtils.equals(value.y, 0.0) ? null : value.y > 0.0;
         }

         @Override
         public Vec2d intersect(Vec2d start, Vec2d end) {
            double directionX = end.x - start.x;
            double directionY = end.y - start.y;
            return new Vec2d(start.x + directionX * (0.0 - start.y) / directionY, 0.0);
         }
      };
      OBB.DoubleBoundsChecker ONE_Y = new OBB.DoubleBoundsChecker() {
         @Override
         public Boolean test(Vec2d value) {
            return VectorUtils.equals(value.y, 1.0) ? null : value.y < 1.0;
         }

         @Override
         public Vec2d intersect(Vec2d start, Vec2d end) {
            double directionX = end.x - start.x;
            double directionY = end.y - start.y;
            return new Vec2d(start.x + directionX * (1.0 - start.y) / directionY, 1.0);
         }
      };
      OBB.DoubleBoundsChecker[] STANDARD_BOUNDS = new OBB.DoubleBoundsChecker[]{ZERO_X, ZERO_Y, ONE_X, ONE_Y};

      Boolean test(Vec2d var1);

      Vec2d intersect(Vec2d var1, Vec2d var2);
   }
}
