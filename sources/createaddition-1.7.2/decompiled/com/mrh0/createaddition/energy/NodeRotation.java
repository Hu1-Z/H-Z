package com.mrh0.createaddition.energy;

import java.util.Locale;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.NotNull;

public enum NodeRotation implements StringRepresentable {
   NONE(null, null),
   Y_CLOCKWISE_90(Axis.Y, Rotation.CLOCKWISE_90),
   Y_CLOCKWISE_180(Axis.Y, Rotation.CLOCKWISE_180),
   Y_COUNTERCLOCKWISE_90(Axis.Y, Rotation.COUNTERCLOCKWISE_90),
   X_CLOCKWISE_90(Axis.X, Rotation.CLOCKWISE_90),
   X_CLOCKWISE_180(Axis.X, Rotation.CLOCKWISE_180),
   X_COUNTERCLOCKWISE_90(Axis.X, Rotation.COUNTERCLOCKWISE_90),
   Z_CLOCKWISE_90(Axis.Z, Rotation.CLOCKWISE_90),
   Z_CLOCKWISE_180(Axis.Z, Rotation.CLOCKWISE_180),
   Z_COUNTERCLOCKWISE_90(Axis.Z, Rotation.COUNTERCLOCKWISE_90);

   public static final EnumProperty<NodeRotation> ROTATION = EnumProperty.create("rotation", NodeRotation.class);
   public static final NodeRotation[] VALUES = values();
   final Axis axis;
   final Rotation rotation;

   NodeRotation(Axis axis, Rotation rotation) {
      this.axis = axis;
      this.rotation = rotation;
   }

   public Direction rotate(Direction current, boolean handleY) {
      if (this == NONE) {
         return current;
      } else if (!handleY && this.axis == Axis.Y && current.getAxis() == Axis.Y) {
         return current;
      } else if (this.rotation == Rotation.COUNTERCLOCKWISE_90) {
         return current.getCounterClockWise(this.axis);
      } else {
         return this.rotation == Rotation.CLOCKWISE_90 ? current.getClockWise(this.axis) : current.getOpposite();
      }
   }

   public Vec3i updateRelative(Vec3i current) {
      if (this == NONE) {
         return current;
      }

      if (this.axis == Axis.Y) {
         if (this.rotation == Rotation.CLOCKWISE_90) {
            return new Vec3i(-current.getZ(), current.getY(), current.getX());
         }

         if (this.rotation == Rotation.CLOCKWISE_180) {
            return new Vec3i(-current.getX(), current.getY(), -current.getZ());
         }

         if (this.rotation == Rotation.COUNTERCLOCKWISE_90) {
            return new Vec3i(current.getZ(), current.getY(), -current.getX());
         }
      }

      if (this.axis == Axis.X) {
         if (this.rotation == Rotation.CLOCKWISE_90) {
            return new Vec3i(current.getX(), current.getZ(), -current.getY());
         }

         if (this.rotation == Rotation.CLOCKWISE_180) {
            return new Vec3i(current.getX(), -current.getY(), -current.getZ());
         }

         if (this.rotation == Rotation.COUNTERCLOCKWISE_90) {
            return new Vec3i(current.getX(), -current.getZ(), current.getY());
         }
      }

      if (this.axis == Axis.Z) {
         if (this.rotation == Rotation.CLOCKWISE_90) {
            return new Vec3i(current.getY(), -current.getX(), current.getZ());
         }

         if (this.rotation == Rotation.CLOCKWISE_180) {
            return new Vec3i(-current.getX(), -current.getY(), current.getZ());
         }

         if (this.rotation == Rotation.COUNTERCLOCKWISE_90) {
            return new Vec3i(-current.getY(), current.getX(), current.getZ());
         }
      }

      return current;
   }

   public Axis getAxis() {
      return this.axis;
   }

   public Rotation getRotation() {
      return this.rotation;
   }

   @NotNull
   public String getSerializedName() {
      return this.name().toLowerCase(Locale.ROOT);
   }

   public static NodeRotation get(Axis axis, Rotation rotation) {
      if (rotation == Rotation.NONE) {
         return NONE;
      }

      for (NodeRotation wr : VALUES) {
         if (wr.axis == axis && wr.rotation == rotation) {
            return wr;
         }
      }

      return NONE;
   }
}
