package com.mortennobel.imagescaling;

final class BiCubicHighFreqResponse extends BiCubicFilter {
   public BiCubicHighFreqResponse() {
      super(-1.0F);
   }

   @Override
   public String getName() {
      return "BiCubicHighFreqResponse";
   }
}
