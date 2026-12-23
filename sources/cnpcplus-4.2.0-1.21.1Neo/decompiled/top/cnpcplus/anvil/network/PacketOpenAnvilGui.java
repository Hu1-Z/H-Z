package top.cnpcplus.anvil.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.cnpcplus.anvil.ContainerAnvilRecipes;

public record PacketOpenAnvilGui(int selectedId) implements CustomPacketPayload {
   public static final Type<PacketOpenAnvilGui> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "anvil_open"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketOpenAnvilGui> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> buf.writeVarInt(packet.selectedId), buf -> new PacketOpenAnvilGui(buf.readVarInt())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketOpenAnvilGui packet, IPayloadContext context) {
      context.enqueueWork(
         () -> {
            if (context.player() instanceof ServerPlayer player && player.hasPermissions(2)) {
               player.openMenu(
                  new SimpleMenuProvider(
                     (containerId, inv, p) -> new ContainerAnvilRecipes(containerId, inv, packet.selectedId), Component.translatable("cnpcplus.anvil.title")
                  ),
                  buf -> buf.writeVarInt(packet.selectedId)
               );
            }
         }
      );
   }
}
