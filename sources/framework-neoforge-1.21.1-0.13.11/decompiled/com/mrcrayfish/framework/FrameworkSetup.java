package com.mrcrayfish.framework;

import com.mrcrayfish.framework.api.LogicalEnvironment;
import com.mrcrayfish.framework.api.event.ServerEvents;
import com.mrcrayfish.framework.api.util.TaskRunner;
import com.mrcrayfish.framework.config.FrameworkConfigManager;
import com.mrcrayfish.framework.network.Network;

public class FrameworkSetup {
   private static boolean initialized;

   public static void run() {
      if (!initialized) {
         Registration.init();
         FrameworkConfigManager.getInstance();
         initialized = true;
      }
   }

   static void init() {
      Network.init();
      ServerEvents.STARTED.register(server -> TaskRunner.setExecutor(LogicalEnvironment.SERVER, server));
      ServerEvents.STOPPED.register(server -> TaskRunner.setExecutor(LogicalEnvironment.SERVER, null));
   }
}
