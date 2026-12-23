package com.tryken.trydeas_meleez.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = "trydeas_meleez", bus = Bus.MOD)
public class ModMessages {
   @SubscribeEvent
   public static void registerPayloads(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1.0");
      registrar.playToServer(PacketCraftItemC2S.TYPE, PacketCraftItemC2S.STREAM_CODEC, PacketCraftItemC2S::handle);
      registrar.playToClient(PacketSyncRecipesS2C.TYPE, PacketSyncRecipesS2C.STREAM_CODEC, PacketSyncRecipesS2C::handle);
   }
}
