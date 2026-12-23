package com.euphoriapatches.shadow.com.google.common.collect;

import com.euphoriapatches.shadow.com.google.common.annotations.GwtCompatible;
import javax.annotation.CheckForNull;

@ElementTypesAreNonnullByDefault
@GwtCompatible
final class NullnessCasts {
   @ParametricNullness
   static <T> T uncheckedCastNullableTToT(@CheckForNull T t) {
      return t;
   }

   @ParametricNullness
   static <T> T unsafeNull() {
      return null;
   }

   private NullnessCasts() {
   }
}
