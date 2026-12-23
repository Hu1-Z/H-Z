package com.moulberry.axiom.packets;

import com.moulberry.axiom.ClientEvents;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;

public class AxiomClientboundHello implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:hello");
   private final long handshakeId;

   public AxiomClientboundHello(long handshakeId) {
      this.handshakeId = handshakeId;
   }

   public AxiomClientboundHello(class_2540 friendlyByteBuf) {
      this.handshakeId = friendlyByteBuf.readLong();
      if (friendlyByteBuf.readerIndex() < friendlyByteBuf.writerIndex()) {
         friendlyByteBuf.method_52988(friendlyByteBuf.writerIndex());
      }
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_52974(this.handshakeId);
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      ClientEvents.handshake(this.handshakeId);
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundHello::new);
   }
}
