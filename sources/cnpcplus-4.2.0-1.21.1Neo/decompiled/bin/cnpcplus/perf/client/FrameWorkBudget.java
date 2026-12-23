package bin.cnpcplus.perf.client;

import java.util.function.LongSupplier;

public final class FrameWorkBudget {
   private final LongSupplier clock;
   private final long start;
   private final long nanos;
   private final int max;
   private int work;

   public FrameWorkBudget(long nanos, int max, LongSupplier clock) {
      if (nanos > 0L && max > 0) {
         this.nanos = nanos;
         this.max = max;
         this.clock = clock;
         this.start = clock.getAsLong();
      } else {
         throw new IllegalArgumentException("positive budget required");
      }
   }

   public boolean mayContinue() {
      return this.work == 0 || this.work < this.max && this.clock.getAsLong() - this.start < this.nanos;
   }

   public void completedBlock() {
      this.work++;
   }
}
