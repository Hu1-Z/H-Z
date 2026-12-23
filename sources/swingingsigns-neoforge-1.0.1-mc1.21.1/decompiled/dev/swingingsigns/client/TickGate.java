package dev.swingingsigns.client;

import net.minecraft.client.multiplayer.ClientLevel;

public final class TickGate {
   private static boolean available = true;

   private TickGate() {
   }

   public static boolean runsNormally(ClientLevel level) {
      if (!available) {
         return true;
      }

      try {
         return level.tickRateManager().runsNormally();
      } catch (LinkageError e) {
         available = false;
         return true;
      }
   }
}
