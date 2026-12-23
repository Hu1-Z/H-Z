package net.mehvahdjukaar.supplementaries.common.network;

import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BlackboardBlockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

public class ServerBoundSetBlackboardPacket implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, ServerBoundSetBlackboardPacket> CODEC = Message.makeType(
      Supplementaries.res("c2s_set_blackboard"), ServerBoundSetBlackboardPacket::new
   );
   private final BlockPos pos;
   private final byte[][] pixels;

   public ServerBoundSetBlackboardPacket(FriendlyByteBuf buf) {
      this.pos = buf.readBlockPos();
      this.pixels = new byte[16][16];

      for (int i = 0; i < this.pixels.length; i++) {
         this.pixels[i] = buf.readByteArray(16);
      }
   }

   public ServerBoundSetBlackboardPacket(BlockPos pos, byte[][] pixels) {
      this.pos = pos;
      this.pixels = pixels;
   }

   public void write(RegistryFriendlyByteBuf buf) {
      buf.writeBlockPos(this.pos);

      for (byte[] pixel : this.pixels) {
         buf.writeByteArray(pixel);
      }
   }

   public void handle(Context context) {
      if (context.getPlayer() instanceof ServerPlayer player) {
         Level level = player.level();
         BlockPos pos = this.pos;
         if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof BlackboardBlockTile board && board.tryAcceptingClientPixels(player, this.pixels)) {
            board.setChanged();
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
         }
      }
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}
