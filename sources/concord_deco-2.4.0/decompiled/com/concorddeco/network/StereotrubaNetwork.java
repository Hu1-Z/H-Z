package com.concorddeco.network;

import com.concorddeco.block.entity.Sight;
import com.concorddeco.platform.Channel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public final class StereotrubaNetwork {
   private static final String PROTOCOL = "1";
   private static final Channel CHANNEL = Channel.create("stereotruba", "1");
   private static final double REACH = 4.0;

   private StereotrubaNetwork() {
   }

   public static void register() {
      CHANNEL.toServer(StereotrubaNetwork.Aim.class, StereotrubaNetwork.Aim::encode, StereotrubaNetwork.Aim::decode, StereotrubaNetwork.Aim::handle);
   }

   public static void aim(BlockPos pos, float azimuth, float pitch) {
      CHANNEL.sendToServer(new StereotrubaNetwork.Aim(pos, azimuth, pitch));
   }

   private record Aim(BlockPos pos, float azimuth, float pitch) {
      private static void encode(StereotrubaNetwork.Aim message, FriendlyByteBuf buffer) {
         buffer.writeBlockPos(message.pos);
         buffer.writeFloat(message.azimuth);
         buffer.writeFloat(message.pitch);
      }

      private static StereotrubaNetwork.Aim decode(FriendlyByteBuf buffer) {
         return new StereotrubaNetwork.Aim(buffer.readBlockPos(), buffer.readFloat(), buffer.readFloat());
      }

      private static void handle(StereotrubaNetwork.Aim message, ServerPlayer player) {
         if (player != null
            && Float.isFinite(message.azimuth)
            && Float.isFinite(message.pitch)
            && player.level().isLoaded(message.pos)
            && player.level().getBlockEntity(message.pos) instanceof Sight sight
            && !(player.getEyePosition().distanceToSqr(sight.standPosition()) > 16.0)) {
            sight.aimAt(message.azimuth, message.pitch);
         }
      }
   }
}
