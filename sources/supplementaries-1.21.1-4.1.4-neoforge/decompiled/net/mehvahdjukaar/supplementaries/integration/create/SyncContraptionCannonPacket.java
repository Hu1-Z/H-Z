package net.mehvahdjukaar.supplementaries.integration.create;

import java.util.Optional;
import java.util.UUID;
import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.BallisticData;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.integration.CreateCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

public record SyncContraptionCannonPacket(
   UUID contraptionId,
   BlockPos localPos,
   Quaternionf localRot,
   byte firePower,
   boolean ignite,
   boolean stopControlling,
   Optional<BallisticData> ballisticData,
   @Nullable UUID userEntityId
) implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, SyncContraptionCannonPacket> CODEC = Message.makeType(
      Supplementaries.res("sync_contraption_cannon"), SyncContraptionCannonPacket::new
   );

   public SyncContraptionCannonPacket(RegistryFriendlyByteBuf buf) {
      this(
         buf.readUUID(),
         buf.readBlockPos(),
         (Quaternionf)ByteBufCodecs.QUATERNIONF.decode(buf),
         buf.readByte(),
         buf.readBoolean(),
         buf.readBoolean(),
         buf.readOptional(BallisticData.STREAM_CODEC),
         (UUID)buf.readOptional(b -> b.readUUID()).orElse(null)
      );
   }

   public void write(RegistryFriendlyByteBuf buf) {
      buf.writeUUID(this.contraptionId);
      buf.writeBlockPos(this.localPos);
      ByteBufCodecs.QUATERNIONF.encode(buf, this.localRot);
      buf.writeByte(this.firePower);
      buf.writeBoolean(this.ignite);
      buf.writeBoolean(this.stopControlling);
      buf.writeOptional(this.ballisticData, BallisticData.STREAM_CODEC);
      buf.writeOptional(Optional.ofNullable(this.userEntityId), (b, value) -> b.writeUUID(value));
   }

   public void handle(Context context) {
      Level level = context.getPlayer().level();
      if (level.isClientSide) {
         this.applyToRenderBlockEntity(level);
      } else if (level instanceof ServerLevel sl) {
         this.relayAndPersist(sl);
      }
   }

   private void applyToRenderBlockEntity(Level level) {
      Entity contraption = CreateCompat.findContraption(level, this.contraptionId);
      if (contraption != null) {
         if (CreateCompat.getClientBlockEntity(contraption, this.localPos) instanceof CannonBlockTile cannon) {
            cannon.setTrustedInternalAttributes(this.localRot, this.firePower, this.ignite, null, this.ballisticData.orElse(null));
            if (this.stopControlling) {
               cannon.setCurrentUser(null);
            }
         }
      }
   }

   private void relayAndPersist(ServerLevel level) {
      Entity contraption = CreateCompat.findContraption(level, this.contraptionId);
      if (contraption != null) {
         CreateCompat.persistCannonAim(contraption, this.localPos, this.localRot, this.firePower);
         NetworkHelper.sendToAllClientPlayersInDefaultRange(
            level,
            contraption.blockPosition(),
            new SyncContraptionCannonPacket(
               this.contraptionId, this.localPos, this.localRot, this.firePower, this.ignite, this.stopControlling, this.ballisticData, this.userEntityId
            )
         );
      }
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}
