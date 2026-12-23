package com.mrh0.createaddition.network;

import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientPayloadHandler {
   public static void handleObservePayload(ObservePacketPayload pkt, IPayloadContext ctx) {
   }

   public static void handleEnergyNetworkPayload(EnergyNetworkPacketPayload pkt, IPayloadContext ctx) {
      EnergyNetworkPacketPayload.updateClientCache(pkt.pos(), pkt.demand(), pkt.buff());
   }

   public static void handleTimeRemainingPayload(TimeRemainingPacketPayload pkt, IPayloadContext ctx) {
      TimeRemainingPacketPayload.updateClientCache(pkt.timeRemaining());
   }
}
