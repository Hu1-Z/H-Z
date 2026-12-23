package tailorworks.betterbloodoverlay_1_20_1;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class CleanPacket implements CustomPacketPayload {
   public static final Type<CleanPacket> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "cleanpacket"));
   public static final StreamCodec<FriendlyByteBuf, CleanPacket> STREAM_CODEC = StreamCodec.of((buf, m) -> encode(m, buf), CleanPacket::decode);
   static final byte SPRAY = 0;
   static final byte WIPE = 1;
   final double x;
   final double y;
   final double z;
   final float dx;
   final float dy;
   final float dz;
   final byte mode;

   public Type<CleanPacket> type() {
      return TYPE;
   }

   public CleanPacket(double x, double y, double z, float dx, float dy, float dz, byte mode) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.dx = dx;
      this.dy = dy;
      this.dz = dz;
      this.mode = mode;
   }

   public static void encode(CleanPacket m, FriendlyByteBuf buf) {
      buf.writeDouble(m.x);
      buf.writeDouble(m.y);
      buf.writeDouble(m.z);
      buf.writeFloat(m.dx);
      buf.writeFloat(m.dy);
      buf.writeFloat(m.dz);
      buf.writeByte(m.mode);
   }

   public static CleanPacket decode(FriendlyByteBuf buf) {
      return new CleanPacket(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readByte());
   }

   public static void handle(CleanPacket m, IPayloadContext ctx) {
      ctx.enqueueWork(() -> BloodCleaningClient.apply(m));
   }
}
