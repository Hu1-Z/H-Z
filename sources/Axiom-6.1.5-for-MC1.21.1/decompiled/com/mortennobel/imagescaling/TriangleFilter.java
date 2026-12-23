package com.mortennobel.imagescaling;

final class TriangleFilter implements ResampleFilter {
   @Override
   public float getSamplingRadius() {
      return 1.0F;
   }

   @Override
   public final float apply(float value) {
      if (value < 0.0F) {
         value = -value;
      }

      return value < 1.0F ? 1.0F - value : 0.0F;
   }

   @Override
   public String getName() {
      return "Triangle";
   }
}
