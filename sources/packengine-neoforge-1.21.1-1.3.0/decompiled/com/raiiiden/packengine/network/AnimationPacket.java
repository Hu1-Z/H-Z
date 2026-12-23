package com.raiiiden.packengine.network;

import com.raiiiden.packengine.client.anim.ClientAnimationHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record AnimationPacket(int holderId, ResourceLocation item, String trigger, boolean stop) {
   public static void encode(AnimationPacket msg, FriendlyByteBuf buf) {
      buf.writeVarInt(msg.holderId);
      buf.writeResourceLocation(msg.item);
      buf.writeUtf(msg.trigger);
      buf.writeBoolean(msg.stop);
   }

   public static AnimationPacket decode(FriendlyByteBuf buf) {
      return new AnimationPacket(buf.readVarInt(), buf.readResourceLocation(), buf.readUtf(), buf.readBoolean());
   }

   public static void handle(AnimationPacket msg) {
      ClientAnimationHandler.handle(msg);
   }
}
