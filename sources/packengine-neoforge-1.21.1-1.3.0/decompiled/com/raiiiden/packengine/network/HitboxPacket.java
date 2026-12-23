package com.raiiiden.packengine.network;

import com.raiiiden.packengine.client.MeleeFeedback;
import net.minecraft.network.FriendlyByteBuf;

public record HitboxPacket(double[] segments, float radius, int hits, float kickPitch, float kickYaw) {
   private static final int MAX_SEGMENTS = 64;

   public static void encode(HitboxPacket msg, FriendlyByteBuf buf) {
      int count = Math.min(msg.segments.length / 6, 64);
      buf.writeVarInt(count);

      for (int i = 0; i < count * 6; i++) {
         buf.writeDouble(msg.segments[i]);
      }

      buf.writeFloat(msg.radius);
      buf.writeVarInt(msg.hits);
      buf.writeFloat(msg.kickPitch);
      buf.writeFloat(msg.kickYaw);
   }

   public static HitboxPacket decode(FriendlyByteBuf buf) {
      int count = Math.min(buf.readVarInt(), 64);
      double[] segments = new double[count * 6];

      for (int i = 0; i < segments.length; i++) {
         segments[i] = buf.readDouble();
      }

      return new HitboxPacket(segments, buf.readFloat(), buf.readVarInt(), buf.readFloat(), buf.readFloat());
   }

   public static void handle(HitboxPacket msg) {
      MeleeFeedback.handle(msg);
   }
}
