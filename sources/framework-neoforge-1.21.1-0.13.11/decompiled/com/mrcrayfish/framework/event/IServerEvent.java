package com.mrcrayfish.framework.event;

import com.mrcrayfish.framework.api.event.IFrameworkEvent;
import net.minecraft.server.MinecraftServer;

public interface IServerEvent extends IFrameworkEvent {
   interface Started extends IServerEvent {
      void handle(MinecraftServer var1);
   }

   interface Starting extends IServerEvent {
      void handle(MinecraftServer var1);
   }

   interface Stopped extends IServerEvent {
      void handle(MinecraftServer var1);
   }

   interface Stopping extends IServerEvent {
      void handle(MinecraftServer var1);
   }
}
