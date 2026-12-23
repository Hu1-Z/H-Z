package com.moulberry.axiom.packets;

import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.AxiomServer;
import com.moulberry.axiom.restrictions.AxiomPermission;
import java.util.LinkedHashMap;
import java.util.function.Function;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.class_8710;
import net.minecraft.class_8710.class_9154;
import net.minecraft.server.MinecraftServer;

public interface AxiomServerboundPacket extends class_8710 {
   int API_VERSION = 10;
   LinkedHashMap<class_2960, Function<class_2540, AxiomServerboundPacket>> REGISTERED = new LinkedHashMap<>();

   class_2960 id();

   void write(class_2540 var1);

   void handle(MinecraftServer var1, class_3222 var2);

   default boolean useTunnel() {
      return false;
   }

   default void send() {
      AxiomClient.send(this);
   }

   static boolean canUseAxiom(class_3222 player, AxiomPermission axiomPermission) {
      return AxiomServer.canUseAxiom(player, axiomPermission);
   }

   default class_9154<? extends class_8710> method_56479() {
      return new class_9154(this.id());
   }

   static <T extends AxiomServerboundPacket> void register(class_2960 identifier, Function<class_2540, T> decoder) {
      REGISTERED.put(identifier, decoder);
      PayloadTypeRegistry.playC2S().register(new class_9154(identifier), class_8710.method_56484(AxiomServerboundPacket::write, decoder::apply));
      ServerPlayNetworking.registerGlobalReceiver(
         new class_9154(identifier), (payload, context) -> payload.handle(context.player().method_5682(), context.player())
      );
   }
}
