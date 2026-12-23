package top.cnpcplus.transport.network;

import java.util.Arrays;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.cnpcplus.transport.TransportImageIO;
import top.cnpcplus.transport.TransportKeys;

public class PacketTransportImageRequest implements CustomPacketPayload {
   public static final Type<PacketTransportImageRequest> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "transport_image_request"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketTransportImageRequest> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> packet.encode(buf), PacketTransportImageRequest::decode
   );
   private final String key;

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public PacketTransportImageRequest(String key) {
      this.key = key;
   }

   public void encode(FriendlyByteBuf buf) {
      buf.writeUtf(this.key, 64);
   }

   public static PacketTransportImageRequest decode(FriendlyByteBuf buf) {
      return new PacketTransportImageRequest(buf.readUtf(64));
   }

   public void handle(IPayloadContext context) {
      context.enqueueWork(
         () -> {
            if (context.player() instanceof ServerPlayer sender) {
               String safe = TransportKeys.sanitize(this.key);
               if (!safe.isEmpty()) {
                  byte[] data = TransportImageIO.read(safe);
                  if (data != null) {
                     int chunk = PacketTransportImageResponse.chunkSize();
                     int seq = 0;

                     for (int off = 0; off < data.length; seq++) {
                        int len = Math.min(chunk, data.length - off);
                        byte[] part = Arrays.copyOfRange(data, off, off + len);
                        PacketDistributor.sendToPlayer(
                           sender, new PacketTransportImageResponse(safe, seq, off + len >= data.length, part), new CustomPacketPayload[0]
                        );
                        off += chunk;
                     }
                  }
               }
            }
         }
      );
   }
}
