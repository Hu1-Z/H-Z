package dev.rilith.swinginglanterns.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;

public record AddonActionPayload(String action, long blockPos, int data) implements CustomPacketPayload {
   public static final ResourceLocation CHANNEL_ID = ResourceLocation.fromNamespaceAndPath("swinginglanterns", "addon_action");
   public static final Type<AddonActionPayload> ID = new Type(CHANNEL_ID);
   public static final StreamCodec<RegistryFriendlyByteBuf, AddonActionPayload> CODEC = StreamCodec.composite(
      ByteBufCodecs.stringUtf8(64),
      AddonActionPayload::action,
      ByteBufCodecs.VAR_LONG,
      AddonActionPayload::blockPos,
      ByteBufCodecs.VAR_INT,
      AddonActionPayload::data,
      AddonActionPayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return ID;
   }
}
