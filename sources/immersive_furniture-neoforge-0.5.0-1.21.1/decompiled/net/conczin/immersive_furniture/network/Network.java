package net.conczin.immersive_furniture.network;

import net.conczin.immersive_furniture.network.c2s.CraftRequest;
import net.conczin.immersive_furniture.network.c2s.FurnitureDataRequest;
import net.conczin.immersive_furniture.network.c2s.MalletRequest;
import net.conczin.immersive_furniture.network.s2c.FurnitureDataResponse;
import net.conczin.immersive_furniture.network.s2c.FurnitureInteractMessage;
import net.conczin.immersive_furniture.network.s2c.FurnitureRegistryMessage;
import net.conczin.immersive_furniture.network.s2c.PoseOffsetMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class Network {
   private static Network.Sender sender;
   private static Network.ClientSender clientSender;

   public static void registerSender(Network.Sender sender) {
      Network.sender = sender;
   }

   public static void registerClientSender(Network.ClientSender clientSender) {
      Network.clientSender = clientSender;
   }

   public static void sendToServer(ImmersivePayload payload) {
      clientSender.sendToServer(payload);
   }

   public static void sendToPlayer(ImmersivePayload payload, ServerPlayer player) {
      sender.sendToPlayer(player, payload);
   }

   public static void sendToAllPlayers(MinecraftServer server, ImmersivePayload payload) {
      server.getPlayerList().getPlayers().forEach(p -> sendToPlayer(payload, p));
   }

   public static void register(Network.Registrar c) {
      c.register(CraftRequest.TYPE, CraftRequest.STREAM_CODEC, true);
      c.register(FurnitureDataRequest.TYPE, FurnitureDataRequest.STREAM_CODEC, true);
      c.register(MalletRequest.TYPE, MalletRequest.STREAM_CODEC, true);
      c.register(FurnitureDataResponse.TYPE, FurnitureDataResponse.STREAM_CODEC, false);
      c.register(FurnitureInteractMessage.TYPE, FurnitureInteractMessage.STREAM_CODEC, false);
      c.register(FurnitureRegistryMessage.TYPE, FurnitureRegistryMessage.STREAM_CODEC, false);
      c.register(PoseOffsetMessage.TYPE, PoseOffsetMessage.STREAM_CODEC, false);
   }

   public interface ClientSender {
      void sendToServer(ImmersivePayload var1);
   }

   public interface Registrar {
      <T extends ImmersivePayload> void register(Type<T> var1, StreamCodec<FriendlyByteBuf, T> var2, boolean var3);
   }

   public interface Sender {
      void sendToPlayer(ServerPlayer var1, ImmersivePayload var2);
   }
}
