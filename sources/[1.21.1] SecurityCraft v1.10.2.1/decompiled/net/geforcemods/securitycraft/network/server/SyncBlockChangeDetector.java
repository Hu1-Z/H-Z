package net.geforcemods.securitycraft.network.server;

import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.BlockChangeDetectorBlockEntity;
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

public record SyncBlockChangeDetector(BlockPos pos, BlockChangeDetectorBlockEntity.DetectionMode mode, boolean showHighlights, int color)
   implements CustomPacketPayload {
   public static final Type<SyncBlockChangeDetector> TYPE = new Type(SecurityCraft.resLoc("sync_block_change_detector"));
   public static final StreamCodec<RegistryFriendlyByteBuf, SyncBlockChangeDetector> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC,
      SyncBlockChangeDetector::pos,
      NeoForgeStreamCodecs.enumCodec(BlockChangeDetectorBlockEntity.DetectionMode.class),
      SyncBlockChangeDetector::mode,
      ByteBufCodecs.BOOL,
      SyncBlockChangeDetector::showHighlights,
      ByteBufCodecs.VAR_INT,
      SyncBlockChangeDetector::color,
      SyncBlockChangeDetector::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public void handle(IPayloadContext ctx) {
      Player player = ctx.player();
      Level level = player.level();
      if (!player.isSpectator() && level.getBlockEntity(this.pos) instanceof BlockChangeDetectorBlockEntity be && be.isOwnedBy(player)) {
         BlockState state = level.getBlockState(this.pos);
         be.setMode(this.mode);
         be.showHighlights(this.showHighlights);
         be.setColor(this.color);
         be.setChanged();
         level.sendBlockUpdated(this.pos, state, state, 2);
      }
   }
}
