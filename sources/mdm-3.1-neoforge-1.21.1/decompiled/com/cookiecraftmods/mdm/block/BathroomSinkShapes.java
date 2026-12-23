package com.cookiecraftmods.mdm.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class BathroomSinkShapes {
   private static final VoxelShape NORTH = Shapes.or(Block.box(3.5, 13.0, 8.0, 12.5, 16.0, 16.25), Block.box(7.25, 10.0, 12.0, 8.75, 13.0, 16.25));
   private static final VoxelShape EAST = HorizontalFurnitureBlock.rotateShape(NORTH);
   private static final VoxelShape SOUTH = HorizontalFurnitureBlock.rotateShape(EAST);
   private static final VoxelShape WEST = HorizontalFurnitureBlock.rotateShape(SOUTH);

   private BathroomSinkShapes() {
   }

   static VoxelShape forFacing(Direction facing) {
      return switch (facing) {
         case EAST -> EAST;
         case SOUTH -> SOUTH;
         case WEST -> WEST;
         default -> NORTH;
      };
   }
}
