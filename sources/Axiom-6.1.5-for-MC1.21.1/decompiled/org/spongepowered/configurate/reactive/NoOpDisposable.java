package org.spongepowered.configurate.reactive;

import org.checkerframework.checker.interning.qual.InternedDistinct;

final class NoOpDisposable implements Disposable {
   static final @InternedDistinct NoOpDisposable INSTANCE = new NoOpDisposable();

   private NoOpDisposable() {
   }

   @Override
   public void dispose() {
   }
}
