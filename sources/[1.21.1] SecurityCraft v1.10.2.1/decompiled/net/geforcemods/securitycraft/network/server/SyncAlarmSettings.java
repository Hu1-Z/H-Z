package net.geforcemods.securitycraft.network.server;

import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.AlarmBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncAlarmSettings(BlockPos pos, ResourceLocation soundEvent, float pitch, int soundLength) implements CustomPacketPayload {
   public static final Type<SyncAlarmSettings> TYPE = new Type(SecurityCraft.resLoc("sync_alarm_settings"));
   public static final StreamCodec<RegistryFriendlyByteBuf, SyncAlarmSettings> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC,
      SyncAlarmSettings::pos,
      ResourceLocation.STREAM_CODEC,
      SyncAlarmSettings::soundEvent,
      ByteBufCodecs.FLOAT,
      SyncAlarmSettings::pitch,
      ByteBufCodecs.VAR_INT,
      SyncAlarmSettings::soundLength,
      SyncAlarmSettings::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public void handle(IPayloadContext ctx) {
      Player player = ctx.player();
      if (!player.isSpectator() && player.level().getBlockEntity(this.pos) instanceof AlarmBlockEntity be && be.isOwnedBy(player)) {
         if (!this.soundEvent.equals(be.getSound().getLocation())) {
            be.setSound(this.soundEvent);
         }

         if (this.pitch != be.getPitch()) {
            be.setPitch(this.pitch);
         }

         if (this.soundLength != be.getSoundLength()) {
            be.setSoundLength(this.soundLength);
         }

         player.level().sendBlockUpdated(this.pos, be.getBlockState(), be.getBlockState(), 3);
      }
   }
}
