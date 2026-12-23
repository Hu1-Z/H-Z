package top.cnpcplus.anvil.network;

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
import top.cnpcplus.anvil.AnvilRecipeData;
import top.cnpcplus.anvil.AnvilRecipeRegistry;
import top.cnpcplus.anvil.ContainerAnvilRecipes;

public record PacketAnvilSelect(int id) implements CustomPacketPayload {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   public static final Type<PacketAnvilSelect> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "anvil_select"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketAnvilSelect> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> buf.writeVarInt(packet.id), buf -> new PacketAnvilSelect(buf.readVarInt())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketAnvilSelect packet, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (!(context.player() instanceof ServerPlayer player && player.hasPermissions(2))) {
            LOGGER.debug("[anvil] Select拒绝: 无发送者或权限不足 player={}", context.player() == null ? "?" : context.player().getGameProfile().getName());
         } else if (player.containerMenu instanceof ContainerAnvilRecipes c) {
            AnvilRecipeData d = packet.id < 0 ? null : AnvilRecipeRegistry.get(player.server.registryAccess(), packet.id);
            if (packet.id < 0 || d != null) {
               c.selectedId = d == null ? -1 : d.id;

               for (int i = 0; i < 3; i++) {
                  ItemStack old = c.recipe.getItem(i);
                  if (!old.isEmpty()) {
                     c.recipe.setItem(i, ItemStack.EMPTY);
                     if (!c.slotPreview[i] && !player.getInventory().add(old)) {
                        player.drop(old, false);
                     }
                  }
               }

               c.recipe.setItem(0, d == null ? ItemStack.EMPTY : d.inputA.copy());
               c.recipe.setItem(1, d == null ? ItemStack.EMPTY : d.inputB.copy());
               c.recipe.setItem(2, d == null ? ItemStack.EMPTY : d.result.copy());

               for (int i = 0; i < 3; i++) {
                  c.slotPreview[i] = d != null;
               }

               c.broadcastChanges();
            }
         } else {
            LOGGER.debug("[anvil] Select拒绝: 未打开编辑容器 id={} player={}", packet.id, player.getGameProfile().getName());
         }
      });
   }
}
