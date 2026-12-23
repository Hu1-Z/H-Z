package com.mortennobel.imagescaling;

class HermiteFilter implements ResampleFilter {
   @Override
   public float getSamplingRadius() {
      return 1.0F;
   }

   @Override
   public float apply(float value) {
      if (value < 0.0F) {
         value = -value;
      }

      return value < 1.0F ? (2.0F * value - 3.0F) * value * value + 1.0F : 0.0F;
   }

   @Override
   public String getName() {
      return "BSpline";
   }
}
