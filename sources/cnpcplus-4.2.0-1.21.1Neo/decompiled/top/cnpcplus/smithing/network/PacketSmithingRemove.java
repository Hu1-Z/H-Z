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
import top.cnpcplus.smithing.ContainerSmithingRecipes;
import top.cnpcplus.smithing.SmithingRecipeManager;
import top.cnpcplus.smithing.SmithingRecipeRegistry;

public record PacketSmithingRemove(int id) implements CustomPacketPayload {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   public static final Type<PacketSmithingRemove> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "smithing_remove"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketSmithingRemove> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> buf.writeVarInt(packet.id), buf -> new PacketSmithingRemove(buf.readVarInt())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketSmithingRemove packet, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (!(context.player() instanceof ServerPlayer sender && sender.hasPermissions(2))) {
            LOGGER.debug("[smithing] Remove拒绝: 无发送者或权限不足 player={}", context.player() == null ? "?" : context.player().getGameProfile().getName());
         } else if (sender.containerMenu instanceof ContainerSmithingRecipes) {
            if (!SmithingRecipeRegistry.remove(sender.server.registryAccess(), packet.id)) {
               LOGGER.debug("[smithing] Remove终止: Registry无此id={}", packet.id);
            } else {
               SmithingRecipeManager.updateRecipe(sender.server, packet.id);
               SmithingRecipeManager.syncToPlayers(sender.server);
            }
         }
      });
   }
}
