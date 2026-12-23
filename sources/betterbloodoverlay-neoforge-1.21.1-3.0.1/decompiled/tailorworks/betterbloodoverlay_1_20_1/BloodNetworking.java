package tailorworks.betterbloodoverlay_1_20_1;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class BloodNetworking {
   private static final String PROTOCOL = "3";
   private static final double DECAL_RADIUS = 64.0;

   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar r = event.registrar("3").optional();
      r.playToClient(WoundPacket.TYPE, WoundPacket.STREAM_CODEC.cast(), WoundPacket::handle);
      r.playToClient(BulletHolePacket.TYPE, BulletHolePacket.STREAM_CODEC.cast(), BulletHolePacket::handle);
      r.playToClient(DeathGorePacket.TYPE, DeathGorePacket.STREAM_CODEC.cast(), DeathGorePacket::handle);
      r.playToClient(GoreFeedbackPacket.TYPE, GoreFeedbackPacket.STREAM_CODEC.cast(), GoreFeedbackPacket::handle);
      r.playToClient(CleanPacket.TYPE, CleanPacket.STREAM_CODEC.cast(), (p, ctx) -> CleanPacket.handle(p, ctx));
   }

   public static void sendToTracking(LivingEntity entity, WoundPacket packet) {
      PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, packet, new CustomPacketPayload[0]);
   }

   public static void sendToPlayer(ServerPlayer player, WoundPacket packet) {
      PacketDistributor.sendToPlayer(player, packet, new CustomPacketPayload[0]);
   }

   public static void sendToOnePlayer(ServerPlayer player, Object packet) {
      PacketDistributor.sendToPlayer(player, (CustomPacketPayload)packet, new CustomPacketPayload[0]);
   }

   public static void sendNear(ServerLevel level, Vec3 pos, Object packet) {
      PacketDistributor.sendToPlayersNear(level, null, pos.x, pos.y, pos.z, 64.0, (CustomPacketPayload)packet, new CustomPacketPayload[0]);
   }
}
