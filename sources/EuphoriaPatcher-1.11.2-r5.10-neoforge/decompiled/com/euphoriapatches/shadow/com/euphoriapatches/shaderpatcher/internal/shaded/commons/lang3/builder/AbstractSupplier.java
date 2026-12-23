package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.lang3.builder;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.lang3.function.FailableSupplier;

public abstract class AbstractSupplier<T, B extends AbstractSupplier<T, B, E>, E extends Throwable> implements FailableSupplier<T, E> {
   protected B asThis() {
      return (B)this;
   }
}
