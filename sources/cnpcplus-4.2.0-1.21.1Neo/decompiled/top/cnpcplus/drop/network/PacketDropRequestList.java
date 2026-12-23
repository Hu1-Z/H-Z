package top.cnpcplus.drop.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.cnpcplus.drop.DropRecipeRegistry;

public record PacketDropRequestList() implements CustomPacketPayload {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   public static final Type<PacketDropRequestList> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "drop_request_list"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketDropRequestList> STREAM_CODEC = StreamCodec.unit(new PacketDropRequestList());

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketDropRequestList packet, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer sender) {
            if (sender != null && sender.hasPermissions(2)) {
               DropRecipeRegistry.syncToPlayers(sender.server, sender);
            } else {
               LOGGER.debug("[drop] RequestList拒绝: 无发送者或权限不足 player={}", sender == null ? "?" : sender.getGameProfile().getName());
            }
         }
      });
   }
}
