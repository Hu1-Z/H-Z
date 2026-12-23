package com.concorddeco.network;

import com.concorddeco.client.dugout.DugoutClient;
import com.concorddeco.dugout.Lining;
import com.concorddeco.platform.Channel;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;

public final class DugoutNetwork {
   private static final String PROTOCOL = "1";
   private static final Channel CHANNEL = Channel.create("dugout", "1");

   private DugoutNetwork() {
   }

   public static void register() {
      CHANNEL.toClient(
         DugoutNetwork.ChunkLinings.class, DugoutNetwork.ChunkLinings::encode, DugoutNetwork.ChunkLinings::decode, DugoutNetwork.ChunkLinings::handle
      );
   }

   public static void sendChunk(ServerPlayer player, ChunkPos chunk, List<Lining> linings) {
      CHANNEL.sendToPlayer(player, new DugoutNetwork.ChunkLinings(chunk.toLong(), List.copyOf(linings)));
   }

   public static void sendChunk(LevelChunk chunk, List<Lining> linings) {
      CHANNEL.sendToTracking(chunk, new DugoutNetwork.ChunkLinings(chunk.getPos().toLong(), List.copyOf(linings)));
   }

   public static void forget(ServerPlayer player, ChunkPos chunk) {
      sendChunk(player, chunk, List.of());
   }

   private record ChunkLinings(long chunk, List<Lining> linings) {
      private static void encode(DugoutNetwork.ChunkLinings message, FriendlyByteBuf buffer) {
         buffer.writeLong(message.chunk);
         buffer.writeVarInt(message.linings.size());
         message.linings.forEach(lining -> lining.write(buffer));
      }

      private static DugoutNetwork.ChunkLinings decode(FriendlyByteBuf buffer) {
         long chunk = buffer.readLong();
         int count = buffer.readVarInt();
         List<Lining> linings = new ArrayList<>(count);

         for (int i = 0; i < count; i++) {
            linings.add(Lining.read(buffer));
         }

         return new DugoutNetwork.ChunkLinings(chunk, linings);
      }

      private static void handle(DugoutNetwork.ChunkLinings message, ServerPlayer sender) {
         DugoutClient.setChunk(message.chunk, message.linings);
      }
   }
}
