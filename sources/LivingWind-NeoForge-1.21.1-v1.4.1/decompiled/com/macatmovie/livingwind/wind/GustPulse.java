package com.macatmovie.livingwind.wind;

public record GustPulse(long startTick, long endTick, float magnitude, float directionOffset, int shape, float attackFraction, float releaseFraction) {
   public float envelope(long tick) {
      return envelope(tick, this.startTick, this.endTick, this.shape, this.attackFraction, this.releaseFraction);
   }

   public float contribution(long tick) {
      return this.magnitude * this.envelope(tick);
   }

   public static float envelope(long tick, long start, long end, int shape, float attack, float release) {
      if (tick >= start && tick < end && end > start) {
         float t = (float)(tick - start) / (float)(end - start);
         if (shape == 0) {
            return (float)Math.sin(Math.PI * t);
         }

         float a = clamp01(t / Math.max(0.01F, attack));
         float r = clamp01((1.0F - t) / Math.max(0.01F, release));
         return a * a * (3.0F - 2.0F * a) * (r * r * (3.0F - 2.0F * r));
      } else {
         return 0.0F;
      }
   }

   public static float blend(float strongest, float total) {
      return total <= 0.0F ? 0.0F : Math.min(strongest + Math.max(0.0F, total - strongest) * 0.25F, strongest * 1.35F);
   }

   private static float clamp01(float v) {
      return Math.max(0.0F, Math.min(1.0F, v));
   }
}
