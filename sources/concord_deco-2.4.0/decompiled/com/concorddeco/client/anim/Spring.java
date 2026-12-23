package com.concorddeco.client.anim;

public final class Spring {
   private final float stiffness;
   private final float damping;
   private float previous;
   private float value;
   private float velocity;

   public Spring(float stiffness, float damping) {
      this.stiffness = stiffness;
      this.damping = damping;
   }

   public static Spring critical(float stiffness) {
      return new Spring(stiffness, Math.min(1.0F, 2.0F * (float)Math.sqrt(stiffness)));
   }

   public void tick(float target) {
      this.previous = this.value;
      this.velocity = this.velocity + (target - this.value) * this.stiffness;
      this.velocity = this.velocity * (1.0F - this.damping);
      this.value = this.value + this.velocity;
   }

   public void kick(float speed) {
      this.velocity += speed;
   }

   public void snap(float value) {
      this.previous = value;
      this.value = value;
      this.velocity = 0.0F;
   }

   public float get(float partialTick) {
      return this.previous + (this.value - this.previous) * partialTick;
   }

   public float velocity() {
      return this.velocity;
   }
}
