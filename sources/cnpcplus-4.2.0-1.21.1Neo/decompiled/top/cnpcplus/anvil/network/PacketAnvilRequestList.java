package top.cnpcplus.anvil.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.cnpcplus.anvil.AnvilRecipeRegistry;

public record PacketAnvilRequestList() implements CustomPacketPayload {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   public static final Type<PacketAnvilRequestList> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "anvil_request_list"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketAnvilRequestList> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> {}, buf -> new PacketAnvilRequestList()
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketAnvilRequestList packet, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer sender && sender.hasPermissions(2)) {
            AnvilRecipeRegistry.syncToPlayers(sender.server, sender);
         } else {
            LOGGER.debug("[anvil] RequestList拒绝: 无发送者或权限不足 player={}", context.player() == null ? "?" : context.player().getGameProfile().getName());
         }
      });
   }
}
