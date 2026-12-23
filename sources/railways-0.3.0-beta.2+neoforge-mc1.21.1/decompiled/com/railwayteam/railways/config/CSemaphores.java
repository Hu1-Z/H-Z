package com.railwayteam.railways.config;

import net.createmod.catnip.config.ConfigBase;
import net.createmod.catnip.config.ConfigBase.ConfigBool;

public class CSemaphores extends ConfigBase {
   public final ConfigBool simplifiedPlacement = this.b(true, "simplifiedPlacement", new String[]{CSemaphores.Comments.simplifiedPlacement});
   public final ConfigBool flipYellowOrder = this.b(false, "flipYellowOrder", new String[]{CSemaphores.Comments.flipYellowOrder});

   public String getName() {
      return "semaphores";
   }

   private static class Comments {
      static String simplifiedPlacement = "Simplified semaphore placement (no upside-down placement)";
      static String flipYellowOrder = "Whether semaphore color order is reversed when the semaphores are oriented upside-down";
   }
}
