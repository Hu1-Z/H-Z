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

public record PacketAnvilRemove(int id) implements CustomPacketPayload {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   public static final Type<PacketAnvilRemove> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "anvil_remove"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketAnvilRemove> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> buf.writeVarInt(packet.id), buf -> new PacketAnvilRemove(buf.readVarInt())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketAnvilRemove packet, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (!(context.player() instanceof ServerPlayer sender && sender.hasPermissions(2))) {
            LOGGER.debug("[anvil] Remove拒绝: 无发送者或权限不足 player={}", context.player() == null ? "?" : context.player().getGameProfile().getName());
         } else if (!AnvilRecipeRegistry.remove(sender.server.registryAccess(), packet.id)) {
            LOGGER.debug("[anvil] Remove终止: Registry无此id={}", packet.id);
         } else {
            LOGGER.debug("[anvil] 配方删除 id={}", packet.id);
            AnvilRecipeRegistry.syncToPlayers(sender.server);
         }
      });
   }
}
