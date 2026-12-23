package net.lionarius.skinrestorer.compat.skinshuffle;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import org.jetbrains.annotations.NotNull;

public record SkinShuffleHandshakePayload() implements CustomPacketPayload {
   public static final SkinShuffleHandshakePayload INSTANCE = new SkinShuffleHandshakePayload();
   public static final Type<SkinShuffleHandshakePayload> PACKET_ID = new Type(SkinShuffleCompatibility.resourceLocation("handshake"));
   public static final StreamCodec<FriendlyByteBuf, SkinShuffleHandshakePayload> PACKET_CODEC = StreamCodec.unit(INSTANCE);

   public @NotNull Type<? extends CustomPacketPayload> type() {
      return PACKET_ID;
   }
}
