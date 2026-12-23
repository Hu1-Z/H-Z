package bin.cnpcplus.linked.network;

import bin.cnpcplus.linked.client.PacketLinkedScriptSyncStateClient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PacketLinkedScriptSyncState(String linkedName, boolean scriptSync) implements CustomPacketPayload {
   public static final Type<PacketLinkedScriptSyncState> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "linked_script_sync_state"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketLinkedScriptSyncState> STREAM_CODEC = StreamCodec.of((buf, msg) -> {
      buf.writeUtf(msg.linkedName, 32767);
      buf.writeBoolean(msg.scriptSync);
   }, buf -> new PacketLinkedScriptSyncState(buf.readUtf(32767), buf.readBoolean()));

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketLinkedScriptSyncState msg, IPayloadContext ctx) {
      if (ctx.flow().isClientbound()) {
         PacketLinkedScriptSyncStateClient.handle(msg, ctx);
      }
   }
}
