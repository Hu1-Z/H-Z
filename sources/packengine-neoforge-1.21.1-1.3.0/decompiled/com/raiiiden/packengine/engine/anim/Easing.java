package com.raiiiden.packengine.engine.anim;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public enum Easing {
   LINEAR(Easing.Base.LINEAR, Easing.Mode.IN),
   STEP(Easing.Base.STEP, Easing.Mode.IN),
   EASE_IN_SINE(Easing.Base.SINE, Easing.Mode.IN),
   EASE_OUT_SINE(Easing.Base.SINE, Easing.Mode.OUT),
   EASE_IN_OUT_SINE(Easing.Base.SINE, Easing.Mode.IN_OUT),
   EASE_IN_QUAD(Easing.Base.QUAD, Easing.Mode.IN),
   EASE_OUT_QUAD(Easing.Base.QUAD, Easing.Mode.OUT),
   EASE_IN_OUT_QUAD(Easing.Base.QUAD, Easing.Mode.IN_OUT),
   EASE_IN_CUBIC(Easing.Base.CUBIC, Easing.Mode.IN),
   EASE_OUT_CUBIC(Easing.Base.CUBIC, Easing.Mode.OUT),
   EASE_IN_OUT_CUBIC(Easing.Base.CUBIC, Easing.Mode.IN_OUT),
   EASE_IN_QUART(Easing.Base.POW4, Easing.Mode.IN),
   EASE_OUT_QUART(Easing.Base.POW4, Easing.Mode.OUT),
   EASE_IN_OUT_QUART(Easing.Base.POW4, Easing.Mode.IN_OUT),
   EASE_IN_QUINT(Easing.Base.POW4, Easing.Mode.IN),
   EASE_OUT_QUINT(Easing.Base.POW5, Easing.Mode.OUT),
   EASE_IN_OUT_QUINT(Easing.Base.POW5, Easing.Mode.IN_OUT),
   EASE_IN_EXPO(Easing.Base.EXPO, Easing.Mode.IN),
   EASE_OUT_EXPO(Easing.Base.EXPO, Easing.Mode.OUT),
   EASE_IN_OUT_EXPO(Easing.Base.EXPO, Easing.Mode.IN_OUT),
   EASE_IN_CIRC(Easing.Base.CIRC, Easing.Mode.IN),
   EASE_OUT_CIRC(Easing.Base.CIRC, Easing.Mode.OUT),
   EASE_IN_OUT_CIRC(Easing.Base.CIRC, Easing.Mode.IN_OUT),
   EASE_IN_BACK(Easing.Base.BACK, Easing.Mode.IN),
   EASE_OUT_BACK(Easing.Base.BACK, Easing.Mode.OUT),
   EASE_IN_OUT_BACK(Easing.Base.BACK, Easing.Mode.IN_OUT),
   EASE_IN_ELASTIC(Easing.Base.ELASTIC, Easing.Mode.IN),
   EASE_OUT_ELASTIC(Easing.Base.ELASTIC, Easing.Mode.OUT),
   EASE_IN_OUT_ELASTIC(Easing.Base.ELASTIC, Easing.Mode.IN_OUT),
   EASE_IN_BOUNCE(Easing.Base.BOUNCE, Easing.Mode.IN),
   EASE_OUT_BOUNCE(Easing.Base.BOUNCE, Easing.Mode.OUT),
   EASE_IN_OUT_BOUNCE(Easing.Base.BOUNCE, Easing.Mode.IN_OUT),
   CATMULLROM(Easing.Base.CATMULLROM, Easing.Mode.IN_OUT);

   private static final Map<String, Easing> BY_NAME = new HashMap<>();
   private final Easing.Base base;
   private final Easing.Mode mode;

   Easing(Easing.Base base, Easing.Mode mode) {
      this.base = base;
      this.mode = mode;
   }

   public static Easing byName(String name) {
      return name == null ? LINEAR : BY_NAME.getOrDefault(name.toLowerCase(Locale.ROOT), LINEAR);
   }

   public double apply(Keyframe keyframe, double currentTick, double length, double start, double end) {
      double lerpValue = currentTick / length;
      if (this == CATMULLROM) {
         if (currentTick >= length) {
            return end;
         }

         double[] args = keyframe == null ? Keyframe.NO_ARGS : keyframe.easingArgs();
         return args.length < 2 ? lerp(this.transform(lerpValue, null), start, end) : pointOnSpline(lerpValue, args[0], start, end, args[1]);
      } else {
         Double arg = keyframe != null && keyframe.easingArgs().length > 0 ? keyframe.easingArgs()[0] : null;
         return currentTick >= length ? (float)end : lerp(start, end, this.transform(lerpValue, arg));
      }
   }

   static double lerp(double a, double b, double t) {
      return a + t * (b - a);
   }

   static double pointOnSpline(double delta, double p0, double p1, double p2, double p3) {
      return 0.5
         * (2.0 * p1 + (p2 - p0) * delta + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * delta * delta + (3.0 * p1 - p0 - 3.0 * p2 + p3) * delta * delta * delta);
   }

   private double transform(double t, Double arg) {
      return switch (this.mode) {
         case IN -> this.curve(t, arg);
         case OUT -> 1.0 - this.curve(1.0 - t, arg);
         case IN_OUT -> t < 0.5 ? this.curve(t * 2.0, arg) / 2.0 : 1.0 - this.curve((1.0 - t) * 2.0, arg) / 2.0;
      };
   }

   private double curve(double n, Double arg) {
      switch (this.base) {
         case LINEAR:
            return n;
         case STEP:
            int steps = (int)Math.max(2.0, arg == null ? 2.0 : arg);
            if (n < 0.0) {
               return 0.0;
            } else {
               double stepLength = 1.0 / steps;
               double last = (steps - 1) * stepLength;
               if (n > last) {
                  return last;
               } else {
                  int left = 0;
                  int right = steps - 1;

                  while (right - left != 1) {
                     int mid = left + (right - left) / 2;
                     if (n >= mid * stepLength) {
                        left = mid;
                     } else {
                        right = mid;
                     }
                  }

                  return left * stepLength;
               }
            }
         case SINE:
            return 1.0 - Math.cos(n * Math.PI / 2.0);
         case QUAD:
            return n * n;
         case CUBIC:
            return n * n * n;
         case POW4:
            return Math.pow(n, 4.0);
         case POW5:
            return Math.pow(n, 5.0);
         case EXPO:
            return Math.pow(2.0, 10.0 * (n - 1.0));
         case CIRC:
            return 1.0 - Math.sqrt(1.0 - n * n);
         case BACK: {
            double n2 = arg == null ? 1.70158 : arg * 1.70158;
            return n * n * ((n2 + 1.0) * n - n2);
         }
         case ELASTIC: {
            double n2 = arg == null ? 1.0 : arg;
            return 1.0 - Math.pow(Math.cos(n * Math.PI / 2.0), 3.0) * Math.cos(n * n2 * Math.PI);
         }
         case BOUNCE:
            double b = arg == null ? 0.5 : arg;
            double one = 7.5625 * n * n;
            double two = 30.25 * b * Math.pow(n - 0.54545456F, 2.0) + 1.0 - b;
            double three = 121.0 * b * b * Math.pow(n - 0.8181818F, 2.0) + 1.0 - b * b;
            double four = 484.0 * b * b * b * Math.pow(n - 0.95454544F, 2.0) + 1.0 - b * b * b;
            return Math.min(Math.min(one, two), Math.min(three, four));
         case CATMULLROM:
            return 0.5
               * (2.0 * (n + 1.0) + 2.0 + (2.0 * n - 5.0 * (n + 1.0) + 4.0 * (n + 2.0) - (n + 3.0)) + (3.0 * (n + 1.0) - n - 3.0 * (n + 2.0) + (n + 3.0)));
         default:
            return n;
      }
   }

   static {
      BY_NAME.put("linear", LINEAR);
      BY_NAME.put("none", LINEAR);
      BY_NAME.put("step", STEP);

      for (Easing easing : values()) {
         if (easing != LINEAR && easing != STEP) {
            BY_NAME.put(easing.name().replace("_", "").toLowerCase(Locale.ROOT), easing);
         }
      }
   }

   private enum Base {
      LINEAR,
      STEP,
      SINE,
      QUAD,
      CUBIC,
      POW4,
      POW5,
      EXPO,
      CIRC,
      BACK,
      ELASTIC,
      BOUNCE,
      CATMULLROM;
   }

   private enum Mode {
      IN,
      OUT,
      IN_OUT;
   }
}
