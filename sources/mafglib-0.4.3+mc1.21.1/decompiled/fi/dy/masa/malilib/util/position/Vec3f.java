package fi.dy.masa.malilib.util.position;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.PrimitiveCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.joml.Vector3f;

public class Vec3f {
   public static final Codec<Vec3f> FLOAT_CODEC = RecordCodecBuilder.create(
      inst -> inst.group(
            PrimitiveCodec.FLOAT.fieldOf("x").forGetter(get -> get.x),
            PrimitiveCodec.FLOAT.fieldOf("y").forGetter(get -> get.y),
            PrimitiveCodec.FLOAT.fieldOf("z").forGetter(get -> get.z)
         )
         .apply(inst, Vec3f::new)
   );
   public static final Codec<Vec3f> DOUBLE_CODEC = RecordCodecBuilder.create(
      inst -> inst.group(
            PrimitiveCodec.DOUBLE.fieldOf("x").forGetter(get -> (double)get.x),
            PrimitiveCodec.DOUBLE.fieldOf("y").forGetter(get -> (double)get.y),
            PrimitiveCodec.DOUBLE.fieldOf("z").forGetter(get -> (double)get.z)
         )
         .apply(inst, Vec3f::new)
   );
   public static final Codec<Vec3f> CODEC = FLOAT_CODEC;
   public static final StreamCodec<ByteBuf, Vec3f> PACKET_CODEC = new StreamCodec<ByteBuf, Vec3f>() {
      public void encode(ByteBuf buf, Vec3f value) {
         ByteBufCodecs.FLOAT.encode(buf, value.x);
         ByteBufCodecs.FLOAT.encode(buf, value.y);
         ByteBufCodecs.FLOAT.encode(buf, value.z);
      }

      public Vec3f decode(ByteBuf buf) {
         return new Vec3f((Float)ByteBufCodecs.FLOAT.decode(buf), (Float)ByteBufCodecs.FLOAT.decode(buf), (Float)ByteBufCodecs.FLOAT.decode(buf));
      }
   };
   public static final Vec3f ZERO = new Vec3f(0.0F, 0.0F, 0.0F);
   public final float x;
   public final float y;
   public final float z;

   public Vec3f(double x, double y, double z) {
      this((float)x, (float)y, (float)z);
   }

   public Vec3f(float x, float y, float z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public float getX() {
      return this.x;
   }

   public float getY() {
      return this.y;
   }

   public float getZ() {
      return this.z;
   }

   public Vec3f normalize() {
      return normalized(this.x, this.y, this.z);
   }

   public static Vec3f normalized(float x, float y, float z) {
      double d = Math.sqrt(x * x + y * y + z * z);
      return d < 1.0E-4 ? ZERO : new Vec3f(x / d, y / d, z / d);
   }

   public Vector3f toVector() {
      return new Vector3f(this.getX(), this.getY(), this.getZ());
   }

   @Override
   public String toString() {
      return "Vec3f{x=" + this.x + ", y=" + this.y + ", z=" + this.z + "}";
   }
}
