package dev.rilith.swinginglanterns.network;

import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;

public record AddonActionsPayload(List<String> actions) implements CustomPacketPayload {
   public static final ResourceLocation CHANNEL_ID = ResourceLocation.fromNamespaceAndPath("swinginglanterns", "addon_actions");
   public static final Type<AddonActionsPayload> ID = new Type(CHANNEL_ID);
   public static final StreamCodec<RegistryFriendlyByteBuf, AddonActionsPayload> CODEC = StreamCodec.composite(
      ByteBufCodecs.stringUtf8(64).apply(ByteBufCodecs.list(64)), AddonActionsPayload::actions, AddonActionsPayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return ID;
   }
}
