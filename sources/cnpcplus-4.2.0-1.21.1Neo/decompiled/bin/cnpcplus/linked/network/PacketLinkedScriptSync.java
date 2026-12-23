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

public record PacketLinkedScriptSync(String linkedName, boolean scriptSync) implements CustomPacketPayload {
   public static final Type<PacketLinkedScriptSync> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "linked_script_sync"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketLinkedScriptSync> STREAM_CODEC = StreamCodec.of((buf, msg) -> {
      buf.writeUtf(msg.linkedName, 32767);
      buf.writeBoolean(msg.scriptSync);
   }, buf -> new PacketLinkedScriptSync(buf.readUtf(32767), buf.readBoolean()));

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketLinkedScriptSync msg, IPayloadContext ctx) {
      ctx.enqueueWork(
         () -> {
            if (ctx.player() instanceof ServerPlayer) {
               LinkedData data = LinkedNpcController.Instance.getData(msg.linkedName);
               if (data != null) {
                  ((LinkedScriptSyncAccess)data).cnpcplus$setScriptSync(msg.scriptSync);
                  LinkedNpcController.Instance.save();
                  PacketDistributor.sendToPlayer(
                     (ServerPlayer)ctx.player(), new PacketLinkedScriptSyncState(msg.linkedName, msg.scriptSync), new CustomPacketPayload[0]
                  );
               }
            }
         }
      );
   }
}
