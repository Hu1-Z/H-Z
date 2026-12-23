package net.conczin.immersive_furniture.utils;

import java.util.function.Supplier;

public class CachedSupplier<T> implements Supplier<T> {
   private final Supplier<T> delegate;
   private T value;
   private boolean initialized = false;

   public CachedSupplier(Supplier<T> delegate) {
      this.delegate = delegate;
   }

   @Override
   public synchronized T get() {
      if (!this.initialized) {
         this.value = this.delegate.get();
         this.initialized = true;
      }

      return this.value;
   }
}
