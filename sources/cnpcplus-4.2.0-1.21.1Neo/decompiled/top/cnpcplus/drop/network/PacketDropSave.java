package top.cnpcplus.drop.network;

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
import top.cnpcplus.drop.ContainerDropRecipes;
import top.cnpcplus.drop.DropRecipeData;
import top.cnpcplus.drop.DropRecipeRegistry;

public record PacketDropSave(CompoundTag data) implements CustomPacketPayload {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   public static final Type<PacketDropSave> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "drop_save"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketDropSave> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> buf.writeNbt(packet.data), buf -> new PacketDropSave(buf.readNbt())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketDropSave packet, IPayloadContext context) {
      context.enqueueWork(
         () -> {
            if (!(context.player() instanceof ServerPlayer sender && sender.hasPermissions(2))) {
               LOGGER.debug("[drop] Save拒绝: 无发送者或权限不足 player={}", context.player() == null ? "?" : context.player().getGameProfile().getName());
            } else if (packet.data == null) {
               LOGGER.debug("[drop] Save拒绝: NBT为空");
            } else {
               DropRecipeData d = DropRecipeData.fromMetadataNBT(sender.registryAccess(), packet.data);
               if (d.name != null && d.name.length() > 64) {
                  d.name = d.name.substring(0, 64);
               }

               if (d.soundId.length() > 256) {
                  d.soundId = d.soundId.substring(0, 256);
               }

               if (d.dim.length() > 256) {
                  d.dim = d.dim.substring(0, 256);
               }

               if (sender.containerMenu instanceof ContainerDropRecipes c) {
                  for (int var9 = 0; var9 < 4; var9++) {
                     d.inputs[var9] = c.getInput(var9).copy();
                     if (!d.inputs[var9].isEmpty() && d.inputs[var9].getCount() < 1) {
                        d.inputs[var9].setCount(1);
                     }

                     if (d.inputs[var9].getCount() > 64) {
                        d.inputs[var9].setCount(64);
                     }
                  }

                  d.result = c.getOutput().copy();
                  if (!d.result.isEmpty() && d.result.getCount() < 1) {
                     d.result.setCount(1);
                  }

                  if (d.result.getCount() > 64) {
                     d.result.setCount(64);
                  }

                  if (d.filledInputCount() >= 2 && !d.result.isEmpty()) {
                     Frozen registries = sender.server.registryAccess();
                     boolean ok = d.id >= 0 ? DropRecipeRegistry.update(registries, d) : DropRecipeRegistry.create(registries, d) != null;
                     if (!ok) {
                        LOGGER.debug("[drop] Save拒绝: Registry写入失败 id={}", d.id);
                     } else {
                        String fxsDetail = String.join(", ", d.fxs.stream().map(fx -> fx.summary()).toList());
                        LOGGER.debug(
                           "[drop] 配方保存 id={} name={} inputs={} result={} soundId={} fxs={} (233d-UI8 明细；soundId 空=不播)",
                           new Object[]{d.id, d.name, d.filledInputCount(), d.result.getCount() + "x" + d.result.getItem(), d.soundId, fxsDetail}
                        );
                        DropRecipeRegistry.syncToPlayers(sender.server);
                     }
                  } else {
                     LOGGER.debug("[drop] Save拒绝: 槽位条件不满足 filled={} r={} (规则=输入≥2槽+结果必放)", d.filledInputCount(), !d.result.isEmpty());
                  }
               } else {
                  LOGGER.debug("[drop] Save拒绝: 未打开编辑容器 player={}", sender.getGameProfile().getName());
               }
            }
         }
      );
   }
}
