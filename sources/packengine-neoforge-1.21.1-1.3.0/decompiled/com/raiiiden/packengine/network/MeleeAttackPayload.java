package com.raiiiden.packengine.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;

public record MeleeAttackPayload(int action) implements CustomPacketPayload {
   public static final Type<MeleeAttackPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("packengine", "melee_attack"));
   public static final StreamCodec<FriendlyByteBuf, MeleeAttackPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeByte(payload.action), buf -> new MeleeAttackPayload(buf.readByte())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
