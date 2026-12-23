package com.moulberry.axiom.packets;

import com.moulberry.axiom.AxiomServer;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.utils.DFUHelper;
import net.minecraft.class_124;
import net.minecraft.class_155;
import net.minecraft.class_2540;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundHello implements AxiomServerboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:hello");
   private final int apiVersion;
   private final int dataVersion;
   private final int protocolVersion;
   private final long handshakeId;

   public AxiomServerboundHello(int apiVersion, int dataVersion, int protocolVersion, long handshakeId) {
      this.apiVersion = apiVersion;
      this.dataVersion = dataVersion;
      this.protocolVersion = protocolVersion;
      this.handshakeId = handshakeId;
   }

   public AxiomServerboundHello(class_2540 friendlyByteBuf) {
      this.apiVersion = friendlyByteBuf.method_10816();
      if (this.apiVersion != 10) {
         this.dataVersion = 0;
         this.protocolVersion = 0;
         this.handshakeId = 0L;
         friendlyByteBuf.method_52988(friendlyByteBuf.writerIndex());
      } else {
         this.dataVersion = friendlyByteBuf.method_10816();
         this.protocolVersion = friendlyByteBuf.method_10816();
         this.handshakeId = friendlyByteBuf.readLong();
      }
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10804(this.apiVersion);
      friendlyByteBuf.method_10804(this.dataVersion);
      friendlyByteBuf.method_10804(this.protocolVersion);
      friendlyByteBuf.method_52974(this.handshakeId);
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (this.apiVersion != 10) {
         String message = "Unsupported Axiom API Version. Server supports 10, while client is " + this.apiVersion;
         player.method_43496(class_2561.method_43470(message).method_27692(class_124.field_1061));
         new AxiomClientboundGoodbye(message).send(player);
      } else {
         boolean validHandshake = AxiomServer.acceptHandshake(player, this.handshakeId);
         if (!validHandshake) {
            new AxiomClientboundGoodbye("Invalid handshake ID: " + this.handshakeId).send(player);
         } else if (!AxiomServer.hasPermission(player, AxiomPermission.USE)) {
            new AxiomClientboundGoodbye("Missing axiom.use permission").send(player);
         } else if (this.protocolVersion != class_155.method_31372()) {
            int serverDataVersion = DFUHelper.DATA_VERSION;
            String message = "Axiom: Incompatible data version detected (client "
               + this.dataVersion
               + ", server "
               + serverDataVersion
               + "), are you using ViaVersion?";
            player.method_43496(class_2561.method_43470(message).method_27692(class_124.field_1061));
            new AxiomClientboundGoodbye(message).send(player);
         } else {
            AxiomServer.onAxiomActive(server, player);
         }
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundHello::new);
   }
}
