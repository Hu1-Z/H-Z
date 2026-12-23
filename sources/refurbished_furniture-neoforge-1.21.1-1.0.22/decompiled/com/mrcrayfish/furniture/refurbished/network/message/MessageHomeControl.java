package com.mrcrayfish.furniture.refurbished.network.message;

import com.mrcrayfish.framework.api.network.MessageContext;
import com.mrcrayfish.furniture.refurbished.network.play.ServerPlayHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;

public class MessageHomeControl {
   public record Toggle(BlockPos pos) {
      public static final StreamCodec<RegistryFriendlyByteBuf, MessageHomeControl.Toggle> STREAM_CODEC = StreamCodec.of(
         (buf, message) -> buf.writeBlockPos(message.pos), buf -> new MessageHomeControl.Toggle(buf.readBlockPos())
      );

      public static void handle(MessageHomeControl.Toggle message, MessageContext context) {
         context.execute(() -> ServerPlayHandler.handleMessageHomeControlToggle(message, (Player)context.getPlayer().orElse(null)));
         context.setHandled(true);
      }
   }

   public record UpdateAll(boolean state) {
      public static final StreamCodec<RegistryFriendlyByteBuf, MessageHomeControl.UpdateAll> STREAM_CODEC = StreamCodec.of(
         (buf, message) -> buf.writeBoolean(message.state), buf -> new MessageHomeControl.UpdateAll(buf.readBoolean())
      );

      public static void handle(MessageHomeControl.UpdateAll message, MessageContext context) {
         context.execute(() -> ServerPlayHandler.handleMessageHomeControlUpdateAll(message, (Player)context.getPlayer().orElse(null)));
         context.setHandled(true);
      }
   }
}
