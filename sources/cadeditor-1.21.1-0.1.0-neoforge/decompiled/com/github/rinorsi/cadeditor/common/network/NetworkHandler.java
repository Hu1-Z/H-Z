package com.github.rinorsi.cadeditor.common.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public abstract class NetworkHandler<P> {
   private static int count;
   private final Class<P> type;
   private final ResourceLocation location;
   private final int id;
   private final PacketSerializer<P> serializer;

   protected NetworkHandler(Class<P> type, String location, PacketSerializer<P> serializer) {
      this.type = type;
      this.location = ResourceLocation.parse(location);
      this.id = count++;
      this.serializer = serializer;
   }

   public Class<P> getType() {
      return this.type;
   }

   public ResourceLocation getLocation() {
      return this.location;
   }

   public int getId() {
      return this.id;
   }

   public PacketSerializer<P> getSerializer() {
      return this.serializer;
   }

   public static class Client<P> extends NetworkHandler<P> {
      private final NetworkHandler.Client.ClientPacketHandler<P> packetHandler;

      public Client(Class<P> type, String location, PacketSerializer<P> serializer, NetworkHandler.Client.ClientPacketHandler<P> packetHandler) {
         super(type, location, serializer);
         this.packetHandler = packetHandler;
      }

      public NetworkHandler.Client.ClientPacketHandler<P> getPacketHandler() {
         return this.packetHandler;
      }

      @FunctionalInterface
      public interface ClientPacketHandler<P> {
         void handle(P var1);
      }
   }

   public static class Server<P> extends NetworkHandler<P> {
      private final NetworkHandler.Server.ServerPacketHandler<P> packetHandler;

      public Server(Class<P> type, String location, PacketSerializer<P> serializer, NetworkHandler.Server.ServerPacketHandler<P> packetHandler) {
         super(type, location, serializer);
         this.packetHandler = packetHandler;
      }

      public NetworkHandler.Server.ServerPacketHandler<P> getPacketHandler() {
         return this.packetHandler;
      }

      @FunctionalInterface
      public interface ServerPacketHandler<P> {
         void handle(ServerPlayer var1, P var2);
      }
   }
}
