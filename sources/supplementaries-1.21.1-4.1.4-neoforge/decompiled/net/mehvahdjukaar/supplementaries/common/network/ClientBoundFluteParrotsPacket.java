package net.mehvahdjukaar.supplementaries.common.network;

import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;
import net.minecraft.world.entity.Entity;

public record ClientBoundFluteParrotsPacket(int playerId, boolean playing) implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, ClientBoundFluteParrotsPacket> CODEC = Message.makeType(
      Supplementaries.res("s2c_flute_parrots"), ClientBoundFluteParrotsPacket::new
   );

   public ClientBoundFluteParrotsPacket(RegistryFriendlyByteBuf buf) {
      this(buf.readVarInt(), buf.readBoolean());
   }

   public ClientBoundFluteParrotsPacket(Entity player, boolean started) {
      this(player.getId(), started);
   }

   public void write(RegistryFriendlyByteBuf buf) {
      buf.writeVarInt(this.playerId);
      buf.writeBoolean(this.playing);
   }

   public void handle(Context context) {
      ClientReceivers.handleParrotPacket(this);
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}
