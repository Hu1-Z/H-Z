package net.mehvahdjukaar.supplementaries.common.network;

import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;

public class ClientBoundDisplayClockTimePacket implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, ClientBoundDisplayClockTimePacket> CODEC = Message.makeType(
      Supplementaries.res("show_time"), ClientBoundDisplayClockTimePacket::new
   );
   public final Optional<Long> time;

   public ClientBoundDisplayClockTimePacket(long time, boolean natural) {
      this.time = natural ? Optional.empty() : Optional.of(time);
   }

   public ClientBoundDisplayClockTimePacket(RegistryFriendlyByteBuf buf) {
      this.time = buf.readOptional(object -> buf.readVarLong());
   }

   public void write(RegistryFriendlyByteBuf buf) {
      buf.writeOptional(this.time, FriendlyByteBuf::writeVarLong);
   }

   public void handle(Context context) {
      ClientReceivers.showTime(this);
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}
