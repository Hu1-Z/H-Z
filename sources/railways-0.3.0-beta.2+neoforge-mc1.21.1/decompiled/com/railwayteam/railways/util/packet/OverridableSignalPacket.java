package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.content.distant_signals.IOverridableSignal;
import com.railwayteam.railways.multiloader.S2CPacket;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.SignalState;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

public class OverridableSignalPacket implements S2CPacket {
   final BlockPos blockPos;
   @Nullable
   final BlockPos signalPos;
   final SignalState signalState;
   final int ticks;
   final boolean distantSignal;

   public OverridableSignalPacket(BlockPos displayPos, @Nullable BlockPos signalPos, SignalState signalState, int ticks, boolean distantSignal) {
      this.blockPos = displayPos;
      this.signalPos = signalPos;
      this.signalState = signalState;
      this.ticks = ticks;
      this.distantSignal = distantSignal;
   }

   public OverridableSignalPacket(FriendlyByteBuf buf) {
      this.blockPos = buf.readBlockPos();
      if (buf.readBoolean()) {
         this.signalPos = buf.readBlockPos();
      } else {
         this.signalPos = null;
      }

      this.signalState = SignalState.values()[buf.readInt()];
      this.ticks = buf.readInt();
      this.distantSignal = buf.readBoolean();
   }

   @Override
   public void write(FriendlyByteBuf buffer) {
      buffer.writeBlockPos(this.blockPos);
      buffer.writeBoolean(this.signalPos != null);
      if (this.signalPos != null) {
         buffer.writeBlockPos(this.signalPos);
      }

      buffer.writeInt(this.signalState.ordinal());
      buffer.writeInt(this.ticks);
      buffer.writeBoolean(this.distantSignal);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void handle(Minecraft mc) {
      Level level = mc.level;
      if (level != null && level.getBlockEntity(this.blockPos) instanceof IOverridableSignal overridableSignal) {
         SignalBlockEntity signalBE = null;
         if (this.signalPos != null && level.getBlockEntity(this.signalPos) instanceof SignalBlockEntity signal) {
            signalBE = signal;
         }

         overridableSignal.railways$refresh(signalBE, this.signalState, this.ticks, this.distantSignal);
      }
   }
}
