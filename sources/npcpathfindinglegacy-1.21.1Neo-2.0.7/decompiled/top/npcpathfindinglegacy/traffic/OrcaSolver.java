package top.npcpathfindinglegacy.traffic;

import java.util.ArrayList;
import java.util.List;

public final class OrcaSolver {
   private OrcaSolver() {
   }

   public static OrcaSolver.Velocity solve(
      OrcaSolver.Agent self, List<OrcaSolver.Agent> neighbors, OrcaSolver.Velocity preferred, double maxSpeed, boolean narrow
   ) {
      OrcaSolver.Velocity current = new OrcaSolver.Velocity(self.vx, self.vz);
      OrcaSolver.Velocity separation = OrcaSolver.Velocity.ZERO;
      List<OrcaSolver.Plane> planes = new ArrayList<>(neighbors.size());
      double speedLimit = maxSpeed;

      for (OrcaSolver.Agent other : neighbors) {
         OrcaSolver.Velocity p = new OrcaSolver.Velocity(other.x - self.x, other.z - self.z);
         double distance = p.length();
         double radius = self.radius + other.radius + 0.03;
         double comfort = radius + (self.comfort + other.comfort) * (narrow ? 0.1 : 0.5);
         if (distance < comfort) {
            OrcaSolver.Velocity away = distance > 1.0E-6 ? p.scale(-1.0 / distance) : new OrcaSolver.Velocity(self.id < other.id ? -1.0 : 1.0, 0.0);
            double strength = Math.min(1.0, (comfort - distance) / Math.max(0.1, comfort - radius));
            separation = separation.add(away.scale(strength * strength * maxSpeed * 0.65));
            if (preferred.dot(p) > 0.0 && distance < radius + (comfort - radius) * 0.3) {
               speedLimit = Math.min(speedLimit, maxSpeed * Math.max(0.0, (distance - radius) / Math.max(0.1, (comfort - radius) * 0.3)));
            }
         }

         OrcaSolver.Velocity relative = current.subtract(new OrcaSolver.Velocity(other.vx, other.vz));
         OrcaSolver.Velocity correction;
         OrcaSolver.Velocity normal;
         if (distance > radius) {
            double horizon = 12.0;
            OrcaSolver.Velocity w = relative.subtract(p.scale(1.0 / horizon));
            double dot = w.dot(p);
            double w2 = w.dot(w);
            if (dot < 0.0 && dot * dot > radius * radius * w2) {
               double length = w.length();
               normal = w.scale(1.0 / Math.max(1.0E-9, length));
               correction = normal.scale(radius / horizon - length);
            } else {
               double leg = Math.sqrt(Math.max(0.0, distance * distance - radius * radius));
               double cross = p.x * w.z - p.z * w.x;
               OrcaSolver.Velocity tangent = cross > 0.0
                  ? new OrcaSolver.Velocity(p.x * leg - p.z * radius, p.x * radius + p.z * leg)
                  : new OrcaSolver.Velocity(-p.x * leg - p.z * radius, p.x * radius - p.z * leg);
               tangent = tangent.scale(1.0 / (distance * distance));
               normal = new OrcaSolver.Velocity(-tangent.z, tangent.x);
               correction = tangent.scale(relative.dot(tangent)).subtract(relative);
            }
         } else {
            OrcaSolver.Velocity w = relative.subtract(p);
            double length = w.length();
            normal = length > 1.0E-9 ? w.scale(1.0 / length) : new OrcaSolver.Velocity(self.id < other.id ? -1.0 : 1.0, 0.0);
            correction = normal.scale(radius - length);
         }

         OrcaSolver.Velocity point = current.add(correction.scale(other.reciprocal ? 0.5 : 1.0));
         planes.add(new OrcaSolver.Plane(normal, normal.dot(point)));
      }

      OrcaSolver.Velocity desired = preferred.add(separation).limit(speedLimit);
      if (!neighbors.isEmpty() && !narrow) {
         desired = desired.add(new OrcaSolver.Velocity(preferred.z, -preferred.x).scale(0.06)).limit(speedLimit);
      }

      OrcaSolver.Velocity result = desired;

      for (int i = 0; i < planes.size(); i++) {
         OrcaSolver.Plane plane = planes.get(i);
         if (!(plane.normal.dot(result) >= plane.offset - 1.0E-8)) {
            if (plane.offset > speedLimit) {
               return OrcaSolver.Velocity.ZERO;
            }

            OrcaSolver.Velocity base = plane.normal.scale(plane.offset);
            OrcaSolver.Velocity tangent = new OrcaSolver.Velocity(-plane.normal.z, plane.normal.x);
            double extent = Math.sqrt(Math.max(0.0, speedLimit * speedLimit - plane.offset * plane.offset));
            double low = -extent;
            double high = extent;

            for (int j = 0; j < i; j++) {
               OrcaSolver.Plane previous = planes.get(j);
               double slope = previous.normal.dot(tangent);
               double required = previous.offset - previous.normal.dot(base);
               if (Math.abs(slope) < 1.0E-8) {
                  if (required > 1.0E-8) {
                     return OrcaSolver.Velocity.ZERO;
                  }
               } else if (slope > 0.0) {
                  low = Math.max(low, required / slope);
               } else {
                  high = Math.min(high, required / slope);
               }

               if (low > high + 1.0E-8) {
                  return OrcaSolver.Velocity.ZERO;
               }
            }

            double t = Math.max(low, Math.min(high, desired.subtract(base).dot(tangent)));
            result = base.add(tangent.scale(t));
         }
      }

      return result;
   }

   public record Agent(long id, double x, double z, double vx, double vz, double radius, double comfort, boolean reciprocal) {
   }

   private record Plane(OrcaSolver.Velocity normal, double offset) {
   }

   public record Velocity(double x, double z) {
      public static final OrcaSolver.Velocity ZERO = new OrcaSolver.Velocity(0.0, 0.0);

      public OrcaSolver.Velocity add(OrcaSolver.Velocity b) {
         return new OrcaSolver.Velocity(this.x + b.x, this.z + b.z);
      }

      public OrcaSolver.Velocity subtract(OrcaSolver.Velocity b) {
         return new OrcaSolver.Velocity(this.x - b.x, this.z - b.z);
      }

      public OrcaSolver.Velocity scale(double s) {
         return new OrcaSolver.Velocity(this.x * s, this.z * s);
      }

      public double dot(OrcaSolver.Velocity b) {
         return this.x * b.x + this.z * b.z;
      }

      public double length() {
         return Math.hypot(this.x, this.z);
      }

      public OrcaSolver.Velocity limit(double max) {
         double n = this.length();
         return n > max ? this.scale(max / n) : this;
      }
   }
}
