package dev.rilith.swinginglanterns.neoforge.addon;

import dev.rilith.swinginglanterns.network.AddonActionPayload;
import dev.rilith.swinginglanterns.network.AddonActionServer;
import dev.rilith.swinginglanterns.network.AddonActionsPayload;
import dev.rilith.swinginglanterns.registry.AddonActions;
import java.util.List;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class NeoForgeAddonActions {
   private NeoForgeAddonActions() {
   }

   public static void registerPayloads(PayloadRegistrar registrar) {
      registrar.playToServer(AddonActionPayload.ID, AddonActionPayload.CODEC, (payload, context) -> context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer player) {
            AddonActionServer.handle(player, payload.action(), payload.blockPos(), payload.data());
         }
      }));
      registrar.playToClient(
         AddonActionsPayload.ID, AddonActionsPayload.CODEC, (payload, context) -> context.enqueueWork(() -> AddonActions.onServerOffer(payload.actions()))
      );
   }

   public static void onPlayerJoin(ServerPlayer player) {
      List<String> offer = AddonActionServer.offer();
      if (offer != null && player.connection.hasChannel(AddonActionsPayload.ID)) {
         PacketDistributor.sendToPlayer(player, new AddonActionsPayload(offer), new CustomPacketPayload[0]);
      }
   }
}
