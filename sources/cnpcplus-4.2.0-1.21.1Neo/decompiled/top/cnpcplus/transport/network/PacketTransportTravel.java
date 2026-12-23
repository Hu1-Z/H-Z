package top.cnpcplus.transport.network;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import noppes.npcs.EventHooks;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.api.event.RoleEvent.TransporterUseEvent;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.controllers.data.TransportLocation;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.server.SPacketDimensionTeleport;
import noppes.npcs.roles.RoleTransporter;
import top.cnpcplus.transport.TransportFare;

public record PacketTransportTravel(int npcId, int targetId, CompoundTag agreedFare) implements CustomPacketPayload {
   public static final Type<PacketTransportTravel> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "transport_travel"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketTransportTravel> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> packet.encode(buf), PacketTransportTravel::decode
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public void encode(FriendlyByteBuf buf) {
      buf.writeVarInt(this.npcId);
      buf.writeVarInt(this.targetId);
      buf.writeNbt(this.agreedFare);
   }

   public static PacketTransportTravel decode(FriendlyByteBuf buf) {
      return new PacketTransportTravel(buf.readVarInt(), buf.readVarInt(), buf.readNbt());
   }

   public void handle(IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer player) {
            EntityNPCInterface npc = NoppesUtilServer.getEditingNpc(player);
            if (npc != null && npc.getId() == this.npcId && npc.role instanceof RoleTransporter role) {
               TransportLocation source = role.getLocation();
               if (source != null && source.category != null) {
                  travel(player, npc, source, (TransportLocation)source.category.locations.get(this.targetId), this.agreedFare);
               }
            }
         }
      });
   }

   private static void travel(ServerPlayer player, EntityNPCInterface npc, TransportLocation source, TransportLocation target, CompoundTag agreedFare) {
      if (npc.isAlive()
         && npc.level() == player.level()
         && !(npc.distanceToSqr(player) > 64.0)
         && target != null
         && target.id != source.id
         && (target.isDefault() || PlayerData.get(player).transportData.transports.contains(target.id))) {
         CompoundTag fare = TransportFare.of(source);
         if (fare.getBoolean("Enabled") && fare.equals(agreedFare)) {
            List<ItemStack> costs = TransportFare.items(fare, player.registryAccess());
            if (!TransportFare.pay(player.getInventory(), costs, false)) {
               player.sendSystemMessage(Component.translatable("cnpcplus.transporter.fare.missing"));
            } else if (player.getServer().getLevel(target.dimension) != null) {
               TransporterUseEvent use = new TransporterUseEvent(player, npc.wrappedNPC, target);
               if (!EventHooks.onNPCRole(npc, use)) {
                  if (!TransportFare.pay(player.getInventory(), costs, true)) {
                     player.sendSystemMessage(Component.translatable("cnpcplus.transporter.fare.missing"));
                  } else {
                     SPacketDimensionTeleport.teleportPlayer(player, target.pos.getX(), target.pos.getY(), target.pos.getZ(), target.dimension);
                  }
               }
            }
         } else {
            player.sendSystemMessage(Component.translatable("cnpcplus.transporter.fare.changed"));
         }
      }
   }
}
