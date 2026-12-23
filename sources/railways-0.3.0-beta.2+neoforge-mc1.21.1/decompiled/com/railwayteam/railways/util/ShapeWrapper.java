package com.railwayteam.railways.util;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ShapeWrapper {
   private final Object shape;

   public ShapeWrapper(VoxelShape shape) {
      this.shape = shape;
   }

   public ShapeWrapper(VoxelShaper shaper) {
      this.shape = shaper;
   }

   public static ShapeWrapper wrapped(VoxelShape shape) {
      return new ShapeWrapper(shape);
   }

   public static ShapeWrapper wrapped(VoxelShaper shaper) {
      return new ShapeWrapper(shaper);
   }

   public VoxelShape get() {
      if (this.shape instanceof VoxelShape) {
         return (VoxelShape)this.shape;
      } else {
         return this.shape instanceof VoxelShaper ? ((VoxelShaper)this.shape).get(Axis.X) : null;
      }
   }

   public VoxelShape get(Axis axis) {
      if (this.shape instanceof VoxelShape) {
         return (VoxelShape)this.shape;
      } else {
         return this.shape instanceof VoxelShaper ? ((VoxelShaper)this.shape).get(axis) : null;
      }
   }

   public VoxelShape get(Direction direction) {
      if (this.shape instanceof VoxelShape) {
         return (VoxelShape)this.shape;
      } else {
         return this.shape instanceof VoxelShaper ? ((VoxelShaper)this.shape).get(direction) : null;
      }
   }
}
