package com.vinlanx.explosionoverhaul;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

public final class ClientDistExecutor {
   private ClientDistExecutor() {
   }

   public static void run(Runnable runnable) {
      if (FMLEnvironment.dist == Dist.CLIENT) {
         runnable.run();
      }
   }
}
