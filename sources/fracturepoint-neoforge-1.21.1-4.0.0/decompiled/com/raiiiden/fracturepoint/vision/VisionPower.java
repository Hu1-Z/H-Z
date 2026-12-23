package com.raiiiden.fracturepoint.vision;

import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.item.BatteryItem;
import com.raiiiden.fracturepoint.network.FPNetwork;
import com.raiiiden.fracturepoint.pack.GoggleDefinition;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber(modid = "fracturepoint")
public final class VisionPower {
   private static final int DRAIN_INTERVAL = 20;
   private static final Map<UUID, VisionPower.Session> SESSIONS = new HashMap<>();

   private VisionPower() {
   }

   public static void setActive(ServerPlayer player, boolean active) {
      if (!active) {
         stop(player, false);
      } else {
         ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
         if (!GoggleMount.isPowered(helmet)) {
            FPNetwork.sendVisionOff(player);
         } else {
            ItemStack battery = GoggleMount.battery(helmet);
            SESSIONS.put(player.getUUID(), new VisionPower.Session(helmet, battery.isEmpty() ? 0 : BatteryItem.energy(battery)));
            FPNetwork.sendVisionState(player, true);
         }
      }
   }

   public static boolean isActive(ServerPlayer player) {
      return SESSIONS.containsKey(player.getUUID());
   }

   public static void stop(ServerPlayer player, boolean notifyClient) {
      VisionPower.Session session = SESSIONS.remove(player.getUUID());
      if (session != null) {
         flush(session);
         if (notifyClient) {
            FPNetwork.sendVisionOff(player);
         }

         if (!player.hasDisconnected()) {
            FPNetwork.sendVisionState(player, false);
         }
      }
   }

   private static void flush(VisionPower.Session session) {
      if (GoggleMount.hasBattery(session.helmet)) {
         GoggleMount.setBatteryEnergy(session.helmet, session.energy);
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(Post event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         VisionPower.Session session = SESSIONS.get(player.getUUID());
         if (session != null) {
            ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
            GoggleDefinition goggles = GoggleMount.gogglesDefinition(helmet);
            if (helmet != session.helmet || goggles == null) {
               stop(player, true);
            } else if (goggles.requiresBattery() && player.tickCount % 20 == 0) {
               if (!GoggleMount.hasBattery(helmet)) {
                  stop(player, true);
               } else {
                  session.energy = Math.max(0, session.energy - goggles.batteryDrain());
                  FPNetwork.sendBatteryLevel(player, session.energy);
                  if (session.energy <= 0) {
                     stop(player, true);
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onStartTracking(StartTracking event) {
      if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer tracker && isActive(target)) {
         FPNetwork.sendVisionState(tracker, target, true);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         stop(player, false);
      }
   }

   @SubscribeEvent
   public static void onDimensionChange(PlayerChangedDimensionEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         stop(player, true);
      }
   }

   @SubscribeEvent
   public static void onClone(Clone event) {
      VisionPower.Session session = SESSIONS.remove(event.getOriginal().getUUID());
      if (session != null) {
         flush(session);
      }
   }

   private static final class Session {
      final ItemStack helmet;
      int energy;

      Session(ItemStack helmet, int energy) {
         this.helmet = helmet;
         this.energy = energy;
      }
   }
}
