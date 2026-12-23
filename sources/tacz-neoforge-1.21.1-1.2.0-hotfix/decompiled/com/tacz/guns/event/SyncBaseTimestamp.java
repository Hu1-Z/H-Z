package com.tacz.guns.event;

import com.tacz.guns.network.message.ServerMessageSyncBaseTimestamp;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber
public class SyncBaseTimestamp {
   @SubscribeEvent
   public static void onPlayerJoinWorld(EntityJoinLevelEvent event) {
      if (event.getEntity() instanceof Player player && !event.getLevel().isClientSide()) {
         PacketDistributor.sendToPlayer((ServerPlayer)player, ServerMessageSyncBaseTimestamp.INSTANCE, new CustomPacketPayload[0]);
      }
   }
}
