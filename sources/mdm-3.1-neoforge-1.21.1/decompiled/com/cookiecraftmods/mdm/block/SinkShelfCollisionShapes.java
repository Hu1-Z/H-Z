package com.cookiecraftmods.mdm.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class SinkShelfCollisionShapes {
   static final VoxelShape[] SINGLE = create(0.0, 16.0, 8.0);
   static final VoxelShape[] DOUBLE = create(-16.0, 16.0, 0.0);
   static final VoxelShape[] DOUBLE_ODD = create(-8.0, 24.0, 8.0);

   private SinkShelfCollisionShapes() {
   }

   private static VoxelShape[] create(double minX, double maxX, double sinkX) {
      VoxelShape basin = Shapes.join(
         Block.box(minX, 7.0, 4.0, maxX, 15.0, 16.0), Block.box(sinkX - 5.0, 13.25, 7.0, sinkX + 5.0, 15.0, 13.0), BooleanOp.ONLY_FIRST
      );
      VoxelShape north = Shapes.or(basin, Block.box(sinkX - 0.5, 13.25, 10.5, sinkX + 0.5, 13.4, 11.5));
      VoxelShape east = HorizontalFurnitureBlock.rotateShape(north);
      VoxelShape south = HorizontalFurnitureBlock.rotateShape(east);
      VoxelShape west = HorizontalFurnitureBlock.rotateShape(south);
      return new VoxelShape[]{north, east, south, west};
   }

   static VoxelShape forFacing(VoxelShape[] shapes, Direction facing) {
      return switch (facing) {
         case EAST -> shapes[1];
         case SOUTH -> shapes[2];
         case WEST -> shapes[3];
         default -> shapes[0];
      };
   }
}
