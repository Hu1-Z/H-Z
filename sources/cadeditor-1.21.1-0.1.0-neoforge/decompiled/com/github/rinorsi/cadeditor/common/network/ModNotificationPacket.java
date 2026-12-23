package com.github.rinorsi.cadeditor.common.network;

public final class ModNotificationPacket {
   public record Client() {
      public static final ModNotificationPacket.Client INSTANCE = new ModNotificationPacket.Client();
      public static final PacketSerializer<ModNotificationPacket.Client> SERIALIZER = PacketSerializer.empty(INSTANCE);
   }

   public record Server() {
      public static final ModNotificationPacket.Server INSTANCE = new ModNotificationPacket.Server();
      public static final PacketSerializer<ModNotificationPacket.Server> SERIALIZER = PacketSerializer.empty(INSTANCE);
   }
}
