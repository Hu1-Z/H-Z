package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.function;

import java.io.IOException;
import java.util.function.LongSupplier;

@FunctionalInterface
public interface IOLongSupplier {
   default LongSupplier asSupplier() {
      return () -> Uncheck.getAsLong(this);
   }

   long getAsLong() throws IOException;
}
