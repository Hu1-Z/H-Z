package dev.rilith.swinginglanterns.physics;

public final class LanternSimulationClock {
   public static final float FIXED_STEP_TICKS = 0.2F;
   public static final int MAX_STEPS_PER_UPDATE = 12;
   private static final double FIXED_STEP_TICKS_EXACT = 0.2;
   private static final double MAX_ACCUMULATED_TICKS = 2.4000000000000004;
   private static final double STEP_EPSILON = 1.0E-8;
   private double lastTimeTicks = Double.NaN;
   private double accumulatorTicks = 0.0;
   private float interpolationAlpha = 0.0F;

   public int advance(double timeTicks) {
      if (!Double.isFinite(timeTicks)) {
         this.reset();
         return 0;
      }

      if (!Double.isFinite(this.lastTimeTicks)) {
         this.lastTimeTicks = timeTicks;
         this.accumulatorTicks = 0.0;
         this.interpolationAlpha = 0.0F;
         return 0;
      }

      double elapsedTicks = timeTicks - this.lastTimeTicks;
      this.lastTimeTicks = timeTicks;
      if (Double.isFinite(elapsedTicks) && !(elapsedTicks < 0.0)) {
         this.accumulatorTicks = Math.min(2.4000000000000004, this.accumulatorTicks + elapsedTicks);
         int steps = Math.min(12, (int)Math.floor((this.accumulatorTicks + 1.0E-8) / 0.2));
         this.accumulatorTicks -= steps * 0.2;
         if (this.accumulatorTicks < 0.0) {
            this.accumulatorTicks = 0.0;
         } else if (this.accumulatorTicks >= 0.2) {
            this.accumulatorTicks %= 0.2;
         }

         this.interpolationAlpha = (float)Math.max(0.0, Math.min(1.0, this.accumulatorTicks / 0.2));
         return steps;
      } else {
         this.accumulatorTicks = 0.0;
         this.interpolationAlpha = 0.0F;
         return 0;
      }
   }

   public void synchronize(double timeTicks) {
      this.lastTimeTicks = Double.isFinite(timeTicks) ? timeTicks : Double.NaN;
      this.accumulatorTicks = 0.0;
      this.interpolationAlpha = 0.0F;
   }

   public float interpolationAlpha() {
      return this.interpolationAlpha;
   }

   public float interpolate(float previous, float current) {
      return previous + (current - previous) * this.interpolationAlpha;
   }

   public float interpolateAngle(float previous, float current) {
      return previous + shortestAngle(current - previous) * this.interpolationAlpha;
   }

   private static float shortestAngle(float degrees) {
      float wrapped = degrees % 360.0F;
      if (wrapped > 180.0F) {
         wrapped -= 360.0F;
      }

      if (wrapped < -180.0F) {
         wrapped += 360.0F;
      }

      return wrapped;
   }

   public void reset() {
      this.lastTimeTicks = Double.NaN;
      this.accumulatorTicks = 0.0;
      this.interpolationAlpha = 0.0F;
   }
}
