package net.mehvahdjukaar.supplementaries.common.network;

import java.util.Map;
import java.util.UUID;
import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;

public record ClientBoundSendLoginPacket(Map<UUID, String> usernameCache) implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, ClientBoundSendLoginPacket> CODEC = Message.makeType(
      Supplementaries.res("s2c_send_login"), ClientBoundSendLoginPacket::new
   );

   public ClientBoundSendLoginPacket(RegistryFriendlyByteBuf buf) {
      this(buf.readMap(FriendlyByteBuf::readUUID, new StreamDecoder<FriendlyByteBuf, String>() {
         public String decode(FriendlyByteBuf buffer) {
            return buffer.readUtf();
         }
      }));
   }

   public void write(RegistryFriendlyByteBuf buf) {
      buf.writeMap(this.usernameCache, FriendlyByteBuf::writeUUID, new StreamEncoder<FriendlyByteBuf, String>() {
         public void encode(FriendlyByteBuf buffer, String value) {
            buffer.writeUtf(value);
         }
      });
   }

   public void handle(Context context) {
      ClientReceivers.handleLoginPacket(this);
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}
