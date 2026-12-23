package net.mehvahdjukaar.supplementaries.common.block.cannon;

import com.mojang.datafixers.util.Pair;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public record BallisticTrajectory(Vec2 pointHit, float pitch, double finalTime, boolean miss, float gravity, float drag, float v0x, float v0y) {
   @Nullable
   public static BallisticTrajectory findBest(Vec2 targetPoint, float gravity, float drag, float initialPow, ShootingMode mode, float minPitch, float maxPitch) {
      if (initialPow == 0.0F) {
         return null;
      }

      double targetAngle = Math.atan2(-targetPoint.y, targetPoint.x);
      if (gravity != 0.0F && mode != ShootingMode.STRAIGHT) {
         float distanceTolerance = 0.001F;
         float straightUp = (float) (-Math.PI / 2);
         BallisticTrajectory furthestTrajectory = findBestTrajectoryGoldenSection(
            targetPoint.scale(1000.0F), gravity, drag, initialPow, 0.001F, distanceTolerance, straightUp, (float)targetAngle - 0.01F
         );
         float peakAngle = furthestTrajectory.pitch();
         BallisticTrajectory solution;
         if (mode == ShootingMode.DOWN) {
            float lowStart = Math.max(peakAngle, minPitch);
            float lowEnd = Math.min((float)targetAngle, maxPitch);
            solution = findBestTrajectoryGoldenSection(targetPoint, gravity, drag, initialPow, 1.0E-4F, distanceTolerance, lowStart, lowEnd);
         } else {
            float highStart = Math.max(straightUp, minPitch);
            float highEnd = Math.min(peakAngle, maxPitch);
            solution = findBestTrajectoryGoldenSection(targetPoint, gravity, drag, initialPow, 1.0E-4F, distanceTolerance, highStart, highEnd);
         }

         return solution;
      } else {
         float v0x = Mth.cos((float)targetAngle) * initialPow;
         float v0y = Mth.sin(-((float)targetAngle)) * initialPow;
         if (drag != 0.0F && drag != 1.0F && mode != ShootingMode.STRAIGHT) {
            float finalDist = targetPoint.length();
            double ld = Math.log(drag);
            double arg = 1.0 + finalDist * ld / initialPow;
            boolean miss = false;
            double t;
            if (arg < 0.0) {
               miss = true;
               t = Math.log(0.4 / initialPow) / Math.log(drag);
            } else {
               t = Math.log(arg) / ld;
            }

            float arcx = (float)arcX(t, gravity, drag, v0x);
            float arcy = (float)arcY(t, gravity, drag, v0y);
            Vec2 pointHit = new Vec2(arcx, arcy);
            return new BallisticTrajectory(pointHit, (float)targetAngle, t, miss, gravity, drag, v0x, v0y);
         } else {
            return new BallisticTrajectory(targetPoint, (float)targetAngle, 6.0, true, gravity, 1.0F, v0x, v0y);
         }
      }
   }

   private static BallisticTrajectory findBestTrajectoryBruteForce(float step, Vec2 targetPoint, float gravity, float drag, float initialPow) {
      boolean exitEarly = true;
      float stopDistance = 0.01F;
      float targetSlope = targetPoint.y / targetPoint.x;
      float start = (float)(180.0F / (float)Math.PI * Mth.atan2(targetPoint.y, targetPoint.x)) + 0.01F;
      float end = 90.0F;
      Vec2 bestPoint = new Vec2(0.0F, 0.0F);
      float bestAngle = start;
      double bestPointTime = 0.0;
      float bestV0x = 0.0F;
      float bestV0y = 0.0F;
      boolean miss = true;
      float angle = start;

      while (angle < end) {
         float rad = angle * (float) (Math.PI / 180.0);
         float v0x = Mth.cos(rad) * initialPow;
         float v0y = Mth.sin(rad) * initialPow;
         Pair<Vec2, Double> r = findLineIntersection(targetSlope, gravity, drag, v0x, v0y, stopDistance);
         if (r != null) {
            Vec2 landPoint = (Vec2)r.getFirst();
            float landDist = targetPoint.distanceToSqr(landPoint);
            float lastBestDist = targetPoint.distanceToSqr(bestPoint);
            if (landDist < lastBestDist) {
               bestPoint = landPoint;
               bestAngle = rad;
               bestPointTime = (Double)r.getSecond();
               bestV0x = v0x;
               bestV0y = v0y;
               if (landDist < stopDistance) {
                  miss = false;
                  bestPoint = targetPoint;
                  if (exitEarly) {
                     break;
                  }
               }
            }
         } else {
            Supplementaries.error();
         }

         angle += step;
      }

      return new BallisticTrajectory(bestPoint, bestAngle, bestPointTime, miss, gravity, drag, bestV0x, bestV0y);
   }

   private static BallisticTrajectory findBestTrajectorySecant(
      Vec2 targetPoint, float gravity, float drag, float initialPow, float tolerance, int maxIterations
   ) {
      float targetSlope = targetPoint.y / targetPoint.x;
      float startAngle = (float)Math.atan2(targetPoint.y, targetPoint.x) + 0.01F;
      float endAngle = (float) (Math.PI / 2);
      float angle1 = startAngle;
      float angle2 = endAngle;
      Vec2 bestPoint = new Vec2(0.0F, 0.0F);
      float bestAngle = startAngle;
      double bestPointTime = 0.0;
      float bestV0x = 0.0F;
      float bestV0y = 0.0F;
      boolean miss = true;
      float bestDistance = Float.MAX_VALUE;

      for (int i = 0; i < maxIterations; i++) {
         float v0x1 = (float)(Math.cos(angle1) * initialPow);
         float v0y1 = (float)(Math.sin(angle1) * initialPow);
         float v0x2 = (float)(Math.cos(angle2) * initialPow);
         float v0y2 = (float)(Math.sin(angle2) * initialPow);
         Pair<Vec2, Double> r1 = findLineIntersection(targetSlope, gravity, drag, v0x1, v0y1, tolerance);
         Pair<Vec2, Double> r2 = findLineIntersection(targetSlope, gravity, drag, v0x2, v0y2, tolerance);
         float distance1 = r1 != null ? targetPoint.distanceToSqr((Vec2)r1.getFirst()) : Float.MAX_VALUE;
         float distance2 = r2 != null ? targetPoint.distanceToSqr((Vec2)r2.getFirst()) : Float.MAX_VALUE;
         float distToTarget;
         if (distance1 < distance2) {
            bestPoint = (Vec2)r1.getFirst();
            bestAngle = angle1;
            bestPointTime = (Double)r1.getSecond();
            bestV0x = v0x1;
            bestV0y = v0y1;
            angle2 = angle1;
            angle1 -= tolerance;
            distToTarget = distance1;
         } else {
            bestPoint = (Vec2)r2.getFirst();
            bestAngle = angle2;
            bestPointTime = (Double)r2.getSecond();
            bestV0x = v0x2;
            bestV0y = v0y2;
            angle1 = angle2;
            angle2 += tolerance;
            distToTarget = distance2;
         }

         float distanceIncrease = Math.abs(distance1 - distance2);
         if (distanceIncrease < tolerance) {
            break;
         }

         if (distToTarget < tolerance) {
            miss = false;
            bestPoint = targetPoint;
            break;
         }
      }

      return new BallisticTrajectory(bestPoint, bestAngle, bestPointTime, miss, gravity, drag, bestV0x, bestV0y);
   }

   private static BallisticTrajectory findBestTrajectoryGoldenSection(
      Vec2 targetPoint, float gravity, float drag, float initialPow, float angleTolerance, float targetTolerance, float start, float end
   ) {
      float targetSlope;
      if (Math.abs(targetPoint.x) < 1.0E-8) {
         targetSlope = targetPoint.y > 0.0F ? Float.POSITIVE_INFINITY : Float.NEGATIVE_INFINITY;
      } else {
         targetSlope = targetPoint.y / targetPoint.x;
      }

      float goldenRatio = MthUtils.PHI - 1.0F;
      Vec2 bestPoint = new Vec2(0.0F, 0.0F);
      float bestAngle = start;
      double bestPointTime = 0.0;
      float bestV0x = 0.0F;
      float bestV0y = 0.0F;
      boolean miss = true;
      float startAngle = start;
      float endAngle = end;
      float midAngle1 = startAngle + goldenRatio * (endAngle - startAngle);
      float midAngle2 = endAngle - goldenRatio * (endAngle - startAngle);
      int iterNumber = 0;

      while (Math.abs(endAngle - startAngle) > angleTolerance) {
         iterNumber++;
         float v0x1 = (float)(Math.cos(midAngle1) * initialPow);
         float v0y1 = (float)(Math.sin(-midAngle1) * initialPow);
         float v0x2 = (float)(Math.cos(midAngle2) * initialPow);
         float v0y2 = (float)(Math.sin(-midAngle2) * initialPow);
         Pair<Vec2, Double> r1 = findLineIntersection(targetSlope, gravity, drag, v0x1, v0y1, targetTolerance);
         Pair<Vec2, Double> r2 = findLineIntersection(targetSlope, gravity, drag, v0x2, v0y2, targetTolerance);
         float distance1 = r1 != null ? targetPoint.distanceToSqr((Vec2)r1.getFirst()) : Float.MAX_VALUE;
         float distance2 = r2 != null ? targetPoint.distanceToSqr((Vec2)r2.getFirst()) : Float.MAX_VALUE;
         if (midAngle1 < midAngle2) {
            Supplementaries.error();
         }

         float lastBestDist = targetPoint.distanceToSqr(bestPoint);
         if (distance1 < distance2) {
            if (r1 == null) {
               break;
            }

            bestPoint = (Vec2)r1.getFirst();
            bestAngle = midAngle1;
            bestPointTime = (Double)r1.getSecond();
            bestV0x = v0x1;
            bestV0y = v0y1;
            if (distance1 > lastBestDist && iterNumber != 1) {
               Supplementaries.error();
            }

            startAngle = midAngle2;
            midAngle2 = midAngle1;
            midAngle1 = startAngle + goldenRatio * (endAngle - startAngle);
         } else {
            if (r2 == null) {
               break;
            }

            bestPoint = (Vec2)r2.getFirst();
            bestAngle = midAngle2;
            bestPointTime = (Double)r2.getSecond();
            bestV0x = v0x2;
            bestV0y = v0y2;
            if (distance2 > lastBestDist && iterNumber != 1) {
               Supplementaries.error();
            }

            endAngle = midAngle1;
            midAngle1 = midAngle2;
            midAngle2 = endAngle - goldenRatio * (endAngle - startAngle);
         }

         if (endAngle < startAngle) {
            Supplementaries.error();
         }

         if (lastBestDist < targetTolerance * 10.0F) {
            bestPoint = targetPoint;
            miss = false;
            break;
         }
      }

      return new BallisticTrajectory(bestPoint, bestAngle, bestPointTime, miss, gravity, drag, bestV0x, bestV0y);
   }

   private static Pair<Vec2, Double> findLineIntersection(float m, float g, float d, float V0x, float V0y, float precision) {
      return findLineIntersectionBisection(m, g, d, V0x, V0y, precision);
   }

   private static Pair<Vec2, Double> findLineIntersectionSecant(float m, float g, float d, float V0x, float V0y) {
      float slopeAt0 = V0y / V0x;
      if (slopeAt0 < m) {
         return null;
      }

      float tolerance = 0.01F;
      int maxIterations = 20;
      double t1 = 20.0;
      double t2 = 50000.0;
      double x1 = arcX(t1, g, d, V0x);
      double x2 = arcX(t2, g, d, V0x);
      double y1 = arcY(t1, g, d, V0y);
      double y2 = arcY(t2, g, d, V0y);
      double xNew = 0.0;
      double yNew = 0.0;
      double tNew = 0.0;

      for (int iter = 0; iter < maxIterations && t1 != t2; iter++) {
         tNew = t2 - (y2 - m * x2) * (t2 - t1) / (y2 - y1 - m * (x2 - x1));
         if (!Double.isFinite(tNew)) {
            break;
         }

         xNew = arcX(tNew, g, d, V0x);
         yNew = arcY(tNew, g, d, V0y);
         double error = yNew - m * xNew;
         if (Math.abs(error) < tolerance) {
            break;
         }

         t1 = t2;
         t2 = tNew;
         x1 = x2;
         x2 = xNew;
         y1 = y2;
         y2 = yNew;
      }

      if (tNew < 0.0) {
         boolean var29 = false;
      }

      return Pair.of(new Vec2((float)xNew, (float)yNew), tNew);
   }

   private static Pair<Vec2, Double> findLineIntersectionBisection(float m, float g, float d, float V0x, float V0y, float precision) {
      float slopeAt0 = V0y / V0x;
      if (slopeAt0 < m) {
         Supplementaries.error();
         return null;
      }

      double low = 0.0;
      double high = 1000.0;
      int iter = 0;
      int maxIter = 50;

      while (iter++ < maxIter) {
         double midTime = (low + high) / 2.0;
         double yNew = arcY(midTime, g, d, V0y);
         double xNew = arcX(midTime, g, d, V0x);
         double yLine = m * xNew;
         if (Math.abs(yNew - yLine) < precision) {
            return Pair.of(new Vec2((float)xNew, (float)yNew), midTime);
         }

         if (yNew > yLine) {
            low = midTime;
         } else {
            high = midTime;
         }
      }

      Supplementaries.error();
      return null;
   }

   private static void projectileEquation() {
   }

   public static double arcY(double t, float g, float d, float V0y) {
      if (d == 1.0F) {
         return (V0y + 0.5 * g) * t - 0.5 * g * t * t;
      }

      float k = g / (d - 1.0F);
      double inLog = 1.0 / Math.log(d);
      return (V0y - k) * inLog * (Math.pow(d, t) - 1.0) + k * t;
   }

   public static double arcX(double t, float g, float d, float V0x) {
      if (d == 1.0F) {
         return V0x * t;
      }

      double inLog = 1.0 / Math.log(d);
      return V0x * inLog * (Math.pow(d, t) - 1.0);
   }

   public double getX(double t) {
      return arcX(t, this.gravity, this.drag, this.v0x);
   }

   public double getY(double t) {
      return arcY(t, this.gravity, this.drag, this.v0y);
   }

   public BlockPos getHitPos(Vec3 cannonPos, float yaw) {
      float offsetDown = -0.0625F;
      return BlockPos.containing(this.getHitLocation(cannonPos, yaw).add(0.0, offsetDown, 0.0));
   }

   public Vec3 getHitLocation(Vec3 origin, float yaw) {
      return origin.add(CannonUtils.point2dToVec3(this.pointHit, yaw));
   }
}
