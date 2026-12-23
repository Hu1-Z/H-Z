package com.jhlabs.image;

import com.jhlabs.math.Function2D;

class LightFilter$1 implements Function2D {
   private Function2D original;

   LightFilter$1(LightFilter var1, Function2D var2) {
      this.this$0 = var1;
      this.val$bbump = var2;
      this.original = this.val$bbump;
   }

   public float evaluate(float x, float y) {
      float v = this.original.evaluate(x, y);
      switch (LightFilter.access$000(this.this$0)) {
         case 1:
            v = v > 0.5F ? 0.5F : v;
            break;
         case 2:
            v = v < 0.5F ? 0.5F : v;
            break;
         case 3:
            v = ImageMath.triangle(v);
            break;
         case 4:
            v = ImageMath.circleDown(v);
            break;
         case 5:
            v = ImageMath.gain(v, 0.75F);
      }

      return v;
   }
}
