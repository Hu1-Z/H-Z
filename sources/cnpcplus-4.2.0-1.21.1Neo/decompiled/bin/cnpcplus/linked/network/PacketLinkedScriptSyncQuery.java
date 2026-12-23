package bin.cnpcplus.linked.network;

import bin.cnpcplus.accessor.LinkedScriptSyncAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import noppes.npcs.controllers.LinkedNpcController;
import noppes.npcs.controllers.LinkedNpcController.LinkedData;

public record PacketLinkedScriptSyncQuery(String linkedName) implements CustomPacketPayload {
   public static final Type<PacketLinkedScriptSyncQuery> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "linked_script_sync_query"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketLinkedScriptSyncQuery> STREAM_CODEC = StreamCodec.of(
      (buf, msg) -> buf.writeUtf(msg.linkedName, 32767), buf -> new PacketLinkedScriptSyncQuery(buf.readUtf(32767))
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketLinkedScriptSyncQuery msg, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         if (ctx.player() instanceof ServerPlayer sp) {
            LinkedData data = LinkedNpcController.Instance.getData(msg.linkedName);
            boolean state = data != null && ((LinkedScriptSyncAccess)data).cnpcplus$isScriptSync();
            PacketDistributor.sendToPlayer(sp, new PacketLinkedScriptSyncState(msg.linkedName, state), new CustomPacketPayload[0]);
         }
      });
   }
}
