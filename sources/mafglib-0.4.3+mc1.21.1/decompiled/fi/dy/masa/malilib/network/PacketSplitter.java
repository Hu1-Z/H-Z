package fi.dy.masa.malilib.network;

import io.netty.buffer.Unpooled;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public class PacketSplitter {
   public static final int MAX_TOTAL_PER_PACKET_S2C = 1048576;
   public static final int MAX_PAYLOAD_PER_PACKET_S2C = 1048571;
   public static final int MAX_TOTAL_PER_PACKET_C2S = 32767;
   public static final int MAX_PAYLOAD_PER_PACKET_C2S = 32762;
   public static final int DEFAULT_MAX_RECEIVE_SIZE_C2S = 1048576;
   public static final int DEFAULT_MAX_RECEIVE_SIZE_S2C = 67108864;
   private static final Map<Long, PacketSplitter.ReadingSession> READING_SESSIONS = new HashMap<>();

   public static <T extends CustomPacketPayload> boolean send(IPluginClientPlayHandler<T> handler, FriendlyByteBuf packet, ClientPacketListener networkHandler) {
      return send(handler, packet, 32762, networkHandler);
   }

   private static <T extends CustomPacketPayload> boolean send(
      IPluginClientPlayHandler<T> handler, FriendlyByteBuf packet, int payloadLimit, ClientPacketListener networkHandler
   ) {
      int len = packet.writerIndex();
      packet.resetReaderIndex();
      int offset = 0;

      while (offset < len) {
         int thisLen = Math.min(len - offset, payloadLimit);
         FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer(thisLen));
         buf.resetWriterIndex();
         if (offset == 0) {
            buf.writeVarInt(len);
         }

         buf.writeBytes(packet, thisLen);
         handler.encodeWithSplitter(buf, networkHandler);
         offset += payloadLimit;
      }

      packet.release();
      return true;
   }

   public static <T extends CustomPacketPayload> FriendlyByteBuf receive(IPluginClientPlayHandler<T> handler, long key, FriendlyByteBuf buf) {
      return receive(handler.getPayloadChannel(), key, buf, 67108864);
   }

   @Nullable
   private static FriendlyByteBuf receive(ResourceLocation channel, long key, FriendlyByteBuf buf, int maxLength) {
      return READING_SESSIONS.computeIfAbsent(key, PacketSplitter.ReadingSession::new).receive(buf, maxLength);
   }

   private static class ReadingSession {
      private final long key;
      private int expectedSize = -1;
      private FriendlyByteBuf received;

      private ReadingSession(long key) {
         this.key = key;
      }

      @Nullable
      private FriendlyByteBuf receive(FriendlyByteBuf data, int maxLength) {
         data.readerIndex(0);
         if (this.expectedSize < 0) {
            this.expectedSize = data.readVarInt();
            if (this.expectedSize > maxLength) {
               throw new IllegalArgumentException("Payload too large");
            }

            this.received = new FriendlyByteBuf(Unpooled.buffer(this.expectedSize));
         }

         this.received.writeBytes(data.readBytes(data.readableBytes()));
         if (this.received.writerIndex() >= this.expectedSize) {
            PacketSplitter.READING_SESSIONS.remove(this.key);
            return this.received;
         } else {
            return null;
         }
      }
   }
}
