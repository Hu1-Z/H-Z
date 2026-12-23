package com.concorddeco.network;

import com.concorddeco.camonet.CamoNetData;
import com.concorddeco.camonet.DrapedNet;
import com.concorddeco.client.camonet.CamoNetClient;
import com.concorddeco.platform.Channel;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = "concord_deco")
public final class CamoNetNetwork {
   private static final String PROTOCOL = "1";
   private static final Channel CHANNEL = Channel.create("camo_net", "1");

   private CamoNetNetwork() {
   }

   public static void register() {
      CHANNEL.toClient(CamoNetNetwork.Nets.class, CamoNetNetwork.Nets::encode, CamoNetNetwork.Nets::decode, CamoNetNetwork.Nets::handle);
   }

   public static void sendAll(ServerLevel level, List<DrapedNet> nets) {
      CHANNEL.sendToDimension(level, new CamoNetNetwork.Nets(nets));
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && event.getLevel() instanceof ServerLevel level) {
         CHANNEL.sendToPlayer(player, new CamoNetNetwork.Nets(CamoNetData.get(level).nets()));
      }
   }

   private record Nets(List<DrapedNet> nets) {
      private static void encode(CamoNetNetwork.Nets message, FriendlyByteBuf buffer) {
         buffer.writeVarInt(message.nets.size());
         message.nets.forEach(net -> net.write(buffer));
      }

      private static CamoNetNetwork.Nets decode(FriendlyByteBuf buffer) {
         int count = buffer.readVarInt();
         List<DrapedNet> nets = new ArrayList<>(count);

         for (int i = 0; i < count; i++) {
            nets.add(DrapedNet.read(buffer));
         }

         return new CamoNetNetwork.Nets(nets);
      }

      private static void handle(CamoNetNetwork.Nets message, ServerPlayer sender) {
         CamoNetClient.setNets(message.nets);
      }
   }
}
