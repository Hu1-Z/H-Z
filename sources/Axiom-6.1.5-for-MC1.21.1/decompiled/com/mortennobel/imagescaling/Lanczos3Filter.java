package com.mortennobel.imagescaling;

final class Lanczos3Filter implements ResampleFilter {
   private static final float PI_FLOAT = (float) Math.PI;

   private float sincModified(float value) {
      return (float)Math.sin(value) / value;
   }

   @Override
   public final float apply(float value) {
      if (value == 0.0F) {
         return 1.0F;
      }

      if (value < 0.0F) {
         value = -value;
      }

      if (value < 3.0F) {
         value *= (float) Math.PI;
         return this.sincModified(value) * this.sincModified(value / 3.0F);
      } else {
         return 0.0F;
      }
   }

   @Override
   public float getSamplingRadius() {
      return 3.0F;
   }

   @Override
   public String getName() {
      return "Lanczos3";
   }
}
