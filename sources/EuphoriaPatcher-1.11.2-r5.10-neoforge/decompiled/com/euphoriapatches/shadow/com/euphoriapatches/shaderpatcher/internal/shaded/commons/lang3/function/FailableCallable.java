package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.lang3.function;

@FunctionalInterface
public interface FailableCallable<R, E extends Throwable> {
   R call() throws E;
}
