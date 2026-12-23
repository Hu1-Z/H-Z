package com.mrcrayfish.framework.event;

import com.mrcrayfish.framework.api.event.IFrameworkEvent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public interface ITickEvent extends IFrameworkEvent {
   interface EndClient extends ITickEvent {
      void handle();
   }

   interface EndLevel extends ITickEvent {
      void handle(Level var1);
   }

   interface EndLivingEntity extends ITickEvent {
      void handle(LivingEntity var1);
   }

   interface EndPlayer extends ITickEvent {
      void handle(Player var1);
   }

   interface EndRender extends ITickEvent {
      void handle(DeltaTracker var1);
   }

   interface EndServer extends ITickEvent {
      void handle(MinecraftServer var1);
   }

   interface StartClient extends ITickEvent {
      void handle();
   }

   interface StartLevel extends ITickEvent {
      void handle(Level var1);
   }

   interface StartLivingEntity extends ITickEvent {
      void handle(LivingEntity var1);
   }

   interface StartPlayer extends ITickEvent {
      void handle(Player var1);
   }

   interface StartRender extends ITickEvent {
      void handle(DeltaTracker var1);
   }

   interface StartServer extends ITickEvent {
      void handle(MinecraftServer var1);
   }
}
