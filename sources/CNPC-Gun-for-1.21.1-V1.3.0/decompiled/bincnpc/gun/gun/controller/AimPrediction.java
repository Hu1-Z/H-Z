package bincnpc.gun.gun.controller;

import java.util.UUID;

public final class AimPrediction {
   private UUID target;
   private long tick = Long.MIN_VALUE;
   private double x;
   private double y;
   private double z;
   private double vx;
   private double vy;
   private double vz;

   public void clear() {
      this.target = null;
      this.tick = Long.MIN_VALUE;
      this.vx = this.vy = this.vz = 0.0;
   }

   public void sample(UUID id, long now, double x, double y, double z) {
      if (id == null || !Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
         this.clear();
      } else if (!id.equals(this.target) || now != this.tick) {
         double dx = x - this.x;
         double dy = y - this.y;
         double dz = z - this.z;
         boolean continuous = id.equals(this.target) && now - this.tick == 1L && dx * dx + dy * dy + dz * dz <= 256.0;
         this.vx = continuous ? dx : 0.0;
         this.vy = continuous ? dy : 0.0;
         this.vz = continuous ? dz : 0.0;
         this.target = id;
         this.tick = now;
         this.x = x;
         this.y = y;
         this.z = z;
      }
   }

   public double vx() {
      return this.vx;
   }

   public double vy() {
      return this.vy;
   }

   public double vz() {
      return this.vz;
   }

   public double time(UUID id, long now, double dx, double dy, double dz, double speed) {
      if (id.equals(this.target) && now == this.tick && Double.isFinite(speed) && !(speed <= 0.0)) {
         double a = this.vx * this.vx + this.vy * this.vy + this.vz * this.vz - speed * speed;
         double b = 2.0 * (dx * this.vx + dy * this.vy + dz * this.vz);
         double c = dx * dx + dy * dy + dz * dz;
         if (Double.isFinite(a) && Double.isFinite(b) && Double.isFinite(c) && !(c < 1.0E-10)) {
            double time;
            if (Math.abs(a) < 1.0E-9) {
               time = b < -1.0E-9 ? -c / b : 0.0;
            } else {
               double discriminant = b * b - 4.0 * a * c;
               if (discriminant < 0.0) {
                  return 0.0;
               }

               double q = -0.5 * (b + Math.copySign(Math.sqrt(discriminant), b));
               double first = q / a;
               double second = q == 0.0 ? 0.0 : c / q;
               time = Math.min(first > 0.0 ? first : Double.POSITIVE_INFINITY, second > 0.0 ? second : Double.POSITIVE_INFINITY);
            }

            return Double.isFinite(time) && time > 0.0 ? Math.min(100.0, time) : 0.0;
         } else {
            return 0.0;
         }
      } else {
         return 0.0;
      }
   }
}
