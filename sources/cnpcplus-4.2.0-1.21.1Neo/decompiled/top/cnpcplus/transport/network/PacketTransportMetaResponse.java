package top.cnpcplus.transport.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.cnpcplus.transport.client.TransportClientCache;

public class PacketTransportMetaResponse implements CustomPacketPayload {
   public static final Type<PacketTransportMetaResponse> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "transport_meta_response"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketTransportMetaResponse> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> packet.encode(buf), PacketTransportMetaResponse::decode
   );
   private final CompoundTag data;
   private final boolean editor;

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public PacketTransportMetaResponse(CompoundTag data, boolean editor) {
      this.data = data == null ? new CompoundTag() : data;
      this.editor = editor;
   }

   public void encode(FriendlyByteBuf buf) {
      buf.writeNbt(this.data);
      buf.writeBoolean(this.editor);
   }

   public static PacketTransportMetaResponse decode(FriendlyByteBuf buf) {
      return new PacketTransportMetaResponse(buf.readNbt(), buf.readBoolean());
   }

   public void handle(IPayloadContext context) {
      if (context.flow().isClientbound()) {
         context.enqueueWork(() -> TransportClientCache.acceptMeta(this.data, this.editor));
      }
   }
}
