package com.concorddeco.network;

import com.concorddeco.client.clutter.ClutterClient;
import com.concorddeco.clutter.Decal;
import com.concorddeco.platform.Channel;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;

public final class ClutterNetwork {
   private static final String PROTOCOL = "1";
   private static final Channel CHANNEL = Channel.create("clutter", "1");

   private ClutterNetwork() {
   }

   public static void register() {
      CHANNEL.toClient(
         ClutterNetwork.ChunkClutter.class, ClutterNetwork.ChunkClutter::encode, ClutterNetwork.ChunkClutter::decode, ClutterNetwork.ChunkClutter::handle
      );
   }

   public static void sendChunk(ServerPlayer player, ChunkPos chunk, List<Decal> decals) {
      CHANNEL.sendToPlayer(player, new ClutterNetwork.ChunkClutter(chunk.toLong(), List.copyOf(decals)));
   }

   public static void sendChunk(LevelChunk chunk, List<Decal> decals) {
      CHANNEL.sendToTracking(chunk, new ClutterNetwork.ChunkClutter(chunk.getPos().toLong(), List.copyOf(decals)));
   }

   public static void forget(ServerPlayer player, ChunkPos chunk) {
      sendChunk(player, chunk, List.of());
   }

   private record ChunkClutter(long chunk, List<Decal> decals) {
      private static void encode(ClutterNetwork.ChunkClutter message, FriendlyByteBuf buffer) {
         buffer.writeLong(message.chunk);
         buffer.writeVarInt(message.decals.size());
         message.decals.forEach(decal -> decal.write(buffer));
      }

      private static ClutterNetwork.ChunkClutter decode(FriendlyByteBuf buffer) {
         long chunk = buffer.readLong();
         int count = buffer.readVarInt();
         List<Decal> decals = new ArrayList<>(count);

         for (int i = 0; i < count; i++) {
            decals.add(Decal.read(buffer));
         }

         return new ClutterNetwork.ChunkClutter(chunk, decals);
      }

      private static void handle(ClutterNetwork.ChunkClutter message, ServerPlayer sender) {
         ClutterClient.setChunk(message.chunk, message.decals);
      }
   }
}
