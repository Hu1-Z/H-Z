package top.cnpcplus.anvil.network;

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
import top.cnpcplus.anvil.AnvilRecipeData;
import top.cnpcplus.anvil.AnvilRecipeRegistry;
import top.cnpcplus.anvil.ContainerAnvilRecipes;

public record PacketAnvilSave(int id, String name, int expCost, boolean nameOnly, boolean shapeless, CompoundTag availability) implements CustomPacketPayload {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   public static final Type<PacketAnvilSave> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "anvil_save"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketAnvilSave> STREAM_CODEC = StreamCodec.of((buf, packet) -> {
      buf.writeVarInt(packet.id);
      buf.writeUtf(packet.name == null ? "" : packet.name, 64);
      buf.writeInt(packet.expCost);
      buf.writeBoolean(packet.nameOnly);
      buf.writeBoolean(packet.shapeless);
      buf.writeNbt(packet.availability);
   }, buf -> new PacketAnvilSave(buf.readVarInt(), buf.readUtf(64), buf.readInt(), buf.readBoolean(), buf.readBoolean(), buf.readNbt()));

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketAnvilSave packet, IPayloadContext context) {
      context.enqueueWork(
         () -> {
            if (context.player() instanceof ServerPlayer sender && sender.hasPermissions(2)) {
               AnvilRecipeData d = new AnvilRecipeData();
               d.id = packet.id;
               d.name = packet.name == null ? "" : packet.name;
               d.expCost = Math.max(-32767, Math.min(32767, packet.expCost));
               d.nameOnly = packet.nameOnly;
               d.shapeless = packet.shapeless;
               d.availability.load(sender.registryAccess(), packet.availability);
               if (sender.containerMenu instanceof ContainerAnvilRecipes c) {
                  d.inputA = c.getInputA().copy();
                  d.inputB = c.getInputB().copy();
                  d.result = c.getOutput().copy();
                  if (!d.inputA.isEmpty() && !d.inputB.isEmpty() && !d.result.isEmpty()) {
                     Frozen registries = sender.server.registryAccess();
                     boolean ok = d.id >= 0 ? AnvilRecipeRegistry.update(registries, d) : AnvilRecipeRegistry.create(registries, d) != null;
                     if (!ok) {
                        LOGGER.debug("[anvil] Save拒绝: Registry写入失败 id={}", d.id);
                     } else {
                        LOGGER.debug("[anvil] 配方保存 id={} name={} exp={} nameOnly={}", new Object[]{d.id, d.name, d.expCost, d.nameOnly});
                        c.selectedId = d.id;
                        AnvilRecipeRegistry.syncToPlayers(sender.server);
                     }
                  } else {
                     LOGGER.debug(
                        "[anvil] Save拒绝: 槽位条件不满足 a={} b={} r={} (规则=A/B/结果全必放)", new Object[]{!d.inputA.isEmpty(), !d.inputB.isEmpty(), !d.result.isEmpty()}
                     );
                  }
               } else {
                  LOGGER.debug("[anvil] Save拒绝: 未打开编辑容器 player={}", sender.getGameProfile().getName());
               }
            } else {
               LOGGER.debug("[anvil] Save拒绝: 无发送者或权限不足 player={}", context.player() == null ? "?" : context.player().getGameProfile().getName());
            }
         }
      );
   }
}
