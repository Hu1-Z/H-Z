package net.mehvahdjukaar.supplementaries.common.network;

import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.PulleyCooperationData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;

public class ClientBoundPulleyAttemptPacket implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, ClientBoundPulleyAttemptPacket> CODEC = Message.makeType(
      Supplementaries.res("s2c_pulley_attempt"), ClientBoundPulleyAttemptPacket::new
   );
   public final BlockPos pos;
   public final int animationTicks;
   public final Direction pushDir;
   public final long tick;

   public ClientBoundPulleyAttemptPacket(BlockPos pos, int animationTicks, Direction pushDir, long tick) {
      this.pos = pos;
      this.animationTicks = animationTicks;
      this.pushDir = pushDir;
      this.tick = tick;
   }

   public ClientBoundPulleyAttemptPacket(RegistryFriendlyByteBuf buffer) {
      this.pos = buffer.readBlockPos();
      this.animationTicks = buffer.readVarInt();
      this.pushDir = (Direction)buffer.readEnum(Direction.class);
      this.tick = buffer.readVarLong();
   }

   public void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeBlockPos(this.pos);
      buffer.writeVarInt(this.animationTicks);
      buffer.writeEnum(this.pushDir);
      buffer.writeVarLong(this.tick);
   }

   public void handle(Context context) {
      PulleyCooperationData.markAttemptingClient(this.pos, this.animationTicks, this.pushDir, this.tick);
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}
