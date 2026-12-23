package top.cnpcplus.transport.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import noppes.npcs.CustomNpcsPermissions;
import top.cnpcplus.transport.TransportImageIO;
import top.cnpcplus.transport.TransportKeys;

public class PacketTransportImageUpload implements CustomPacketPayload {
   public static final Type<PacketTransportImageUpload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "transport_image_upload"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketTransportImageUpload> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> packet.encode(buf), PacketTransportImageUpload::decode
   );
   private final String key;
   private final byte[] data;

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public PacketTransportImageUpload(String key, byte[] data) {
      this.key = key;
      this.data = data;
   }

   public void encode(FriendlyByteBuf buf) {
      buf.writeUtf(this.key, 64);
      buf.writeVarInt(this.data.length);
      buf.writeBytes(this.data);
   }

   public static PacketTransportImageUpload decode(FriendlyByteBuf buf) {
      String key = buf.readUtf(64);
      int len = buf.readVarInt();
      if (len >= 0 && len <= 4194304 && len <= buf.readableBytes()) {
         byte[] data = new byte[len];
         buf.readBytes(data);
         return new PacketTransportImageUpload(key, data);
      } else {
         throw new IllegalArgumentException("Invalid transport image length: " + len);
      }
   }

   public void handle(IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer sender && CustomNpcsPermissions.hasPermission(sender, CustomNpcsPermissions.NPC_ADVANCED)) {
            String safe = TransportKeys.sanitize(this.key);
            if (!safe.isEmpty() && this.data.length != 0) {
               boolean ok = TransportImageIO.write(safe, this.data);

               try {
                  CompoundTag out = new CompoundTag();
                  out.putBoolean("ImageSaved", ok);
                  out.putString("ImageKey", safe);
                  PacketDistributor.sendToPlayer(sender, new PacketTransportMetaResponse(out, true), new CustomPacketPayload[0]);
               } catch (Throwable var6) {
               }
            }
         }
      });
   }
}
