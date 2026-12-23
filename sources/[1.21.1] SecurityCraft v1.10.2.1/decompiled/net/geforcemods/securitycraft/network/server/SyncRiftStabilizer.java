package net.geforcemods.securitycraft.network.server;

import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncRiftStabilizer(BlockPos pos, RiftStabilizerBlockEntity.TeleportationType teleportationType, boolean allowed) implements CustomPacketPayload {
   public static final Type<SyncRiftStabilizer> TYPE = new Type(SecurityCraft.resLoc("sync_rift_stabilizer"));
   public static final StreamCodec<RegistryFriendlyByteBuf, SyncRiftStabilizer> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC,
      SyncRiftStabilizer::pos,
      NeoForgeStreamCodecs.enumCodec(RiftStabilizerBlockEntity.TeleportationType.class),
      SyncRiftStabilizer::teleportationType,
      ByteBufCodecs.BOOL,
      SyncRiftStabilizer::allowed,
      SyncRiftStabilizer::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public void handle(IPayloadContext ctx) {
      if (this.teleportationType != null) {
         Player player = ctx.player();
         Level level = player.level();
         if (!player.isSpectator() && level.getBlockEntity(this.pos) instanceof RiftStabilizerBlockEntity be && be.isOwnedBy(player)) {
            BlockState state = level.getBlockState(this.pos);
            be.setFilter(this.teleportationType, this.allowed);
            level.sendBlockUpdated(this.pos, state, state, 2);
         }
      }
   }
}
