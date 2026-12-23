package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.lang3.function;

@FunctionalInterface
public interface FailableShortSupplier<E extends Throwable> {
   short getAsShort() throws E;
}
