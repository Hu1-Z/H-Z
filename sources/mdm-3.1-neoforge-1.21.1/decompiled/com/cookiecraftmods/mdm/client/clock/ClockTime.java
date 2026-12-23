package com.cookiecraftmods.mdm.client.clock;

public final class ClockTime {
   private ClockTime() {
   }

   public static float hourAngle(long ticks) {
      return (float)((Math.floorMod(ticks, 12000L) + 6000L) % 12000L) * 0.03F;
   }

   public static float minuteAngle(long ticks) {
      return (float)Math.floorMod(ticks, 1000L) * 0.36F;
   }
}
