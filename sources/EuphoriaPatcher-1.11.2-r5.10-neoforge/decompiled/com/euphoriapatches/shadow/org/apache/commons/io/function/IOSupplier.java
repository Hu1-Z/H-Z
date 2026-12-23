package com.euphoriapatches.shadow.org.apache.commons.io.function;

import java.io.IOException;

@FunctionalInterface
public interface IOSupplier<T> {
   T get() throws IOException;
}
