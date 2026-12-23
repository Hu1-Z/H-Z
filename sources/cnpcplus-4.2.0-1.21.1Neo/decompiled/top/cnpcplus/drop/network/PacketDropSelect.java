package top.cnpcplus.drop.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.cnpcplus.drop.ContainerDropRecipes;
import top.cnpcplus.drop.DropRecipeData;
import top.cnpcplus.drop.DropRecipeRegistry;

public record PacketDropSelect(int id) implements CustomPacketPayload {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   public static final Type<PacketDropSelect> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "drop_select"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketDropSelect> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> buf.writeVarInt(packet.id), buf -> new PacketDropSelect(buf.readVarInt())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketDropSelect packet, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer player) {
            if (player != null && player.hasPermissions(2)) {
               if (player.containerMenu instanceof ContainerDropRecipes c) {
                  c.selectedId = packet.id;
                  DropRecipeData var8 = DropRecipeRegistry.get(packet.id);

                  for (int i = 0; i < 5; i++) {
                     ItemStack old = c.recipe.getItem(i);
                     if (!old.isEmpty()) {
                        c.recipe.setItem(i, ItemStack.EMPTY);
                        if (!c.slotPreview[i] && !player.getInventory().add(old)) {
                           player.drop(old, false);
                        }
                     }
                  }

                  for (int i = 0; i < 4; i++) {
                     c.recipe.setItem(i, var8 == null ? ItemStack.EMPTY : var8.inputs[i].copy());
                  }

                  c.recipe.setItem(4, var8 == null ? ItemStack.EMPTY : var8.result.copy());

                  for (int i = 0; i < 5; i++) {
                     c.slotPreview[i] = var8 != null;
                  }

                  c.broadcastChanges();
               } else {
                  LOGGER.debug("[drop] Select拒绝: 未打开编辑容器 id={} player={}", packet.id, player.getGameProfile().getName());
               }
            } else {
               LOGGER.debug("[drop] Select拒绝: 无发送者或权限不足 player={}", player == null ? "?" : player.getGameProfile().getName());
            }
         }
      });
   }
}
