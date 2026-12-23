package dev.rilith.swinginglanterns.neoforge.client;

import dev.rilith.swinginglanterns.network.AddonActionPayload;
import dev.rilith.swinginglanterns.registry.AddonActions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;

public final class NeoForgeAddonActionsClient {
   private NeoForgeAddonActionsClient() {
   }

   public static void init(IEventBus gameBus) {
      gameBus.addListener(NeoForgeAddonActionsClient::onLoggingOut);
      AddonActions.installSender((action, blockPos, data) -> {
         ClientPacketListener connection = Minecraft.getInstance().getConnection();
         if (connection == null) {
            return false;
         }

         connection.send(new AddonActionPayload(action, blockPos, data));
         return true;
      });
   }

   private static void onLoggingOut(LoggingOut event) {
      AddonActions.clearServerOffer();
   }
}
