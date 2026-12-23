package com.mortennobel.imagescaling;

final class BellFilter implements ResampleFilter {
   @Override
   public float getSamplingRadius() {
      return 1.5F;
   }

   @Override
   public final float apply(float value) {
      if (value < 0.0F) {
         value = -value;
      }

      if (value < 0.5F) {
         return 0.75F - value * value;
      } else if (value < 1.5F) {
         value -= 1.5F;
         return 0.5F * (value * value);
      } else {
         return 0.0F;
      }
   }

   @Override
   public String getName() {
      return "Bell";
   }
}
