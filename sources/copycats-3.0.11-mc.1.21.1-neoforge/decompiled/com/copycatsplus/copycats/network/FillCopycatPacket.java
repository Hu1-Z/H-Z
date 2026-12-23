package com.copycatsplus.copycats.network;

import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecs;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.createmod.catnip.net.base.BasePacketPayload.PacketTypeProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public record FillCopycatPacket(BlockPos pos, BlockState material, String property) implements ServerboundPacketPayload {
   public static final StreamCodec<ByteBuf, FillCopycatPacket> STREAM_CODEC = StreamCodec.composite(
      CatnipStreamCodecs.NULLABLE_BLOCK_POS,
      FillCopycatPacket::pos,
      CatnipStreamCodecs.BLOCK_STATE,
      FillCopycatPacket::material,
      CatnipStreamCodecBuilders.nullable(ByteBufCodecs.stringUtf8(256)),
      FillCopycatPacket::property,
      FillCopycatPacket::new
   );

   public void handle(ServerPlayer sender) {
      Level level = sender.level();
      if (level.isLoaded(this.pos)) {
         BlockState state = level.getBlockState(this.pos);
         if (state.getBlock() instanceof IMultiStateCopycatBlock copycatBlock) {
            BlockState var6 = IMultiStateCopycatBlock.getMaterial(level, this.pos, this.property);
            copycatBlock.fillEmptyParts(level, this.pos, state, this.material);
            copycatBlock.getCopycatBlockEntity(level, this.pos).setMaterial(this.property, var6);
         }
      }
   }

   public PacketTypeProvider getTypeProvider() {
      return CCPackets.FILL_COPYCAT;
   }
}
