package com.fasterxml.jackson.axiom.core;

import com.fasterxml.jackson.axiom.core.util.JacksonFeature;

public interface FormatFeature extends JacksonFeature {
   @Override
   boolean enabledByDefault();

   @Override
   int getMask();

   @Override
   boolean enabledIn(int var1);
}
