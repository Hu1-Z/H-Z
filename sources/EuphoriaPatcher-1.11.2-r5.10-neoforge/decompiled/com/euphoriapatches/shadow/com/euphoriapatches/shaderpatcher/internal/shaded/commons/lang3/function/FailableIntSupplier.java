package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.lang3.function;

@FunctionalInterface
public interface FailableIntSupplier<E extends Throwable> {
   int getAsInt() throws E;
}
