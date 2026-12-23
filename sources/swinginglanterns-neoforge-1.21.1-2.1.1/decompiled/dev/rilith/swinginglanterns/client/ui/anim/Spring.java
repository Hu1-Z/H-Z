package dev.rilith.swinginglanterns.client.ui.anim;

public final class Spring {
   public static final float DEFAULT_OMEGA = 30.0F;
   public static final float DEFAULT_ZETA = 1.0F;
   public static final float DEFAULT_EPSILON = 0.01F;
   private final float omega;
   private final float zeta;
   private float epsilon = 0.01F;
   private float value;
   private float velocity;
   private float target;
   private boolean settled = true;

   public Spring() {
      this(30.0F, 1.0F);
   }

   public Spring(float omega, float zeta) {
      if (omega > 0.0F && zeta > 0.0F) {
         this.omega = omega;
         this.zeta = zeta;
      } else {
         throw new IllegalArgumentException("omega and zeta must be positive: " + omega + ", " + zeta);
      }
   }

   public static Spring critical(float omega) {
      return new Spring(omega, 1.0F);
   }

   public Spring epsilon(float epsilon) {
      this.epsilon = Math.max(epsilon, 1.0E-6F);
      return this;
   }

   public float value() {
      return this.value;
   }

   public float velocity() {
      return this.velocity;
   }

   public float target() {
      return this.target;
   }

   public boolean settled() {
      return this.settled;
   }

   public void setTarget(float target) {
      if (target != this.target) {
         this.target = target;
         this.settled = false;
      }
   }

   public void snap(float value) {
      this.value = value;
      this.target = value;
      this.velocity = 0.0F;
      this.settled = true;
   }

   public void kick(float velocity) {
      this.velocity += velocity;
      this.settled = false;
   }

   public boolean step(float dtMs) {
      if (this.settled) {
         return false;
      }

      if (dtMs > 0.0F) {
         this.advance(dtMs / 1000.0);
      }

      if (Math.abs(this.value - this.target) < this.epsilon && Math.abs(this.velocity) < this.epsilon * 10.0F) {
         this.value = this.target;
         this.velocity = 0.0F;
         this.settled = true;
         return false;
      } else {
         return true;
      }
   }

   private void advance(double t) {
      double x0 = this.value - this.target;
      double v0 = this.velocity;
      double w = this.omega;
      double z = this.zeta;
      double x;
      double v;
      if (z < 0.999999) {
         double wd = w * Math.sqrt(1.0 - z * z);
         double decay = Math.exp(-z * w * t);
         double cos = Math.cos(wd * t);
         double sin = Math.sin(wd * t);
         x = decay * (x0 * cos + (v0 + z * w * x0) / wd * sin);
         v = decay * (v0 * cos - (z * w * v0 + w * w * x0) / wd * sin);
      } else if (z > 1.000001) {
         double root = Math.sqrt(z * z - 1.0);
         double r1 = -w * (z - root);
         double r2 = -w * (z + root);
         double c1 = (v0 - r2 * x0) / (r1 - r2);
         double c2 = x0 - c1;
         double e1 = Math.exp(r1 * t);
         double e2 = Math.exp(r2 * t);
         x = c1 * e1 + c2 * e2;
         v = c1 * r1 * e1 + c2 * r2 * e2;
      } else {
         double decay = Math.exp(-w * t);
         double b = v0 + w * x0;
         x = (x0 + b * t) * decay;
         v = (v0 - w * b * t) * decay;
      }

      this.value = (float)(this.target + x);
      this.velocity = (float)v;
   }
}
