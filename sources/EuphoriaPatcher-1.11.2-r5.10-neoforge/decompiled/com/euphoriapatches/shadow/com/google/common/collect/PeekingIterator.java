package com.euphoriapatches.shadow.com.google.common.collect;

import com.euphoriapatches.shadow.com.google.common.annotations.GwtCompatible;
import com.euphoriapatches.shadow.com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.euphoriapatches.shadow.com.google.errorprone.annotations.DoNotMock;
import java.util.Iterator;

@DoNotMock("Use Iterators.peekingIterator")
@ElementTypesAreNonnullByDefault
@GwtCompatible
public interface PeekingIterator<E> extends Iterator<E> {
   @ParametricNullness
   E peek();

   @ParametricNullness
   @CanIgnoreReturnValue
   @Override
   E next();

   @Override
   void remove();
}
