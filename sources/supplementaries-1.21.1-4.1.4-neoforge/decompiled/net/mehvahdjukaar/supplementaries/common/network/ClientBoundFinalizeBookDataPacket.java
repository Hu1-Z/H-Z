package net.mehvahdjukaar.supplementaries.common.network;

import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;

public class ClientBoundFinalizeBookDataPacket implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, ClientBoundFinalizeBookDataPacket> CODEC = Message.makeType(
      Supplementaries.res("sync_books"), ClientBoundFinalizeBookDataPacket::new
   );

   public ClientBoundFinalizeBookDataPacket() {
   }

   public ClientBoundFinalizeBookDataPacket(RegistryFriendlyByteBuf buf) {
   }

   public void write(RegistryFriendlyByteBuf buf) {
   }

   public void handle(Context context) {
      ClientReceivers.handleFinalizeBookData(this);
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}
