package com.concorddeco.client.anim;

@FunctionalInterface
public interface Ease {
   Ease LINEAR = t -> t;
   Ease HOLD = t -> t < 1.0F ? 0.0F : 1.0F;
   Ease IN_QUAD = t -> t * t;
   Ease OUT_QUAD = t -> t * (2.0F - t);
   Ease IN_OUT_QUAD = t -> t < 0.5F ? 2.0F * t * t : 1.0F - 2.0F * (1.0F - t) * (1.0F - t);
   Ease IN_CUBIC = t -> t * t * t;
   Ease OUT_CUBIC = t -> 1.0F - cube(1.0F - t);
   Ease IN_OUT_CUBIC = t -> t < 0.5F ? 4.0F * t * t * t : 1.0F - 4.0F * cube(1.0F - t);
   Ease IN_QUART = t -> t * t * t * t;
   Ease OUT_QUART = t -> 1.0F - cube(1.0F - t) * (1.0F - t);
   Ease IN_EXPO = t -> t <= 0.0F ? 0.0F : (float)Math.pow(2.0, 10.0 * t - 10.0);
   Ease OUT_EXPO = t -> t >= 1.0F ? 1.0F : 1.0F - (float)Math.pow(2.0, -10.0 * t);
   Ease IN_OUT_SINE = t -> (1.0F - (float)Math.cos(Math.PI * t)) / 2.0F;
   Ease OUT_SINE = t -> (float)Math.sin(Math.PI * t / 2.0);
   Ease SMOOTH = t -> t * t * (3.0F - 2.0F * t);
   Ease SMOOTHER = t -> t * t * t * (t * (t * 6.0F - 15.0F) + 10.0F);
   Ease IN_BACK = inBack(1.70158F);
   Ease OUT_BACK = outBack(1.70158F);
   Ease OUT_ELASTIC = outElastic(0.3F);
   Ease OUT_BOUNCE = Ease::bounce;

   float apply(float var1);

   static Ease inBack(float overshoot) {
      return t -> t * t * ((overshoot + 1.0F) * t - overshoot);
   }

   static Ease outBack(float overshoot) {
      return t -> {
         float u = t - 1.0F;
         return 1.0F + u * u * ((overshoot + 1.0F) * u + overshoot);
      };
   }

   static Ease outElastic(float period) {
      return t -> {
         if (!(t <= 0.0F) && !(t >= 1.0F)) {
            return (float)(Math.pow(2.0, -10.0 * t) * Math.sin((t - period / 4.0) * 2.0 * Math.PI / period)) + 1.0F;
         } else {
            return t <= 0.0F ? 0.0F : 1.0F;
         }
      };
   }

   static Ease settle(float wobbles, float damping) {
      return t -> {
         if (!(t <= 0.0F) && !(t >= 1.0F)) {
            return 1.0F - (float)(Math.cos((Math.PI * 2) * wobbles * t) * Math.exp(-damping * t)) * (1.0F - t);
         } else {
            return t <= 0.0F ? 0.0F : 1.0F;
         }
      };
   }

   static Ease impact(float contact, int bounces, float recoil) {
      return t -> {
         if (t <= 0.0F || t >= 1.0F) {
            return t <= 0.0F ? 0.0F : 1.0F;
         } else if (t < contact) {
            float u = t / contact;
            return u * u * u;
         } else {
            float after = (t - contact) / (1.0F - contact);
            float decay = (float)Math.exp(-3.0 * after) * (1.0F - after);
            return 1.0F - recoil * decay * Math.abs((float)Math.sin(Math.PI * bounces * after));
         }
      };
   }

   static Ease steps(int count) {
      return t -> t >= 1.0F ? 1.0F : (float)Math.floor(t * count) / count;
   }

   default Ease reversed() {
      return t -> 1.0F - this.apply(1.0F - t);
   }

   default float between(float from, float to, float t) {
      float eased = this.apply(t <= 0.0F ? 0.0F : (t >= 1.0F ? 1.0F : t));
      return from + (to - from) * eased;
   }

   private static float cube(float value) {
      return value * value * value;
   }

   private static float bounce(float t) {
      float n = 7.5625F;
      float d = 2.75F;
      if (t < 1.0F / d) {
         return n * t * t;
      } else if (t < 2.0F / d) {
         t -= 1.5F / d;
         return n * t * t + 0.75F;
      } else if (t < 2.5F / d) {
         t -= 2.25F / d;
         return n * t * t + 0.9375F;
      } else {
         t -= 2.625F / d;
         return n * t * t + 0.984375F;
      }
   }
}
