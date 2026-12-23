package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.lang3.function;

@FunctionalInterface
public interface FailableRunnable<E extends Throwable> {
   void run() throws E;
}
