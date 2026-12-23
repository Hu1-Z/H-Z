package com.moulberry.axiom.packets;

import com.moulberry.axiom.ClientEvents;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3222;
import net.minecraft.class_5455;
import net.minecraft.class_8710;
import net.minecraft.class_8710.class_9154;

public interface AxiomClientboundPacket extends class_8710 {
   int API_VERSION = 10;

   class_2960 packetIdentifier();

   void write(class_2540 var1);

   void handle(class_310 var1, class_5455 var2);

   default void send(class_3222 player) {
      ServerPlayNetworking.send(player, this);
   }

   default class_9154<? extends class_8710> method_56479() {
      return new class_9154(this.packetIdentifier());
   }

   static <T extends AxiomClientboundPacket> void register(class_2960 identifier, Function<class_2540, T> decoder) {
      PayloadTypeRegistry.playS2C().register(new class_9154(identifier), class_8710.method_56484(AxiomClientboundPacket::write, decoder::apply));
      if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
         ClientPlayNetworking.registerGlobalReceiver(new class_9154(identifier), (payload, context) -> ClientEvents.clientboundPackets.add(payload));
      }
   }
}
