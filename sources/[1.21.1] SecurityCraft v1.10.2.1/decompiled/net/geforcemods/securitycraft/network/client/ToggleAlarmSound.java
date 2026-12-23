package net.geforcemods.securitycraft.network.client;

import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.AlarmBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ToggleAlarmSound(BlockPos bePos, boolean shouldPlay, int soundX, int soundY, int soundZ, float volume, long seed) implements CustomPacketPayload {
   public static final Type<ToggleAlarmSound> TYPE = new Type(SecurityCraft.resLoc("toggle_alarm_sound"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ToggleAlarmSound> STREAM_CODEC = NeoForgeStreamCodecs.composite(
      BlockPos.STREAM_CODEC,
      ToggleAlarmSound::bePos,
      ByteBufCodecs.BOOL,
      ToggleAlarmSound::shouldPlay,
      ByteBufCodecs.VAR_INT,
      ToggleAlarmSound::soundX,
      ByteBufCodecs.VAR_INT,
      ToggleAlarmSound::soundY,
      ByteBufCodecs.VAR_INT,
      ToggleAlarmSound::soundZ,
      ByteBufCodecs.FLOAT,
      ToggleAlarmSound::volume,
      ByteBufCodecs.VAR_LONG,
      ToggleAlarmSound::seed,
      ToggleAlarmSound::new
   );

   private ToggleAlarmSound(BlockPos bePos, boolean shouldPlay, float volume, long seed) {
      this(bePos, shouldPlay, (int)(bePos.getX() * 8.0F), (int)(bePos.getY() * 8.0F), (int)(bePos.getZ() * 8.0F), volume, seed);
   }

   public static ToggleAlarmSound off(BlockPos bePos) {
      return new ToggleAlarmSound(bePos, false, 0.0F, 0L);
   }

   public static ToggleAlarmSound on(BlockPos bePos, float volume, long seed) {
      return new ToggleAlarmSound(bePos, true, volume, seed);
   }

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public double getX() {
      return this.soundX / 8.0F;
   }

   public double getY() {
      return this.soundY / 8.0F;
   }

   public double getZ() {
      return this.soundZ / 8.0F;
   }

   public void handle(IPayloadContext ctx) {
      Level level = ctx.player().level();
      if (level.getBlockEntity(this.bePos) instanceof AlarmBlockEntity be) {
         if (this.shouldPlay) {
            be.playSound(level, this.getX(), this.getY(), this.getZ(), this.volume, this.seed);
         } else {
            be.stopPlayingSound();
         }
      }
   }
}
