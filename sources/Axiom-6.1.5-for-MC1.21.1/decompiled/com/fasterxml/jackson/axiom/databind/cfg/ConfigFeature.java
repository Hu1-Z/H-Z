package com.fasterxml.jackson.axiom.databind.cfg;

public interface ConfigFeature {
   boolean enabledByDefault();

   int getMask();

   boolean enabledIn(int var1);
}
