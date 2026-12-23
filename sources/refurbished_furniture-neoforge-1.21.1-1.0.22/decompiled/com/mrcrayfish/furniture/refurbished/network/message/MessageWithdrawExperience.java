package com.mrcrayfish.furniture.refurbished.network.message;

import com.mrcrayfish.framework.api.network.MessageContext;
import com.mrcrayfish.furniture.refurbished.network.play.ServerPlayHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;

public record MessageWithdrawExperience() {
   public static final StreamCodec<RegistryFriendlyByteBuf, MessageWithdrawExperience> STREAM_CODEC = StreamCodec.unit(new MessageWithdrawExperience());

   public static void handle(MessageWithdrawExperience message, MessageContext context) {
      context.execute(() -> ServerPlayHandler.handleMessageWithdrawExperience(message, (Player)context.getPlayer().orElse(null)));
      context.setHandled(true);
   }
}
