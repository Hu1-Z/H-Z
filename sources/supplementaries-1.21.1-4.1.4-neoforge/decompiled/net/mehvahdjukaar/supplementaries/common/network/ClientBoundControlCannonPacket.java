package net.mehvahdjukaar.supplementaries.common.network;

import net.mehvahdjukaar.moonlight.api.misc.TileOrEntityTarget;
import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;

public record ClientBoundControlCannonPacket(TileOrEntityTarget target) implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, ClientBoundControlCannonPacket> CODEC = Message.makeType(
      Supplementaries.res("s2c_control_cannon"), ClientBoundControlCannonPacket::new
   );

   public ClientBoundControlCannonPacket(RegistryFriendlyByteBuf buf) {
      this(TileOrEntityTarget.read(buf));
   }

   public void write(RegistryFriendlyByteBuf buf) {
      this.target.write(buf);
   }

   public void handle(Context context) {
      ClientReceivers.handleCannonControlPacket(this);
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}
