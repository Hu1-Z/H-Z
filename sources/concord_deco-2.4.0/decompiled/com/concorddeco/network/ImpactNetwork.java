package com.concorddeco.network;

import com.concorddeco.client.impact.ImpactClient;
import com.concorddeco.platform.Channel;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class ImpactNetwork {
   private static final String PROTOCOL = "1";
   private static final Channel CHANNEL = Channel.create("impact", "1");

   private ImpactNetwork() {
   }

   public static void register() {
      CHANNEL.toClient(ImpactNetwork.Impact.class, ImpactNetwork.Impact::encode, ImpactNetwork.Impact::decode, ImpactNetwork.Impact::handle);
   }

   public static void send(ServerLevel level, BlockHitResult hit, boolean cracks) {
      CHANNEL.sendToTracking(level, hit.getBlockPos(), new ImpactNetwork.Impact(hit.getLocation(), hit.getDirection(), cracks, level.random.nextInt()));
   }

   private record Impact(Vec3 at, Direction face, boolean cracks, int seed) {
      private static void encode(ImpactNetwork.Impact message, FriendlyByteBuf buffer) {
         buffer.writeDouble(message.at.x);
         buffer.writeDouble(message.at.y);
         buffer.writeDouble(message.at.z);
         buffer.writeEnum(message.face);
         buffer.writeBoolean(message.cracks);
         buffer.writeInt(message.seed);
      }

      private static ImpactNetwork.Impact decode(FriendlyByteBuf buffer) {
         return new ImpactNetwork.Impact(
            new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()),
            (Direction)buffer.readEnum(Direction.class),
            buffer.readBoolean(),
            buffer.readInt()
         );
      }

      private static void handle(ImpactNetwork.Impact message, ServerPlayer sender) {
         ImpactClient.impact(message.at, message.face, message.cracks, message.seed);
      }
   }
}
