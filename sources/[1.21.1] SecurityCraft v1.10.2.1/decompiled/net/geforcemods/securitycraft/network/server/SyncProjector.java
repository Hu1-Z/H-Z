package net.geforcemods.securitycraft.network.server;

import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.ProjectorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncProjector(BlockPos pos, int data, SyncProjector.DataType dataType) implements CustomPacketPayload {
   public static final Type<SyncProjector> TYPE = new Type(SecurityCraft.resLoc("sync_projector"));
   public static final StreamCodec<RegistryFriendlyByteBuf, SyncProjector> STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, SyncProjector>() {
      public SyncProjector decode(RegistryFriendlyByteBuf buf) {
         BlockPos pos = buf.readBlockPos();
         SyncProjector.DataType dataType = (SyncProjector.DataType)buf.readEnum(SyncProjector.DataType.class);
         return dataType.isBoolean ? new SyncProjector(pos, buf.readBoolean() ? 1 : 0, dataType) : new SyncProjector(pos, buf.readVarInt(), dataType);
      }

      public void encode(RegistryFriendlyByteBuf buf, SyncProjector packet) {
         buf.writeBlockPos(packet.pos);
         buf.writeEnum(packet.dataType);
         if (packet.dataType.isBoolean) {
            buf.writeBoolean(packet.data == 1);
         } else {
            buf.writeVarInt(packet.data);
         }
      }
   };

   public SyncProjector(BlockPos pos, BlockState state) {
      this(pos, Block.getId(state), SyncProjector.DataType.BLOCK_STATE);
   }

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public void handle(IPayloadContext ctx) {
      Player player = ctx.player();
      Level level = player.level();
      if (!player.isSpectator() && level.isLoaded(this.pos) && level.getBlockEntity(this.pos) instanceof ProjectorBlockEntity be && be.isOwnedBy(player)) {
         BlockState state = level.getBlockState(this.pos);
         switch (this.dataType) {
            case WIDTH:
               be.setProjectionWidth(this.data);
               break;
            case HEIGHT:
               be.setProjectionHeight(this.data);
               break;
            case RANGE:
               be.setProjectionRange(this.data);
               break;
            case OFFSET:
               be.setProjectionOffset(this.data);
               break;
            case HORIZONTAL:
               be.setHorizontal(this.data == 1);
               break;
            case OVERRIDING_BLOCKS:
               be.setOverridingBlocks(this.data == 1);
               break;
            case BLOCK_STATE:
               be.setProjectedState(Block.stateById(this.data));
               break;
            case INVALID:
               throw new UnsupportedOperationException("Invalid sync projector payload received!");
         }

         level.sendBlockUpdated(this.pos, state, state, 2);
      }
   }

   public enum DataType {
      WIDTH,
      HEIGHT,
      RANGE,
      OFFSET,
      HORIZONTAL(true),
      OVERRIDING_BLOCKS(true),
      BLOCK_STATE,
      INVALID;

      public final boolean isBoolean;

      DataType() {
         this(false);
      }

      DataType(boolean isBoolean) {
         this.isBoolean = isBoolean;
      }
   }
}
