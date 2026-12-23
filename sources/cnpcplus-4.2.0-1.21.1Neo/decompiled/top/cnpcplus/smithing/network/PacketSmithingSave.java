package top.cnpcplus.smithing.network;

import net.minecraft.core.RegistryAccess.Frozen;
import net.minecraft.nbt.CompoundTag;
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
import top.cnpcplus.smithing.SmithingRecipeData;
import top.cnpcplus.smithing.SmithingRecipeManager;
import top.cnpcplus.smithing.SmithingRecipeRegistry;

public record PacketSmithingSave(int id, String name, boolean nameOnly, boolean shapeless, CompoundTag availability) implements CustomPacketPayload {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   public static final Type<PacketSmithingSave> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "smithing_save"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketSmithingSave> STREAM_CODEC = StreamCodec.of((buf, packet) -> {
      buf.writeVarInt(packet.id);
      buf.writeUtf(packet.name == null ? "" : packet.name, 64);
      buf.writeBoolean(packet.nameOnly);
      buf.writeBoolean(packet.shapeless);
      buf.writeNbt(packet.availability);
   }, buf -> new PacketSmithingSave(buf.readVarInt(), buf.readUtf(64), buf.readBoolean(), buf.readBoolean(), buf.readNbt()));

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketSmithingSave packet, IPayloadContext context) {
      context.enqueueWork(
         () -> {
            if (context.player() instanceof ServerPlayer sender && sender.hasPermissions(2)) {
               SmithingRecipeData d = new SmithingRecipeData();
               d.id = packet.id;
               d.name = packet.name == null ? "" : packet.name;
               d.nameOnly = packet.nameOnly;
               d.shapeless = packet.shapeless;
               d.availability.load(sender.registryAccess(), packet.availability);
               if (!(sender.containerMenu instanceof ContainerSmithingRecipes c)) {
                  LOGGER.debug("[smithing] Save拒绝: 未打开编辑容器 player={}", sender.getGameProfile().getName());
               } else {
                  d.template = c.getTemplate().copy();
                  d.base = c.getBase().copy();
                  d.addition = c.getAddition().copy();
                  d.result = c.getOutput().copy();
                  boolean anyInput = !d.template.isEmpty() || !d.base.isEmpty() || !d.addition.isEmpty();
                  if (anyInput && !d.result.isEmpty()) {
                     Frozen registries = sender.server.registryAccess();
                     boolean ok = d.id >= 0 ? SmithingRecipeRegistry.update(registries, d) : SmithingRecipeRegistry.create(registries, d) != null;
                     if (!ok) {
                        LOGGER.debug("[smithing] Save拒绝: Registry写入失败 id={}", d.id);
                     } else {
                        SmithingRecipeManager.updateRecipe(sender.server, d.id);
                        SmithingRecipeManager.syncToPlayers(sender.server);
                     }
                  } else {
                     LOGGER.debug(
                        "[smithing] Save拒绝: 槽位条件不满足 t={} b={} a={} r={} (规则=输入至少一且结果必放)",
                        new Object[]{!d.template.isEmpty(), !d.base.isEmpty(), !d.addition.isEmpty(), !d.result.isEmpty()}
                     );
                  }
               }
            } else {
               LOGGER.debug("[smithing] Save拒绝: 无发送者或权限不足 player={}", context.player() == null ? "?" : context.player().getGameProfile().getName());
            }
         }
      );
   }
}
