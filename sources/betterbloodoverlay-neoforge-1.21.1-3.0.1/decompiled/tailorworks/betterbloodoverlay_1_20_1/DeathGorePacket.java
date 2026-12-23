package tailorworks.betterbloodoverlay_1_20_1;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class DeathGorePacket implements CustomPacketPayload {
   public static final Type<DeathGorePacket> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "deathgorepacket"));
   public static final StreamCodec<FriendlyByteBuf, DeathGorePacket> STREAM_CODEC = StreamCodec.of((buf, m) -> encode(m, buf), DeathGorePacket::decode);
   final double x;
   final double y;
   final double z;
   final float intensity;
   final float dirX;
   final float dirZ;
   final int seed;
   final String entityId;

   public Type<DeathGorePacket> type() {
      return TYPE;
   }

   public DeathGorePacket(double x, double y, double z, float intensity, float dirX, float dirZ, int seed, String entityId) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.intensity = intensity;
      this.dirX = dirX;
      this.dirZ = dirZ;
      this.seed = seed;
      this.entityId = entityId != null ? entityId : "";
   }

   public static void encode(DeathGorePacket m, FriendlyByteBuf buf) {
      buf.writeDouble(m.x);
      buf.writeDouble(m.y);
      buf.writeDouble(m.z);
      buf.writeFloat(m.intensity);
      buf.writeFloat(m.dirX);
      buf.writeFloat(m.dirZ);
      buf.writeInt(m.seed);
      buf.writeUtf(m.entityId, 128);
   }

   public static DeathGorePacket decode(FriendlyByteBuf buf) {
      double x = buf.readDouble();
      double y = buf.readDouble();
      double z = buf.readDouble();
      float in = buf.readFloat();
      float dx = buf.readFloat();
      float dz = buf.readFloat();
      int seed = buf.readInt();
      String id = buf.isReadable() ? buf.readUtf(128) : "";
      return new DeathGorePacket(x, y, z, in, dx, dz, seed, id);
   }

   public static void handle(DeathGorePacket m, IPayloadContext ctx) {
      ctx.enqueueWork(() -> BloodDecalManager.spawnDeathGore(m.x, m.y, m.z, m.intensity, m.dirX, m.dirZ, m.seed, BloodTypeRegistry.colorForId(m.entityId)));
   }
}
