package net.mehvahdjukaar.supplementaries.common.network;

import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.misc.TileOrEntityTarget;
import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.BallisticData;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;

public record SyncCannonPacket(
   Quaternionf localRot, byte firePower, boolean ignite, boolean stopControlling, Optional<BallisticData> ballisticData, TileOrEntityTarget target
) implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, SyncCannonPacket> CODEC = Message.makeType(
      Supplementaries.res("sync_cannon"), SyncCannonPacket::new
   );

   public SyncCannonPacket(FriendlyByteBuf buf) {
      this(
         (Quaternionf)ByteBufCodecs.QUATERNIONF.decode(buf),
         buf.readByte(),
         buf.readBoolean(),
         buf.readBoolean(),
         buf.readOptional(BallisticData.STREAM_CODEC),
         TileOrEntityTarget.read(buf)
      );
   }

   public void write(RegistryFriendlyByteBuf buf) {
      ByteBufCodecs.QUATERNIONF.encode(buf, this.localRot);
      buf.writeByte(this.firePower);
      buf.writeBoolean(this.ignite);
      buf.writeBoolean(this.stopControlling);
      buf.writeOptional(this.ballisticData, BallisticData.STREAM_CODEC);
      this.target.write(buf);
   }

   public void handle(Context context) {
      Level level = context.getPlayer().level();
      BlockPos targetPos = this.target.getPos();
      if (targetPos == null || level.isLoaded(targetPos)) {
         if (!(this.target.findTileOrContainedTile(level) instanceof CannonBlockTile cannon)) {
            Supplementaries.LOGGER.warn("Cannon not found: {}", this.target);
         } else {
            if (level.isClientSide) {
               cannon.setTrustedInternalAttributes(this.localRot, this.firePower, this.ignite, null, this.ballisticData.orElse(null));
               if (this.stopControlling) {
                  cannon.setCurrentUser(null);
               }
            } else if (context.getPlayer() instanceof ServerPlayer player) {
               if (!this.localRot.isFinite() || this.localRot.lengthSquared() == 0.0F) {
                  return;
               }

               BlockPos cannonPos = BlockPos.containing(cannon.getGlobalPosition(1.0F));
               if (cannon.isCloseEnoughToUse(player, cannonPos) && cannon.canBeUsedBy(cannonPos, player)) {
                  cannon.setTrustedInternalAttributes(this.localRot, this.firePower, this.ignite, player, null);
                  cannon.setChanged();
                  if (this.stopControlling) {
                     cannon.setCurrentUser(null);
                     if (cannon.isRider(player) && !cannon.isFiring()) {
                        cannon.dismount();
                     }
                  }

                  cannon.syncToClients(this.ignite);
               } else {
                  Supplementaries.LOGGER.warn("Player {} tried to control cannon {} without permission", player.getName().getString(), this.target);
               }
            }
         }
      }
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}
