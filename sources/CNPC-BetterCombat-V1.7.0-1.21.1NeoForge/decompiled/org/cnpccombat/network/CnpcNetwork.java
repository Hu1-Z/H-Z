package org.cnpccombat.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.cnpccombat.logic.AnimationGroupRegistry;

public final class CnpcNetwork {
   private CnpcNetwork() {
   }

   public static void registerPayloads(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("2");
      registrar.playToClient(NpcAttackPayload.TYPE, NpcAttackPayload.STREAM_CODEC, NpcAttackPayload::handle);
      registrar.playToClient(AnimGroupListPayload.TYPE, AnimGroupListPayload.STREAM_CODEC, AnimGroupListPayload::handle);
   }

   public static void sendAttackAnimation(
      Mob mob, String animationId, boolean offHand, boolean twoHanded, float length, float animationUpswing, float damageUpswing
   ) {
      PacketDistributor.sendToPlayersTrackingEntity(
         mob, new NpcAttackPayload(mob.getId(), animationId, offHand, twoHanded, length, animationUpswing, damageUpswing), new CustomPacketPayload[0]
      );
   }

   public static void sendAnimGroups(ServerPlayer player) {
      PacketDistributor.sendToPlayer(player, newAnimGroupPayload(), new CustomPacketPayload[0]);
   }

   public static void broadcastAnimGroups() {
      PacketDistributor.sendToAllPlayers(newAnimGroupPayload(), new CustomPacketPayload[0]);
   }

   private static AnimGroupListPayload newAnimGroupPayload() {
      return new AnimGroupListPayload(AnimationGroupRegistry.exportIds(), AnimationGroupRegistry.exportPoses(), AnimationGroupRegistry.exportTwoHanded());
   }
}
