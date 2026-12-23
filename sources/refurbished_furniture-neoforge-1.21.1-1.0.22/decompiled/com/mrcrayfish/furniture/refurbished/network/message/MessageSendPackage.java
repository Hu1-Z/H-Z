package com.mrcrayfish.furniture.refurbished.network.message;

import com.mrcrayfish.framework.api.network.MessageContext;
import com.mrcrayfish.furniture.refurbished.network.play.ServerPlayHandler;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;

public record MessageSendPackage(UUID mailboxId, @Nullable String message) {
   public static final StreamCodec<RegistryFriendlyByteBuf, MessageSendPackage> STREAM_CODEC = StreamCodec.of((buf, message) -> {
      buf.writeUUID(message.mailboxId);
      buf.writeUtf(StringUtils.truncate(message.message, 1024));
   }, buf -> new MessageSendPackage(buf.readUUID(), buf.readUtf()));

   public static void handle(MessageSendPackage message, MessageContext context) {
      context.execute(() -> ServerPlayHandler.handleMessageSendPackage(message, (Player)context.getPlayer().orElse(null), context));
      context.setHandled(true);
   }

   @Nullable
   public String message() {
      return !this.message.isBlank() ? this.message : null;
   }
}
