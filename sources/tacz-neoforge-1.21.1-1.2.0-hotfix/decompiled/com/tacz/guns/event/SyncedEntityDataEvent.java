package com.tacz.guns.event;

import com.tacz.guns.entity.sync.core.DataEntry;
import com.tacz.guns.entity.sync.core.DataHolder;
import com.tacz.guns.entity.sync.core.SyncedDataKey;
import com.tacz.guns.entity.sync.core.SyncedEntityData;
import com.tacz.guns.network.message.ServerMessageUpdateEntityData;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber
public final class SyncedEntityDataEvent {
   @SubscribeEvent
   public static void onStartTracking(StartTracking event) {
      if (!event.getEntity().level().isClientSide()) {
         Entity entity = event.getTarget();
         DataHolder holder = SyncedEntityData.instance().getDataHolder(entity);
         if (holder != null) {
            List<DataEntry<?, ?>> entries = holder.gatherAll();
            entries.removeIf(entry -> !entry.getKey().syncMode().isTracking());
            if (!entries.isEmpty()) {
               PacketDistributor.sendToPlayer(
                  (ServerPlayer)event.getEntity(), new ServerMessageUpdateEntityData(entity.getId(), entries), new CustomPacketPayload[0]
               );
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerJoinWorld(EntityJoinLevelEvent event) {
      if (event.getEntity() instanceof Player player && !event.getLevel().isClientSide()) {
         DataHolder holder = SyncedEntityData.instance().getDataHolder(player);
         if (holder != null) {
            List<DataEntry<?, ?>> entries = holder.gatherAll();
            if (!entries.isEmpty()) {
               PacketDistributor.sendToPlayer(
                  (ServerPlayer)event.getEntity(), new ServerMessageUpdateEntityData(player.getId(), entries), new CustomPacketPayload[0]
               );
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerClone(Clone event) {
      Player original = event.getOriginal();
      DataHolder oldHolder = SyncedEntityData.instance().getDataHolder(original);
      if (oldHolder != null) {
         Player player = event.getEntity();
         DataHolder newHolder = SyncedEntityData.instance().getDataHolder(player);
         if (newHolder != null) {
            Map<SyncedDataKey<?, ?>, DataEntry<?, ?>> dataMap = new HashMap<>(oldHolder.dataMap);
            if (event.isWasDeath()) {
               dataMap.entrySet().removeIf(entry -> !entry.getKey().persistent());
            }

            newHolder.dataMap = dataMap;
         }
      }
   }

   @SubscribeEvent
   public static void onServerTick(Post event) {
      SyncedEntityData instance = SyncedEntityData.instance();
      if (instance.isDirty()) {
         List<Entity> dirtyEntities = instance.getDirtyEntities();
         if (dirtyEntities.isEmpty()) {
            instance.setDirty(false);
         } else {
            for (Entity entity : dirtyEntities) {
               DataHolder holder = instance.getDataHolder(entity);
               if (holder != null && holder.isDirty()) {
                  List<DataEntry<?, ?>> entries = holder.gatherDirty();
                  if (!entries.isEmpty()) {
                     List<DataEntry<?, ?>> selfEntries = entries.stream().filter(entry -> entry.getKey().syncMode().isSelf()).collect(Collectors.toList());
                     if (!selfEntries.isEmpty() && entity instanceof ServerPlayer) {
                        PacketDistributor.sendToPlayer(
                           (ServerPlayer)entity, new ServerMessageUpdateEntityData(entity.getId(), selfEntries), new CustomPacketPayload[0]
                        );
                     }

                     List<DataEntry<?, ?>> trackingEntries = entries.stream()
                        .filter(entry -> entry.getKey().syncMode().isTracking())
                        .collect(Collectors.toList());
                     if (!trackingEntries.isEmpty()) {
                        PacketDistributor.sendToPlayersTrackingEntity(
                           entity, new ServerMessageUpdateEntityData(entity.getId(), trackingEntries), new CustomPacketPayload[0]
                        );
                     }

                     holder.clean();
                  }
               }
            }

            dirtyEntities.clear();
            instance.setDirty(false);
         }
      }
   }
}
