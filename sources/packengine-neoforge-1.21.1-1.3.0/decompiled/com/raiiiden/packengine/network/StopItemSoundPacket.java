package com.raiiiden.packengine.network;

import com.raiiiden.packengine.client.sound.PackEngineSoundManager;
import net.minecraft.network.FriendlyByteBuf;

public record StopItemSoundPacket(int ownerId, int groupMask) {
   public static void encode(StopItemSoundPacket msg, FriendlyByteBuf buf) {
      buf.writeVarInt(msg.ownerId);
      buf.writeByte(msg.groupMask);
   }

   public static StopItemSoundPacket decode(FriendlyByteBuf buf) {
      return new StopItemSoundPacket(buf.readVarInt(), buf.readByte());
   }

   public static void handle(StopItemSoundPacket msg) {
      PackEngineSoundManager.stop(msg.ownerId(), msg.groupMask());
   }
}
