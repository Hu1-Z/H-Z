package snownee.kiwi.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public interface PlayPacketHandler<T extends CustomPacketPayload> {
   void handle(T var1, PayloadContext var2);

   StreamCodec<RegistryFriendlyByteBuf, T> streamCodec();

   default void register(KNetworking networking, Type<?> type, KiwiPacket.Direction direction) {
      networking.registerPlayHandler((Type<T>)type, this, direction);
   }
}
