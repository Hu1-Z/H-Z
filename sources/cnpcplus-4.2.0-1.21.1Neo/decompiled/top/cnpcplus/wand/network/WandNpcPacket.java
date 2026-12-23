package top.cnpcplus.wand.network;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import noppes.npcs.CustomItems;
import noppes.npcs.CustomNpcs;
import noppes.npcs.CustomNpcsPermissions;
import noppes.npcs.controllers.ServerCloneController;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.entity.EntityNPCInterface;
import org.slf4j.LoggerFactory;
import top.cnpcplus.ai.NpcControlAccess;
import top.cnpcplus.clone.CloneMounts;
import top.cnpcplus.wand.client.WandPreviewReceiver;

public record WandNpcPacket(int entityId, long request, boolean copying, boolean toggleFreeze) implements CustomPacketPayload {
   public static final Type<WandNpcPacket> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "wand"));
   public static final StreamCodec<RegistryFriendlyByteBuf, WandNpcPacket> STREAM_CODEC = StreamCodec.of((buf, p) -> {
      buf.writeInt(p.entityId);
      buf.writeLong(p.request);
      buf.writeBoolean(p.copying);
      buf.writeBoolean(p.toggleFreeze);
   }, buf -> new WandNpcPacket(buf.readInt(), buf.readLong(), buf.readBoolean(), buf.readBoolean()));

   public Type<WandNpcPacket> type() {
      return TYPE;
   }

   public static void send(int id, long nonce, boolean copying) {
      PacketDistributor.sendToServer(new WandNpcPacket(id, nonce, copying, false), new CustomPacketPayload[0]);
   }

   public static void toggleFreeze(int id, long nonce) {
      PacketDistributor.sendToServer(new WandNpcPacket(id, nonce, false, true), new CustomPacketPayload[0]);
   }

   public static void handle(WandNpcPacket p, IPayloadContext context) {
      context.enqueueWork(
         () -> {
            if (context.player() instanceof ServerPlayer player) {
               CompoundTag var12 = null;

               try {
                  try {
                     if (!CustomNpcsPermissions.hasPermission(player, CustomNpcsPermissions.NPC_GUI)
                        || CustomNpcs.OpsOnly && !player.server.getPlayerList().isOp(player.getGameProfile())) {
                        return;
                     }

                     Item tool = player.getMainHandItem().getItem();
                     if (tool != CustomItems.wand && tool != CustomItems.cloner) {
                        return;
                     }

                     if (!(player.level().getEntity(p.entityId) instanceof EntityNPCInterface npc) || npc.isRemoved()) {
                        return;
                     }

                     if (p.copying) {
                        if (tool == CustomItems.cloner && CustomNpcsPermissions.hasPermission(player, CustomNpcsPermissions.NPC_CLONE)) {
                           CompoundTag captured = CloneMounts.capture(npc);
                           ServerCloneController.Instance.cleanTags(captured);
                           PlayerData.get(player).cloned = captured.copy();
                           var12 = captured;
                           return;
                        }

                        return;
                     }

                     if (p.toggleFreeze) {
                        if (CustomNpcs.FreezeNPCs || tool != CustomItems.wand || !CustomNpcsPermissions.hasPermission(player, CustomNpcsPermissions.NPC_FREEZE)
                           )
                         {
                           return;
                        }

                        NpcControlAccess control = (NpcControlAccess)npc;
                        control.cnpcplus$setFrozen(!control.cnpcplus$isFrozen());
                        player.serverLevel().players().forEach(WandNpcPacket::sendFreezeState);
                     }

                     var12 = npc.writeSpawnData().copy();
                     var12.putString("CNPCPlusPreviewType", BuiltInRegistries.ENTITY_TYPE.getKey(npc.getType()).toString());
                  } catch (Exception e) {
                     LoggerFactory.getLogger("cnpcplus").error("[wand] NPC snapshot failed", e);
                  }
               } finally {
                  if (NetworkRegistry.hasChannel(player.connection, WandNpcPacket.Snapshot.TYPE.id())) {
                     PacketDistributor.sendToPlayer(player, new WandNpcPacket.Snapshot(p.entityId, p.request, p.copying, var12), new CustomPacketPayload[0]);
                  }
               }
            }
         }
      );
   }

   public static void sendFreezeState(ServerPlayer player) {
      if (player.getMainHandItem().getItem() == CustomItems.wand
         && CustomNpcsPermissions.hasPermission(player, CustomNpcsPermissions.NPC_GUI)
         && NetworkRegistry.hasChannel(player.connection, WandNpcPacket.FreezeState.TYPE.id())) {
         IntArrayList ids = new IntArrayList();

         for (Entity entity : player.serverLevel().getAllEntities()) {
            if (entity instanceof EntityNPCInterface npc && !npc.isRemoved() && ((NpcControlAccess)npc).cnpcplus$isFrozen()) {
               ids.add(npc.getId());
            }
         }

         PacketDistributor.sendToPlayer(
            player,
            new WandNpcPacket.FreezeState(
               CustomNpcs.FreezeNPCs, CustomNpcsPermissions.hasPermission(player, CustomNpcsPermissions.NPC_FREEZE), ids.toIntArray()
            ),
            new CustomPacketPayload[0]
         );
      }
   }

   public record FreezeState(boolean global, boolean allowed, int[] ids) implements CustomPacketPayload {
      public static final Type<WandNpcPacket.FreezeState> TYPE = new Type(ResourceLocation.parse("cnpcplus:wand_freeze"));
      public static final StreamCodec<RegistryFriendlyByteBuf, WandNpcPacket.FreezeState> STREAM_CODEC = StreamCodec.of((buf, p) -> {
         buf.writeBoolean(p.global);
         buf.writeBoolean(p.allowed);
         buf.writeVarIntArray(p.ids);
      }, buf -> new WandNpcPacket.FreezeState(buf.readBoolean(), buf.readBoolean(), buf.readVarIntArray()));

      public Type<WandNpcPacket.FreezeState> type() {
         return TYPE;
      }

      public static void handle(WandNpcPacket.FreezeState p, IPayloadContext context) {
         context.enqueueWork(() -> WandPreviewReceiver.freezeState(p.global, p.allowed, p.ids));
      }
   }

   public record Snapshot(int entityId, long request, boolean copying, CompoundTag data) implements CustomPacketPayload {
      public static final Type<WandNpcPacket.Snapshot> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "wand_snapshot"));
      public static final StreamCodec<RegistryFriendlyByteBuf, WandNpcPacket.Snapshot> STREAM_CODEC = StreamCodec.of((buf, p) -> {
         buf.writeInt(p.entityId);
         buf.writeLong(p.request);
         buf.writeBoolean(p.copying);
         buf.writeNbt(p.data);
      }, buf -> new WandNpcPacket.Snapshot(buf.readInt(), buf.readLong(), buf.readBoolean(), buf.readNbt()));

      public Type<WandNpcPacket.Snapshot> type() {
         return TYPE;
      }

      public static void handle(WandNpcPacket.Snapshot p, IPayloadContext context) {
         context.enqueueWork(() -> WandPreviewReceiver.accept(p));
      }
   }
}
