package net.mehvahdjukaar.supplementaries.integration.platform;

import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.CreateCompat;

public class CompatHandlerClientImpl {
   public static void doSetup() {
      if (CompatHandler.CREATE) {
         CreateCompat.setupClient();
      }
   }

   public static void doInit() {
   }
}
