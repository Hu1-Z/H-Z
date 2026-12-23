package com.fasterxml.jackson.axiom.core.util;

public interface JacksonFeature {
   boolean enabledByDefault();

   int getMask();

   boolean enabledIn(int var1);
}
