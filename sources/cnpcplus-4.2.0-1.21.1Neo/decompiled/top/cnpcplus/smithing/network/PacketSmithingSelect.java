package top.cnpcplus.smithing.network;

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
import top.cnpcplus.smithing.ContainerSmithingRecipes;
import top.cnpcplus.smithing.SmithingRecipeData;
import top.cnpcplus.smithing.SmithingRecipeRegistry;

public record PacketSmithingSelect(int id) implements CustomPacketPayload {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   public static final Type<PacketSmithingSelect> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "smithing_select"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketSmithingSelect> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> buf.writeVarInt(packet.id), buf -> new PacketSmithingSelect(buf.readVarInt())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketSmithingSelect packet, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer player) {
            if (!player.hasPermissions(2)) {
               LOGGER.debug("[smithing] Select拒绝: 无发送者或权限不足 player={}", player == null ? "?" : player.getGameProfile().getName());
            } else if (player.containerMenu instanceof ContainerSmithingRecipes c) {
               c.selectedId = packet.id;
               SmithingRecipeData var8 = SmithingRecipeRegistry.get(packet.id);

               for (int i = 0; i < 4; i++) {
                  ItemStack old = c.recipe.getItem(i);
                  if (!old.isEmpty()) {
                     c.recipe.setItem(i, ItemStack.EMPTY);
                     if (!c.slotPreview[i] && !player.getInventory().add(old)) {
                        player.drop(old, false);
                     }
                  }
               }

               c.recipe.setItem(0, var8 == null ? ItemStack.EMPTY : var8.template.copy());
               c.recipe.setItem(1, var8 == null ? ItemStack.EMPTY : var8.base.copy());
               c.recipe.setItem(2, var8 == null ? ItemStack.EMPTY : var8.addition.copy());
               c.recipe.setItem(3, var8 == null ? ItemStack.EMPTY : var8.result.copy());

               for (int i = 0; i < 4; i++) {
                  c.slotPreview[i] = var8 != null;
               }

               c.broadcastChanges();
            } else {
               LOGGER.debug("[smithing] Select拒绝: 未打开编辑容器 id={} player={}", packet.id, player.getGameProfile().getName());
            }
         }
      });
   }
}
