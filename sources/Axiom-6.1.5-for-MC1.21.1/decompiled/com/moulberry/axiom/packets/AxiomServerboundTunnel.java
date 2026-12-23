package com.moulberry.axiom.packets;

import com.moulberry.axiom.AxiomServer;
import io.netty.buffer.ByteBufUtil;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundTunnel implements AxiomServerboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:tunnel");
   private final byte[] bytes;
   public static final byte PACKET_FLAG_ZSTD_COMPRESSED = 1;
   public static final byte BUFFER_FLAG_FIRST = 1;
   public static final byte BUFFER_FLAG_LAST = 2;

   public AxiomServerboundTunnel(byte[] bytes) {
      this.bytes = bytes;
   }

   public AxiomServerboundTunnel(class_2540 friendlyByteBuf) {
      this.bytes = ByteBufUtil.getBytes(friendlyByteBuf);
      friendlyByteBuf.method_52988(friendlyByteBuf.writerIndex());
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_52983(this.bytes);
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      AxiomServer.handleTunnelBuffer(server, player, this.bytes);
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundTunnel::new);
   }
}
