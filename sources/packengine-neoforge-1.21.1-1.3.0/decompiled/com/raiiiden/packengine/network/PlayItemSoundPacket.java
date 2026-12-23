package com.raiiiden.packengine.network;

import com.raiiiden.packengine.client.sound.PackEngineSoundManager;
import com.raiiiden.packengine.runtime.SoundGroup;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record PlayItemSoundPacket(int ownerId, int boundId, double x, double y, double z, ResourceLocation sound, float volume, float pitch, SoundGroup group) {
   public static void encode(PlayItemSoundPacket msg, FriendlyByteBuf buf) {
      buf.writeVarInt(msg.ownerId);
      buf.writeVarInt(msg.boundId);
      buf.writeDouble(msg.x);
      buf.writeDouble(msg.y);
      buf.writeDouble(msg.z);
      buf.writeResourceLocation(msg.sound);
      buf.writeFloat(msg.volume);
      buf.writeFloat(msg.pitch);
      buf.writeByte(msg.group.ordinal());
   }

   public static PlayItemSoundPacket decode(FriendlyByteBuf buf) {
      return new PlayItemSoundPacket(
         buf.readVarInt(),
         buf.readVarInt(),
         buf.readDouble(),
         buf.readDouble(),
         buf.readDouble(),
         buf.readResourceLocation(),
         buf.readFloat(),
         buf.readFloat(),
         SoundGroup.byId(buf.readByte())
      );
   }

   public static void handle(PlayItemSoundPacket msg) {
      PackEngineSoundManager.play(msg);
   }
}
