package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.lang3.function;

@FunctionalInterface
public interface FailableLongSupplier<E extends Throwable> {
   long getAsLong() throws E;
}
