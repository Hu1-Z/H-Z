package net.mehvahdjukaar.supplementaries.common.network;

import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.tiles.TrappedPresentBlockTile;
import net.mehvahdjukaar.supplementaries.common.inventories.TrappedPresentContainerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public record ServerBoundSetTrappedPresentPacket(BlockPos pos, boolean packed) implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, ServerBoundSetTrappedPresentPacket> CODEC = Message.makeType(
      Supplementaries.res("c2s_set_trapped_present"), ServerBoundSetTrappedPresentPacket::new
   );

   public ServerBoundSetTrappedPresentPacket(FriendlyByteBuf buf) {
      this(buf.readBlockPos(), buf.readBoolean());
   }

   public void write(RegistryFriendlyByteBuf buf) {
      buf.writeBlockPos(this.pos);
      buf.writeBoolean(this.packed);
   }

   public void handle(Context context) {
      if (context.getPlayer() instanceof ServerPlayer player) {
         Level level = player.level();
         if (level.hasChunkAt(this.pos)
            && level.getBlockEntity(this.pos) instanceof TrappedPresentBlockTile present
            && player.containerMenu instanceof TrappedPresentContainerMenu menu
            && menu.getContainer() == present) {
            present.updateState(this.packed);
            BlockState state = level.getBlockState(this.pos);
            present.setChanged();
            level.sendBlockUpdated(this.pos, state, state, 3);
            if (this.packed) {
               player.doCloseContainer();
            }
         }
      }
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}
