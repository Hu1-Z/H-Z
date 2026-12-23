package dev.swingingsigns.core;

public final class SignSpring {
   public static final float OMEGA = 0.24F;
   public static final float DAMPING = 0.11F;
   public static final float MAX_ANGLE = 0.85F;
   public static final float MAX_SPEED = 0.25F;
   private static final float REST_ANGLE = 0.0015F;
   private static final float REST_SPEED = 4.0E-4F;
   private float prev;
   private float angle;
   private float speed;

   public float angle() {
      return this.angle;
   }

   public float speed() {
      return this.speed;
   }

   public float angle(float partialTick) {
      return this.prev + (this.angle - this.prev) * partialTick;
   }

   public void kick(float deltaSpeed) {
      if (Float.isFinite(deltaSpeed)) {
         this.speed = clamp(this.speed + deltaSpeed, 0.25F);
      }
   }

   public void drag(float targetSpeed, float coupling) {
      if (Float.isFinite(targetSpeed) && Float.isFinite(coupling)) {
         float c = Math.max(0.0F, Math.min(1.0F, coupling));
         this.speed = clamp(this.speed + (targetSpeed - this.speed) * c, 0.25F);
      }
   }

   public void step() {
      this.prev = this.angle;
      float accel = -0.0576F * this.angle - 0.0528F * this.speed;
      this.speed += accel;
      this.angle = this.angle + this.speed;
      if (Math.abs(this.angle) > 0.85F) {
         this.angle = Math.copySign(0.85F, this.angle);
         this.speed *= -0.3F;
      }
   }

   public boolean atRest() {
      return Math.abs(this.angle) < 0.0015F && Math.abs(this.speed) < 4.0E-4F && Math.abs(this.prev) < 0.0015F;
   }

   private static float clamp(float value, float limit) {
      return Math.max(-limit, Math.min(limit, value));
   }
}
