package com.raiiiden.packengine.engine.anim;

public final class Keyframe {
   public static final double[] NO_ARGS = new double[0];
   private final double length;
   private final double start;
   private final double end;
   private final Easing easing;
   private final double[] easingArgs;

   public Keyframe(double length, double start, double end, Easing easing, double[] easingArgs) {
      this.length = length;
      this.start = start;
      this.end = end;
      this.easing = easing;
      this.easingArgs = easingArgs == null ? NO_ARGS : easingArgs;
   }

   public double length() {
      return this.length;
   }

   public double start() {
      return this.start;
   }

   public double end() {
      return this.end;
   }

   public Easing easing() {
      return this.easing;
   }

   public double[] easingArgs() {
      return this.easingArgs;
   }

   Keyframe withEasing(Easing easing, double[] args) {
      return new Keyframe(this.length, this.start, this.end, easing, args);
   }

   public double sample(double localTick) {
      return this.easing.apply(this, localTick, this.length, this.start, this.end);
   }

   static Keyframe locate(Keyframe[] frames, double tick, double[] localOut) {
      double total = 0.0;

      for (Keyframe frame : frames) {
         total += frame.length;
         if (total > tick) {
            localOut[0] = tick - (total - frame.length);
            return frame;
         }
      }

      localOut[0] = tick;
      return frames[frames.length - 1];
   }
}
