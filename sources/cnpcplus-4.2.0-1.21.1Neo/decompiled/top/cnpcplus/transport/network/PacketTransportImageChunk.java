package top.cnpcplus.transport.network;

import java.io.ByteArrayOutputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import noppes.npcs.CustomNpcsPermissions;
import top.cnpcplus.transport.TransportImageIO;
import top.cnpcplus.transport.TransportKeys;

@EventBusSubscriber(modid = "cnpcplus")
public class PacketTransportImageChunk implements CustomPacketPayload {
   public static final Type<PacketTransportImageChunk> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "transport_image_chunk"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketTransportImageChunk> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> packet.encode(buf), PacketTransportImageChunk::decode
   );
   private static final int CHUNK = 32768;
   private static final Map<String, ByteArrayOutputStream> BUFFERS = new ConcurrentHashMap<>();
   private static final Map<String, Integer> NEXT_SEQ = new ConcurrentHashMap<>();
   private final String key;
   private final int seq;
   private final byte[] data;

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public PacketTransportImageChunk(String key, int seq, byte[] data) {
      this.key = key;
      this.seq = seq;
      this.data = data;
   }

   public static int chunkSize() {
      return 32768;
   }

   public void encode(FriendlyByteBuf buf) {
      buf.writeUtf(this.key, 64);
      buf.writeVarInt(this.seq);
      buf.writeVarInt(this.data.length);
      buf.writeBytes(this.data);
   }

   public static PacketTransportImageChunk decode(FriendlyByteBuf buf) {
      String key = buf.readUtf(64);
      int seq = buf.readVarInt();
      int len = buf.readVarInt();
      if (seq >= 0 && seq <= 128 && len >= 0 && len <= 32768 && len <= buf.readableBytes()) {
         byte[] data = new byte[len];
         buf.readBytes(data);
         return new PacketTransportImageChunk(key, seq, data);
      } else {
         throw new IllegalArgumentException("Invalid transport image chunk");
      }
   }

   public void handle(IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer sender && CustomNpcsPermissions.hasPermission(sender, CustomNpcsPermissions.NPC_ADVANCED)) {
            String safe = TransportKeys.sanitize(this.key);
            if (!safe.isEmpty()) {
               String transfer = sender.getUUID() + ":" + safe;
               if (BUFFERS.containsKey(transfer) || BUFFERS.size() < 32) {
                  ByteArrayOutputStream buf = BUFFERS.computeIfAbsent(transfer, k -> new ByteArrayOutputStream());
                  int next = NEXT_SEQ.getOrDefault(transfer, 0);
                  if (this.seq != next) {
                     BUFFERS.remove(transfer);
                     NEXT_SEQ.remove(transfer);
                  } else {
                     if (this.data.length > 0) {
                        buf.write(this.data, 0, this.data.length);
                     }

                     NEXT_SEQ.put(transfer, next + 1);
                     if (this.data.length > 0) {
                        if (buf.size() > 4194304) {
                           BUFFERS.remove(transfer);
                           NEXT_SEQ.remove(transfer);
                        }
                     } else {
                        byte[] all = buf.toByteArray();
                        BUFFERS.remove(transfer);
                        NEXT_SEQ.remove(transfer);
                        boolean ok = all.length > 0 && TransportImageIO.write(safe, all);

                        try {
                           CompoundTag out = new CompoundTag();
                           out.putBoolean("ImageSaved", ok);
                           out.putString("ImageKey", safe);
                           PacketDistributor.sendToPlayer(sender, new PacketTransportMetaResponse(out, true), new CustomPacketPayload[0]);
                        } catch (Throwable var10) {
                        }
                     }
                  }
               }
            }
         }
      });
   }

   @SubscribeEvent
   public static void onLogout(PlayerLoggedOutEvent event) {
      String prefix = event.getEntity().getUUID() + ":";
      BUFFERS.keySet().removeIf(key -> key.startsWith(prefix));
      NEXT_SEQ.keySet().removeIf(key -> key.startsWith(prefix));
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      BUFFERS.clear();
      NEXT_SEQ.clear();
   }
}
