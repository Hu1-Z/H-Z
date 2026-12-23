package net.mehvahdjukaar.supplementaries.common.network;

import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.tiles.PresentBlockTile;
import net.mehvahdjukaar.supplementaries.common.inventories.PresentContainerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public record ServerBoundSetPresentPacket(BlockPos pos, boolean packed, String recipient, String description) implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, ServerBoundSetPresentPacket> CODEC = Message.makeType(
      Supplementaries.res("c2s_set_present"), ServerBoundSetPresentPacket::new
   );

   public ServerBoundSetPresentPacket(RegistryFriendlyByteBuf buf) {
      this(buf.readBlockPos(), buf.readBoolean(), buf.readUtf(64), buf.readUtf(512));
   }

   public void write(RegistryFriendlyByteBuf buf) {
      buf.writeBlockPos(this.pos);
      buf.writeBoolean(this.packed);
      buf.writeUtf(this.recipient);
      buf.writeUtf(this.description);
   }

   public void handle(Context context) {
      if (context.getPlayer() instanceof ServerPlayer player) {
         Level level = player.level();
         if (level.hasChunkAt(this.pos)
            && level.getBlockEntity(this.pos) instanceof PresentBlockTile present
            && player.containerMenu instanceof PresentContainerMenu menu
            && menu.getContainer() == present) {
            present.updateState(this.packed, this.recipient, player.getName().getString(), this.description, player);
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
