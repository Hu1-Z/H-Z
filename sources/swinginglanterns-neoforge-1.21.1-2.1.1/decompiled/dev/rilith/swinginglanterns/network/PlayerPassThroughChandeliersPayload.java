package dev.rilith.swinginglanterns.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;

public record PlayerPassThroughChandeliersPayload() implements CustomPacketPayload {
   public static final PlayerPassThroughChandeliersPayload INSTANCE = new PlayerPassThroughChandeliersPayload();
   public static final ResourceLocation CHANNEL_ID = ResourceLocation.fromNamespaceAndPath("swinginglanterns", "player_pass_through_chandeliers");
   public static final Type<PlayerPassThroughChandeliersPayload> ID = new Type(CHANNEL_ID);
   public static final StreamCodec<RegistryFriendlyByteBuf, PlayerPassThroughChandeliersPayload> CODEC = StreamCodec.unit(INSTANCE);

   public Type<? extends CustomPacketPayload> type() {
      return ID;
   }
}
