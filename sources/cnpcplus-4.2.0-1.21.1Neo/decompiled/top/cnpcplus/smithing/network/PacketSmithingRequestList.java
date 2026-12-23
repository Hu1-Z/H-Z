package top.cnpcplus.smithing.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.cnpcplus.smithing.SmithingRecipeManager;

public record PacketSmithingRequestList() implements CustomPacketPayload {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   public static final Type<PacketSmithingRequestList> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "smithing_request_list"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketSmithingRequestList> STREAM_CODEC = StreamCodec.unit(new PacketSmithingRequestList());

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketSmithingRequestList packet, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer sender) {
            if (sender != null && sender.hasPermissions(2)) {
               SmithingRecipeManager.syncToPlayers(sender.server, sender);
            } else {
               LOGGER.debug("[smithing] RequestList拒绝: 无发送者或权限不足 player={}", sender == null ? "?" : sender.getGameProfile().getName());
            }
         }
      });
   }
}
