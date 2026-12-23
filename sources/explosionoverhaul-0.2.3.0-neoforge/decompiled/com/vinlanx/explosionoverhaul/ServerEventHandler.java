package com.vinlanx.explosionoverhaul;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.level.LevelEvent.Unload;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;

public final class ServerEventHandler {
   private ServerEventHandler() {
   }

   @SubscribeEvent
   public static void onLevelTick(Post event) {
      ExplosionOverhaul.onServerTick(event);
   }

   @SubscribeEvent
   public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
      ExplosionOverhaul.onServerTick(event);
   }

   @SubscribeEvent
   public static void onLevelUnload(Unload event) {
      ExplosionOverhaul.onLevelUnload(event);
   }

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      ExplosionOverhaul.onServerStopped(event);
   }

   @SubscribeEvent
   public static void onPlayerLogin(PlayerLoggedInEvent event) {
      ExplosionOverhaul.onPlayerLogin(event);
   }

   @SubscribeEvent
   public static void onPlayerLogout(PlayerLoggedOutEvent event) {
      ExplosionOverhaul.onPlayerLogout(event);
   }
}
