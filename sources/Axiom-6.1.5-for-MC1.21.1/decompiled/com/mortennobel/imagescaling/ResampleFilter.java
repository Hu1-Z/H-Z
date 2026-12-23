package com.mortennobel.imagescaling;

public interface ResampleFilter {
   float getSamplingRadius();

   float apply(float var1);

   String getName();
}
