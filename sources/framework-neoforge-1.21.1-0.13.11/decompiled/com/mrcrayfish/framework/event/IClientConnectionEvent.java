package com.mrcrayfish.framework.event;

import com.mrcrayfish.framework.api.event.IFrameworkEvent;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import org.jetbrains.annotations.Nullable;

public interface IClientConnectionEvent extends IFrameworkEvent {
   @FunctionalInterface
   interface LoggingIn extends IClientConnectionEvent {
      void handle(LocalPlayer var1, MultiPlayerGameMode var2, Connection var3);
   }

   @FunctionalInterface
   interface LoggingOut extends IClientConnectionEvent {
      void handle(@Nullable Connection var1);
   }
}
