package com.raiiiden.packengine.event;

public record EventTiming(int from, int to, int interval) {
   public static final int END = -1;

   public static EventTiming once(int tick) {
      return new EventTiming(tick, tick, 0);
   }

   public boolean firesAt(int elapsed, int totalTicks) {
      int start = resolve(this.from, totalTicks);
      int finish = resolve(this.to, totalTicks);
      if (finish >= start && elapsed >= start && elapsed <= finish) {
         return this.interval <= 0 ? elapsed == start : (elapsed - start) % this.interval == 0;
      } else {
         return false;
      }
   }

   private static int resolve(int tick, int totalTicks) {
      return tick == -1 ? totalTicks : Math.min(Math.max(0, tick), totalTicks);
   }
}
