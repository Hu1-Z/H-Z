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
import top.cnpcplus.drop.ContainerDropRecipes;
import top.cnpcplus.drop.DropRecipeRegistry;

public record PacketDropRemove(int id) implements CustomPacketPayload {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   public static final Type<PacketDropRemove> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "drop_remove"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketDropRemove> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> buf.writeVarInt(packet.id), buf -> new PacketDropRemove(buf.readVarInt())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketDropRemove packet, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (!(context.player() instanceof ServerPlayer sender && sender.hasPermissions(2))) {
            LOGGER.debug("[drop] Remove拒绝: 无发送者或权限不足 player={}", context.player() == null ? "?" : context.player().getGameProfile().getName());
         } else if (sender.containerMenu instanceof ContainerDropRecipes) {
            if (!DropRecipeRegistry.remove(sender.server.registryAccess(), packet.id)) {
               LOGGER.debug("[drop] Remove拒绝: Registry删除失败 id={} player={}", packet.id, sender.getGameProfile().getName());
            } else {
               LOGGER.debug("[drop] 配方删除 id={}", packet.id);
               DropRecipeRegistry.syncToPlayers(sender.server);
            }
         }
      });
   }
}
