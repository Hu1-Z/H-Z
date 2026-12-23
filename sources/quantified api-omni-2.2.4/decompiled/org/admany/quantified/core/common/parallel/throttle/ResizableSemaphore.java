package org.admany.quantified.core.common.parallel.throttle;

import java.util.concurrent.Semaphore;

final class ResizableSemaphore extends Semaphore {
   private static final long serialVersionUID = 1L;
   private volatile int maxPermits;

   ResizableSemaphore(int permits, boolean fair) {
      super(permits, fair);
      this.maxPermits = permits;
   }

   int maxPermits() {
      return this.maxPermits;
   }

   void resize(int newMaxPermits) {
      if (newMaxPermits <= 0) {
         newMaxPermits = 1;
      }

      if (newMaxPermits != this.maxPermits) {
         synchronized (this) {
            int currentMax = this.maxPermits;
            if (newMaxPermits != currentMax) {
               int delta = newMaxPermits - currentMax;
               if (delta > 0) {
                  this.release(delta);
               } else if (delta < 0) {
                  super.reducePermits(-delta);
               }

               this.maxPermits = newMaxPermits;
            }
         }
      }
   }
}
