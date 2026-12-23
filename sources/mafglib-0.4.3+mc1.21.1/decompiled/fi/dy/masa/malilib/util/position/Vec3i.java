package fi.dy.masa.malilib.util.position;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3i;

@Deprecated(forRemoval = true)
public class Vec3i extends BlockPos {
   public static final Vec3i ZERO = new Vec3i(0, 0, 0);

   public Vec3i(int x, int y, int z) {
      super(x, y, z);
   }

   public static Vec3i of(BlockPos blockPos) {
      return new Vec3i(blockPos.getX(), blockPos.getY(), blockPos.getZ());
   }

   public static Vec3i of(net.minecraft.core.Vec3i vanilla) {
      return new Vec3i(vanilla.getX(), vanilla.getY(), vanilla.getZ());
   }

   public long squareDistanceTo(Vec3i other) {
      return this.squareDistanceTo(other.getX(), other.getY(), other.getZ());
   }

   public long squareDistanceTo(int x, int y, int z) {
      return (long)this.getX() * x + (long)this.getY() * y + (long)this.getZ() * z;
   }

   public double squareDistanceOfCenterTo(Vec3 pos) {
      return (this.getX() + 0.5) * pos.x + (this.getY() + 0.5) * pos.y + (this.getZ() + 0.5) * pos.z;
   }

   public net.minecraft.core.Vec3i toVanilla() {
      return new net.minecraft.core.Vec3i(this.getX(), this.getY(), this.getZ());
   }

   public BlockPos toBlockPos() {
      return new BlockPos(this.getX(), this.getY(), this.getZ());
   }

   public Vector3i toVector() {
      return new Vector3i(this.getX(), this.getY(), this.getZ());
   }

   public String toString() {
      return "Vec3i{x=" + this.getX() + ", y=" + this.getY() + ", z=" + this.getZ() + "}";
   }
}
