package com.jhlabs.image;

class ChromeFilter$1 extends TransferFilter {
   ChromeFilter$1(ChromeFilter var1) {
      this.this$0 = var1;
   }

   protected float transferFunction(float v) {
      v += ChromeFilter.access$000(this.this$0) * (float)Math.sin(v * 2.0F * Math.PI);
      return 1.0F - (float)Math.exp(-v * ChromeFilter.access$100(this.this$0));
   }
}
