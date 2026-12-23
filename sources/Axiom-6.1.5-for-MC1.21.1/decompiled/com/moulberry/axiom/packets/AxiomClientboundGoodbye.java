package com.moulberry.axiom.packets;

import com.moulberry.axiom.ClientEvents;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;

public class AxiomClientboundGoodbye implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:goodbye");
   private final String message;

   public AxiomClientboundGoodbye(String message) {
      this.message = message;
   }

   public AxiomClientboundGoodbye(class_2540 friendlyByteBuf) {
      this.message = friendlyByteBuf.method_19772();
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10814(this.message);
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      ClientEvents.serverAxiomDisabledMessage(this.message);
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundGoodbye::new);
   }
}
