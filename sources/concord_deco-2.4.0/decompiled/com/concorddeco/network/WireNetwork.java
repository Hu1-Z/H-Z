package com.concorddeco.network;

import com.concorddeco.platform.Channel;
import com.concorddeco.wire.WireCutting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public final class WireNetwork {
   private static final String PROTOCOL = "1";
   private static final Channel CHANNEL = Channel.create("wire", "1");

   private WireNetwork() {
   }

   public static void register() {
      CHANNEL.toServer(WireNetwork.Cut.class, WireNetwork.Cut::encode, WireNetwork.Cut::decode, WireNetwork.Cut::handle);
   }

   public static void startCutting(BlockPos post, int id) {
      CHANNEL.sendToServer(new WireNetwork.Cut(post, id, true));
   }

   public static void stopCutting() {
      CHANNEL.sendToServer(new WireNetwork.Cut(BlockPos.ZERO, 0, false));
   }

   private record Cut(BlockPos post, int id, boolean start) {
      private static void encode(WireNetwork.Cut message, FriendlyByteBuf buffer) {
         buffer.writeBlockPos(message.post);
         buffer.writeInt(message.id);
         buffer.writeBoolean(message.start);
      }

      private static WireNetwork.Cut decode(FriendlyByteBuf buffer) {
         return new WireNetwork.Cut(buffer.readBlockPos(), buffer.readInt(), buffer.readBoolean());
      }

      private static void handle(WireNetwork.Cut message, ServerPlayer player) {
         if (player != null) {
            if (message.start) {
               WireCutting.start(player, message.post, message.id);
            } else {
               WireCutting.stop(player);
            }
         }
      }
   }
}
