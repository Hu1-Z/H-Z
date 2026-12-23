package net.geforcemods.securitycraft.network.server;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import net.geforcemods.securitycraft.SCStreamCodecs;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.KeycardReaderBlockEntity;
import net.geforcemods.securitycraft.inventory.KeycardReaderMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncKeycardSettings(BlockPos pos, boolean[] acceptedLevels, int signature, boolean link, Optional<String> usableBy) implements CustomPacketPayload {
   public static final Type<SyncKeycardSettings> TYPE = new Type(SecurityCraft.resLoc("sync_keycard_settings"));
   public static final StreamCodec<RegistryFriendlyByteBuf, SyncKeycardSettings> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC,
      SyncKeycardSettings::pos,
      SCStreamCodecs.BOOLEAN_ARRAY,
      SyncKeycardSettings::acceptedLevels,
      ByteBufCodecs.VAR_INT,
      SyncKeycardSettings::signature,
      ByteBufCodecs.BOOL,
      SyncKeycardSettings::link,
      ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8),
      SyncKeycardSettings::usableBy,
      SyncKeycardSettings::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public void handle(IPayloadContext ctx) {
      Player player = ctx.player();
      if (!player.isSpectator() && player.level().getBlockEntity(this.pos) instanceof KeycardReaderBlockEntity be) {
         boolean isOwner = be.isOwnedBy(player);
         if (isOwner || be.isAllowed(player)) {
            if (isOwner) {
               be.setAcceptedLevels(this.acceptedLevels);
               be.setSignature(this.signature);
            }

            if (this.link && player.containerMenu instanceof KeycardReaderMenu keycardReaderContainer) {
               keycardReaderContainer.link(this.usableBy);
            }
         }
      }
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         SyncKeycardSettings skc = (SyncKeycardSettings)obj;
         return this.pos != null
            && this.pos.equals(skc.pos)
            && Arrays.equals(this.acceptedLevels, skc.acceptedLevels)
            && this.signature == skc.signature
            && this.link == skc.link;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int arrayHash = Arrays.hashCode(this.acceptedLevels);
      return Objects.hash(this.pos, arrayHash, this.signature, this.link);
   }

   @Override
   public String toString() {
      return "SyncKeycardSettings{pos="
         + this.pos
         + ", acceptedLevels="
         + Arrays.toString(this.acceptedLevels)
         + ", signature="
         + this.signature
         + ", link="
         + this.link
         + "}";
   }
}
