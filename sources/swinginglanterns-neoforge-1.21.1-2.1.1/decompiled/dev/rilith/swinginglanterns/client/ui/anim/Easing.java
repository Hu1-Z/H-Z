package dev.rilith.swinginglanterns.client.ui.anim;

public enum Easing {
   LINEAR,
   IN_QUAD,
   OUT_QUAD,
   IN_CUBIC,
   OUT_CUBIC,
   IN_OUT_CUBIC,
   IN_OUT_SINE,
   OUT_BACK;

   private static final float BACK_C1 = 1.70158F;
   private static final float BACK_C3 = 2.70158F;

   public float apply(float t) {
      float x = clamp01(t);
      switch (this) {
         case LINEAR:
            return x;
         case IN_QUAD:
            return x * x;
         case OUT_QUAD:
            return 1.0F - (1.0F - x) * (1.0F - x);
         case IN_CUBIC:
            return x * x * x;
         case OUT_CUBIC: {
            float u = 1.0F - x;
            return 1.0F - u * u * u;
         }
         case IN_OUT_CUBIC: {
            if (x < 0.5F) {
               return 4.0F * x * x * x;
            }

            float u = -2.0F * x + 2.0F;
            return 1.0F - u * u * u / 2.0F;
         }
         case IN_OUT_SINE:
            return (float)(-(Math.cos(Math.PI * x) - 1.0) / 2.0);
         case OUT_BACK: {
            float u = x - 1.0F;
            return 1.0F + 2.70158F * u * u * u + 1.70158F * u * u;
         }
         default:
            throw new AssertionError(this);
      }
   }

   public static float clamp01(float t) {
      return t <= 0.0F ? 0.0F : Math.min(t, 1.0F);
   }

   public static float lerp(float a, float b, float t) {
      return a + (b - a) * t;
   }

   public static float approachFactor(float dtMs, float tauMs) {
      return tauMs <= 0.0F ? 1.0F : (float)(1.0 - Math.exp(-Math.max(dtMs, 0.0F) / tauMs));
   }

   public static float approach(float current, float target, float dtMs, float tauMs) {
      float next = current + (target - current) * approachFactor(dtMs, tauMs);
      return Math.abs(target - next) < 0.001F ? target : next;
   }

   public static float wave01(long nowMs, float periodMs) {
      if (periodMs <= 0.0F) {
         return 0.0F;
      }

      double cycles = (double)nowMs / periodMs;
      double phase = cycles - Math.floor(cycles);
      return (float)(0.5 - 0.5 * Math.cos(phase * 2.0 * Math.PI));
   }

   public static float pulse(long nowMs, float hz, float lo, float hi) {
      return hz <= 0.0F ? hi : lerp(lo, hi, wave01(nowMs, 1000.0F / hz));
   }
}
