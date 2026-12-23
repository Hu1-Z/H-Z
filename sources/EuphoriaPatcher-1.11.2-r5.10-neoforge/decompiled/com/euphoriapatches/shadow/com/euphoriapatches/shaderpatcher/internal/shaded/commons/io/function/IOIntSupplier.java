package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.function;

import java.io.IOException;
import java.util.function.IntSupplier;

@FunctionalInterface
public interface IOIntSupplier {
   default IntSupplier asIntSupplier() {
      return () -> Uncheck.getAsInt(this);
   }

   int getAsInt() throws IOException;
}
