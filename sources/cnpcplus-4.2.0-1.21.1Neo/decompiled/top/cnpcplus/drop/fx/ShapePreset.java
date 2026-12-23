package top.cnpcplus.drop.fx;

import java.util.Objects;
import net.minecraft.nbt.CompoundTag;

public final class ShapePreset {
   public ShapeType type = ShapeType.CIRCLE;
   public double radius = 1.0;
   public double rotSpeed = 0.0;
   public double rotation = 0.0;
   public double rotSpeedX = 0.0;
   public double rotationX = 0.0;
   public double rotSpeedZ = 0.0;
   public double rotationZ = 0.0;
   public boolean inset = false;
   public double insetAmount = 0.0;
   public int durationTicks = 60;
   public double offsetX = 0.0;
   public double offsetY = 0.5;
   public double offsetZ = 0.0;
   public double density = 1.0;

   public ShapePreset copy() {
      ShapePreset p = new ShapePreset();
      p.type = this.type;
      p.radius = this.radius;
      p.rotSpeed = this.rotSpeed;
      p.rotation = this.rotation;
      p.rotSpeedX = this.rotSpeedX;
      p.rotationX = this.rotationX;
      p.rotSpeedZ = this.rotSpeedZ;
      p.rotationZ = this.rotationZ;
      p.inset = this.inset;
      p.insetAmount = this.insetAmount;
      p.durationTicks = this.durationTicks;
      p.offsetX = this.offsetX;
      p.offsetY = this.offsetY;
      p.offsetZ = this.offsetZ;
      p.density = this.density;
      return p;
   }

   public CompoundTag toNBT() {
      CompoundTag t = new CompoundTag();
      t.putString("Type", this.type.name());
      t.putDouble("Radius", this.radius);
      t.putDouble("RotSpeed", this.rotSpeed);
      t.putDouble("Rotation", this.rotation);
      t.putDouble("RotSpeedX", this.rotSpeedX);
      t.putDouble("RotationX", this.rotationX);
      t.putDouble("RotSpeedZ", this.rotSpeedZ);
      t.putDouble("RotationZ", this.rotationZ);
      t.putBoolean("Inset", this.inset);
      t.putDouble("InsetAmt", this.insetAmount);
      t.putInt("Duration", this.durationTicks);
      t.putDouble("Ox", this.offsetX);
      t.putDouble("Oy", this.offsetY);
      t.putDouble("Oz", this.offsetZ);
      t.putDouble("Density", this.density);
      return t;
   }

   public static ShapePreset fromNBT(CompoundTag t) {
      ShapePreset p = new ShapePreset();

      try {
         p.type = ShapeType.valueOf(t.getString("Type"));
      } catch (IllegalArgumentException ex) {
         p.type = ShapeType.CIRCLE;
      }

      p.radius = t.getDouble("Radius");
      p.rotSpeed = t.getDouble("RotSpeed");
      p.rotation = t.getDouble("Rotation");
      p.rotSpeedX = t.getDouble("RotSpeedX");
      p.rotationX = t.getDouble("RotationX");
      p.rotSpeedZ = t.getDouble("RotSpeedZ");
      p.rotationZ = t.getDouble("RotationZ");
      p.inset = t.getBoolean("Inset");
      p.insetAmount = t.getDouble("InsetAmt");
      p.durationTicks = t.getInt("Duration");
      p.offsetX = t.getDouble("Ox");
      p.offsetY = t.getDouble("Oy");
      p.offsetZ = t.getDouble("Oz");
      p.density = t.getDouble("Density");
      return p;
   }

   public ShapePreset withDefaults() {
      if (this.durationTicks <= 0) {
         this.durationTicks = 60;
      }

      if (this.density <= 0.0) {
         this.density = 1.0;
      }

      return this;
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return !(o instanceof ShapePreset p)
            ? false
            : this.type == p.type
               && Double.compare(this.radius, p.radius) == 0
               && Double.compare(this.rotSpeed, p.rotSpeed) == 0
               && Double.compare(this.rotation, p.rotation) == 0
               && Double.compare(this.rotSpeedX, p.rotSpeedX) == 0
               && Double.compare(this.rotationX, p.rotationX) == 0
               && Double.compare(this.rotSpeedZ, p.rotSpeedZ) == 0
               && Double.compare(this.rotationZ, p.rotationZ) == 0
               && this.inset == p.inset
               && Double.compare(this.insetAmount, p.insetAmount) == 0
               && this.durationTicks == p.durationTicks
               && Double.compare(this.offsetX, p.offsetX) == 0
               && Double.compare(this.offsetY, p.offsetY) == 0
               && Double.compare(this.offsetZ, p.offsetZ) == 0
               && Double.compare(this.density, p.density) == 0;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(
         this.type,
         this.radius,
         this.rotSpeed,
         this.rotation,
         this.rotSpeedX,
         this.rotationX,
         this.rotSpeedZ,
         this.rotationZ,
         this.inset,
         this.insetAmount,
         this.durationTicks,
         this.offsetX,
         this.offsetY,
         this.offsetZ,
         this.density
      );
   }
}
