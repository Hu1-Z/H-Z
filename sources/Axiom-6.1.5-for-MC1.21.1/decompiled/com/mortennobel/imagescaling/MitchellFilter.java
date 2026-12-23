package com.mortennobel.imagescaling;

final class MitchellFilter implements ResampleFilter {
   private static final float B = 0.33333334F;
   private static final float C = 0.33333334F;

   @Override
   public float getSamplingRadius() {
      return 2.0F;
   }

   @Override
   public final float apply(float value) {
      if (value < 0.0F) {
         value = -value;
      }

      float tt = value * value;
      if (value < 1.0F) {
         value = 7.0F * (value * tt) + -12.0F * tt + 5.3333335F;
         return value / 6.0F;
      } else if (value < 2.0F) {
         value = -2.3333333F * (value * tt) + 12.0F * tt + -20.0F * value + 10.666667F;
         return value / 6.0F;
      } else {
         return 0.0F;
      }
   }

   @Override
   public String getName() {
      return "BSpline";
   }
}
