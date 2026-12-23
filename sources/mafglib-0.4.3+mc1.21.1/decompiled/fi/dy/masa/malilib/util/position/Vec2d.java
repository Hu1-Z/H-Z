package fi.dy.masa.malilib.util.position;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.PrimitiveCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.joml.Vector2d;

public class Vec2d {
   public static final Codec<Vec2d> CODEC = RecordCodecBuilder.create(
      inst -> inst.group(PrimitiveCodec.DOUBLE.fieldOf("x").forGetter(get -> get.x), PrimitiveCodec.DOUBLE.fieldOf("y").forGetter(get -> get.y))
         .apply(inst, Vec2d::new)
   );
   public static final StreamCodec<ByteBuf, Vec2d> PACKET_CODEC = new StreamCodec<ByteBuf, Vec2d>() {
      public void encode(ByteBuf buf, Vec2d value) {
         ByteBufCodecs.DOUBLE.encode(buf, value.x);
         ByteBufCodecs.DOUBLE.encode(buf, value.y);
      }

      public Vec2d decode(ByteBuf buf) {
         return new Vec2d((Double)ByteBufCodecs.DOUBLE.decode(buf), (Double)ByteBufCodecs.DOUBLE.decode(buf));
      }
   };
   public static final Vec2d ZERO = new Vec2d(0.0, 0.0);
   public final double x;
   public final double y;

   public Vec2d(double x, double y) {
      this.x = x;
      this.y = y;
   }

   public double getX() {
      return this.x;
   }

   public double getY() {
      return this.y;
   }

   public double getSquaredDistance(double x, double y) {
      double diffX = x - this.x;
      double diffY = y - this.y;
      return diffX * diffX + diffY * diffY;
   }

   public double getDistance(double x, double y) {
      return Math.sqrt(this.getSquaredDistance(x, y));
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         Vec2d vec2d = (Vec2d)o;
         return Double.compare(vec2d.x, this.x) == 0 && Double.compare(vec2d.y, this.y) == 0;
      } else {
         return false;
      }
   }

   public Vector2d toVector() {
      return new Vector2d(this.getX(), this.getY());
   }

   @Override
   public int hashCode() {
      long temp = Double.doubleToLongBits(this.x);
      int result = (int)(temp ^ temp >>> 32);
      temp = Double.doubleToLongBits(this.y);
      return 31 * result + (int)(temp ^ temp >>> 32);
   }

   @Override
   public String toString() {
      return "Vec2d{x=" + this.x + ", y=" + this.y + "}";
   }
}
