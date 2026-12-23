package com.concorddeco.client.anim;

public final class Toggle {
   private final float up;
   private final float down;
   private float previous;
   private float value;

   public Toggle(float ticks) {
      this(ticks, ticks);
   }

   public Toggle(float upTicks, float downTicks) {
      this.up = 1.0F / Math.max(upTicks, 0.001F);
      this.down = 1.0F / Math.max(downTicks, 0.001F);
   }

   public void tick(boolean on) {
      this.previous = this.value;
      this.value = on ? Math.min(1.0F, this.value + this.up) : Math.max(0.0F, this.value - this.down);
   }

   public float get(float partialTick) {
      return this.previous + (this.value - this.previous) * partialTick;
   }

   public boolean rising() {
      return this.value > this.previous || this.value >= 1.0F;
   }
}
