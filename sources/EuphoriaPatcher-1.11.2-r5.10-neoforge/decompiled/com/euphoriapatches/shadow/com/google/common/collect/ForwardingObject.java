package com.euphoriapatches.shadow.com.google.common.collect;

import com.euphoriapatches.shadow.com.google.common.annotations.GwtCompatible;

@ElementTypesAreNonnullByDefault
@GwtCompatible
public abstract class ForwardingObject {
   protected ForwardingObject() {
   }

   protected abstract Object delegate();

   @Override
   public String toString() {
      return this.delegate().toString();
   }
}
