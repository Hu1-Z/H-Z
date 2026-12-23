package com.mortennobel.imagescaling;

final class BoxFilter implements ResampleFilter {
   @Override
   public float getSamplingRadius() {
      return 0.5F;
   }

   @Override
   public final float apply(float value) {
      return value > -0.5F && value <= 0.5F ? 1.0F : 0.0F;
   }

   @Override
   public String getName() {
      return "Box";
   }
}
