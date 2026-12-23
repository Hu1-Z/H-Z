package com.mortennobel.imagescaling;

final class BSplineFilter implements ResampleFilter {
   @Override
   public float getSamplingRadius() {
      return 2.0F;
   }

   @Override
   public final float apply(float value) {
      if (value < 0.0F) {
         value = -value;
      }

      if (value < 1.0F) {
         float tt = value * value;
         return 0.5F * tt * value - tt + 0.6666667F;
      } else if (value < 2.0F) {
         value = 2.0F - value;
         return 0.16666667F * value * value * value;
      } else {
         return 0.0F;
      }
   }

   @Override
   public String getName() {
      return "BSpline";
   }
}
