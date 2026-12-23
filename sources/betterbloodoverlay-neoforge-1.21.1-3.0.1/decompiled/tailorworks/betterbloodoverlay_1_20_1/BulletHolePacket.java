package tailorworks.betterbloodoverlay_1_20_1;

import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class BulletHolePacket implements CustomPacketPayload {
   public static final Type<BulletHolePacket> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "bulletholepacket"));
   public static final StreamCodec<FriendlyByteBuf, BulletHolePacket> STREAM_CODEC = StreamCodec.of((buf, m) -> encode(m, buf), BulletHolePacket::decode);
   final double x;
   final double y;
   final double z;
   final int faceIndex;
   final float size;
   final int seed;

   public Type<BulletHolePacket> type() {
      return TYPE;
   }

   public BulletHolePacket(double x, double y, double z, Direction face, float size, int seed) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.faceIndex = face.ordinal();
      this.size = size;
      this.seed = seed;
   }

   public static void encode(BulletHolePacket m, FriendlyByteBuf buf) {
      buf.writeDouble(m.x);
      buf.writeDouble(m.y);
      buf.writeDouble(m.z);
      buf.writeByte(m.faceIndex);
      buf.writeFloat(m.size);
      buf.writeInt(m.seed);
   }

   public static BulletHolePacket decode(FriendlyByteBuf buf) {
      double x = buf.readDouble();
      double y = buf.readDouble();
      double z = buf.readDouble();
      int fi = buf.readByte() & 255;
      Direction face = fi >= 0 && fi < Direction.values().length ? Direction.values()[fi] : Direction.UP;
      float size = buf.readFloat();
      int seed = buf.readInt();
      return new BulletHolePacket(x, y, z, face, size, seed);
   }

   public static void handle(BulletHolePacket m, IPayloadContext ctx) {
      ctx.enqueueWork(() -> BloodDecalManager.spawnBulletHole(m));
   }
}
