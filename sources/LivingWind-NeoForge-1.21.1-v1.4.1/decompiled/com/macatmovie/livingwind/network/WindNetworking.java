package com.macatmovie.livingwind.network;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.compat.CreateAtmosphericsWindCompat;
import com.macatmovie.livingwind.compat.SimpleCloudsWindCompat;
import com.macatmovie.livingwind.wind.BeyondEndWindCompat;
import com.macatmovie.livingwind.wind.WindDimensionBlacklist;
import com.macatmovie.livingwind.wind.WindSnapshot;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class WindNetworking {
   private WindNetworking() {
   }

   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("7");
      registrar.playToClient(WindSyncPayload.TYPE, WindSyncPayload.STREAM_CODEC, (payload, context) -> {
         ClientWindState.accept(payload);
         ClientWindState.setHighSeasWindEnabled(payload.highSeasWindEnabled());
         CreateAtmosphericsWindCompat.onWindSync(payload);
      });
   }

   private static WindSnapshot withLocalWeather(ServerPlayer player, WindSnapshot snapshot) {
      return ModList.get().isLoaded("simpleclouds") ? SimpleCloudsWindCompat.atPlayer(player, snapshot) : snapshot;
   }

   public static void sendToLevel(ServerLevel level, WindSnapshot snapshot) {
      for (ServerPlayer player : level.players()) {
         sendToPlayer(player, snapshot);
      }
   }

   public static void sendToPlayer(ServerPlayer player, WindSnapshot snapshot) {
      boolean blocked = WindDimensionBlacklist.contains(player.serverLevel());
      WindSnapshot effective = blocked
         ? WindDimensionBlacklist.calm(player.serverLevel().getGameTime())
         : (
            BeyondEndWindCompat.scopedEnd(player.serverLevel())
               ? WindApi.getAt(player.serverLevel(), player.blockPosition())
               : withLocalWeather(player, snapshot)
         );
      PacketDistributor.sendToPlayer(player, WindSyncPayload.from(effective, blocked), new CustomPacketPayload[0]);
   }
}
