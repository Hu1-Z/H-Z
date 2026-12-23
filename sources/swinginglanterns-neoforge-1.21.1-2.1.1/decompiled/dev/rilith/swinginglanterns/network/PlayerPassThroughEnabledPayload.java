package dev.rilith.swinginglanterns.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;

public record PlayerPassThroughEnabledPayload() implements CustomPacketPayload {
   public static final PlayerPassThroughEnabledPayload INSTANCE = new PlayerPassThroughEnabledPayload();
   public static final ResourceLocation CHANNEL_ID = ResourceLocation.fromNamespaceAndPath("swinginglanterns", "player_pass_through_enabled");
   public static final Type<PlayerPassThroughEnabledPayload> ID = new Type(CHANNEL_ID);
   public static final StreamCodec<RegistryFriendlyByteBuf, PlayerPassThroughEnabledPayload> CODEC = StreamCodec.unit(INSTANCE);

   public Type<? extends CustomPacketPayload> type() {
      return ID;
   }
}
