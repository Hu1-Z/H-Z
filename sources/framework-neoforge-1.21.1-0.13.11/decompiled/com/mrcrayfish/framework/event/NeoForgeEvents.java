package com.mrcrayfish.framework.event;

import com.mrcrayfish.framework.api.FrameworkAPI;
import com.mrcrayfish.framework.api.event.EntityEvents;
import com.mrcrayfish.framework.api.event.PlayerEvents;
import com.mrcrayfish.framework.api.event.ServerEvents;
import com.mrcrayfish.framework.api.event.TickEvents;
import com.mrcrayfish.framework.config.ConfigWatcher;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.GameShuttingDownEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.ItemCraftedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.StopTracking;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent.PickupXp;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Pre;

public class NeoForgeEvents {
   @SubscribeEvent
   public void onServerTickPre(Pre event) {
      TickEvents.START_SERVER.post().handle(event.getServer());
   }

   @SubscribeEvent
   public void onServerTickPost(Post event) {
      TickEvents.END_SERVER.post().handle(event.getServer());
   }

   @SubscribeEvent
   public void onLevelTickPre(net.neoforged.neoforge.event.tick.LevelTickEvent.Pre event) {
      TickEvents.START_LEVEL.post().handle(event.getLevel());
   }

   @SubscribeEvent
   public void onLevelTickPost(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
      TickEvents.END_LEVEL.post().handle(event.getLevel());
   }

   @SubscribeEvent
   public void onStartTracking(StartTracking event) {
      PlayerEvents.START_TRACKING_ENTITY.post().handle(event.getTarget(), event.getEntity());
   }

   @SubscribeEvent
   public void onStartTracking(StopTracking event) {
      PlayerEvents.END_TRACKING_ENTITY.post().handle(event.getTarget(), event.getEntity());
   }

   @SubscribeEvent
   public void onEntityJoinLevel(EntityJoinLevelEvent event) {
      EntityEvents.JOIN_LEVEL.post().handle(event.getEntity(), event.getLevel(), event.loadedFromDisk());
   }

   @SubscribeEvent
   public void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
      EntityEvents.LEAVE_LEVEL.post().handle(event.getEntity(), event.getLevel());
   }

   @SubscribeEvent
   public void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
      PlayerEvents.CHANGE_DIMENSION.post().handle(event.getEntity(), event.getFrom(), event.getTo());
   }

   @SubscribeEvent
   public void onPlayerRespawn(Clone event) {
      PlayerEvents.COPY.post().handle(event.getOriginal(), event.getEntity(), !event.isWasDeath());
   }

   @SubscribeEvent
   public void onPlayerRespawn(PlayerRespawnEvent event) {
      PlayerEvents.RESPAWN.post().handle(event.getEntity(), event.isEndConquered());
   }

   @SubscribeEvent
   public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      PlayerEvents.LOGGED_IN.post().handle(event.getEntity());
   }

   @SubscribeEvent
   public void onPlayerLoggedIn(PlayerLoggedOutEvent event) {
      PlayerEvents.LOGGED_OUT.post().handle(event.getEntity());
   }

   @SubscribeEvent
   public void onPickupItem(net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Pre event) {
      if (PlayerEvents.PICKUP_ITEM.post().handle(event.getPlayer(), event.getItemEntity())) {
         event.setCanPickup(TriState.FALSE);
      }
   }

   @SubscribeEvent
   public void onCraftItem(ItemCraftedEvent event) {
      PlayerEvents.CRAFT_ITEM.post().handle(event.getEntity(), event.getCrafting(), event.getInventory());
   }

   @SubscribeEvent
   public void onLivingEntityDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof Player player && PlayerEvents.DEATH.post().handle(player, event.getSource())) {
         event.setCanceled(true);
      }

      if (EntityEvents.LIVING_ENTITY_DEATH.post().handle(event.getEntity(), event.getSource())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onPlayerPickupExp(PickupXp event) {
      if (PlayerEvents.PICKUP_EXPERIENCE.post().handle(event.getEntity(), event.getOrb())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onLivingTick(net.neoforged.neoforge.event.tick.EntityTickEvent.Pre event) {
      if (event.getEntity() instanceof LivingEntity living) {
         TickEvents.START_LIVING_ENTITY.post().handle(living);
      }
   }

   @SubscribeEvent
   public void onPlayerTickPre(net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre event) {
      TickEvents.START_PLAYER.post().handle(event.getEntity());
   }

   @SubscribeEvent
   public void onPlayerTickPost(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
      TickEvents.END_PLAYER.post().handle(event.getEntity());
   }

   @SubscribeEvent
   public void onServerStarting(ServerAboutToStartEvent event) {
      ServerEvents.STARTING.post().handle(event.getServer());
   }

   @SubscribeEvent
   public void onServerStarted(ServerStartedEvent event) {
      ServerEvents.STARTED.post().handle(event.getServer());
   }

   @SubscribeEvent
   public void onServerStopping(ServerStoppingEvent event) {
      ServerEvents.STOPPING.post().handle(event.getServer());
   }

   @SubscribeEvent
   public void onServerStopped(ServerStoppedEvent event) {
      ServerEvents.STOPPED.post().handle(event.getServer());
   }

   @SubscribeEvent
   public void onShuttingDown(GameShuttingDownEvent event) {
      if (FrameworkAPI.getEnvironment().isClient()) {
         ConfigWatcher.get().stop();
      }
   }
}
