package com.mortennobel.imagescaling;

class BiCubicFilter implements ResampleFilter {
   protected final float a;

   public BiCubicFilter() {
      this.a = -0.5F;
   }

   protected BiCubicFilter(float a) {
      this.a = a;
   }

   @Override
   public final float apply(float value) {
      if (value == 0.0F) {
         return 1.0F;
      }

      if (value < 0.0F) {
         value = -value;
      }

      float vv = value * value;
      if (value < 1.0F) {
         return (this.a + 2.0F) * vv * value - (this.a + 3.0F) * vv + 1.0F;
      } else {
         return value < 2.0F ? this.a * vv * value - 5.0F * this.a * vv + 8.0F * this.a * value - 4.0F * this.a : 0.0F;
      }
   }

   @Override
   public float getSamplingRadius() {
      return 2.0F;
   }

   @Override
   public String getName() {
      return "BiCubic";
   }
}
