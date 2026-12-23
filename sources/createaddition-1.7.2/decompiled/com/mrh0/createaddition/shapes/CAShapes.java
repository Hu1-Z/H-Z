package com.mrh0.createaddition.shapes;

import java.util.function.BiFunction;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CAShapes {
   public static CAShapes.Builder shape(VoxelShape shape) {
      return new CAShapes.Builder(shape);
   }

   public static CAShapes.Builder shape(double x1, double y1, double z1, double x2, double y2, double z2) {
      return shape(cuboid(x1, y1, z1, x2, y2, z2));
   }

   public static VoxelShape cuboid(double x1, double y1, double z1, double x2, double y2, double z2) {
      return Block.box(x1, y1, z1, x2, y2, z2);
   }

   public static class Builder {
      VoxelShape shape;

      public Builder(VoxelShape shape) {
         this.shape = shape;
      }

      public CAShapes.Builder add(VoxelShape shape) {
         this.shape = Shapes.or(this.shape, shape);
         return this;
      }

      public CAShapes.Builder add(double x1, double y1, double z1, double x2, double y2, double z2) {
         return this.add(CAShapes.cuboid(x1, y1, z1, x2, y2, z2));
      }

      public CAShapes.Builder erase(double x1, double y1, double z1, double x2, double y2, double z2) {
         this.shape = Shapes.join(this.shape, CAShapes.cuboid(x1, y1, z1, x2, y2, z2), BooleanOp.ONLY_FIRST);
         return this;
      }

      public VoxelShape build() {
         return this.shape;
      }

      public VoxelShaper build(BiFunction<VoxelShape, Direction, VoxelShaper> factory, Direction direction) {
         return factory.apply(this.shape, direction);
      }

      public VoxelShaper build(BiFunction<VoxelShape, Axis, VoxelShaper> factory, Axis axis) {
         return factory.apply(this.shape, axis);
      }

      public VoxelShaper forDirectional(Direction direction) {
         return this.build(VoxelShaper::forDirectional, direction);
      }

      public VoxelShaper forAxis() {
         return this.build(VoxelShaper::forAxis, Axis.Y);
      }

      public VoxelShaper forHorizontalAxis() {
         return this.build(VoxelShaper::forHorizontalAxis, Axis.Z);
      }

      public VoxelShaper forHorizontal(Direction direction) {
         return this.build(VoxelShaper::forHorizontal, direction);
      }

      public VoxelShaper forDirectional() {
         return this.forDirectional(Direction.UP);
      }
   }
}
