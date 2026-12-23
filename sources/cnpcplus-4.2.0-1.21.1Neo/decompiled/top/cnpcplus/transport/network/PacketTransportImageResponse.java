package top.cnpcplus.transport.network;

import java.io.ByteArrayOutputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.cnpcplus.transport.TransportKeys;
import top.cnpcplus.transport.client.TransportClientCache;

public class PacketTransportImageResponse implements CustomPacketPayload {
   public static final Type<PacketTransportImageResponse> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "transport_image_response"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketTransportImageResponse> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> packet.encode(buf), PacketTransportImageResponse::decode
   );
   private static final int CHUNK = 32768;
   private static final Map<String, ByteArrayOutputStream> BUFFERS = new ConcurrentHashMap<>();
   private static final Map<String, Integer> NEXT_SEQ = new ConcurrentHashMap<>();
   private final String key;
   private final int seq;
   private final boolean last;
   private final byte[] data;

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public PacketTransportImageResponse(String key, int seq, boolean last, byte[] data) {
      this.key = key;
      this.seq = seq;
      this.last = last;
      this.data = data;
   }

   public static int chunkSize() {
      return 32768;
   }

   public void encode(FriendlyByteBuf buf) {
      buf.writeUtf(this.key, 64);
      buf.writeVarInt(this.seq);
      buf.writeBoolean(this.last);
      buf.writeVarInt(this.data.length);
      buf.writeBytes(this.data);
   }

   public static PacketTransportImageResponse decode(FriendlyByteBuf buf) {
      String key = buf.readUtf(64);
      int seq = buf.readVarInt();
      boolean last = buf.readBoolean();
      int len = buf.readVarInt();
      if (seq >= 0 && seq < 128 && len >= 0 && len <= 32768 && len <= buf.readableBytes()) {
         byte[] data = new byte[len];
         buf.readBytes(data);
         return new PacketTransportImageResponse(key, seq, last, data);
      } else {
         throw new IllegalArgumentException("Invalid transport image response");
      }
   }

   public void handle(IPayloadContext context) {
      if (context.flow().isClientbound()) {
         context.enqueueWork(() -> receive(this.key, this.seq, this.last, this.data));
      }
   }

   private static void receive(String key, int seq, boolean last, byte[] data) {
      String safe = TransportKeys.sanitize(key);
      if (!safe.isEmpty()) {
         if (BUFFERS.containsKey(safe) || BUFFERS.size() < 32) {
            int next = NEXT_SEQ.getOrDefault(safe, 0);
            if (seq != next) {
               BUFFERS.remove(safe);
               NEXT_SEQ.remove(safe);
            } else {
               ByteArrayOutputStream buf = BUFFERS.computeIfAbsent(safe, k -> new ByteArrayOutputStream());
               if (data.length > 0) {
                  buf.write(data, 0, data.length);
               }

               if (buf.size() > 4194304) {
                  BUFFERS.remove(safe);
                  NEXT_SEQ.remove(safe);
               } else {
                  NEXT_SEQ.put(safe, next + 1);
                  if (last) {
                     byte[] all = buf.toByteArray();
                     BUFFERS.remove(safe);
                     NEXT_SEQ.remove(safe);
                     if (all.length > 0) {
                        TransportClientCache.acceptImage(safe, all);
                     }
                  }
               }
            }
         }
      }
   }

   public static void clear() {
      BUFFERS.clear();
      NEXT_SEQ.clear();
   }
}
