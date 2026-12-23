package com.cookiecraftmods.mdm.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class FoyerWallUnitShapes {
   private static final double HOOK_FRONT = 14.5 - 1.625 / Math.sqrt(2.0);
   static final VoxelShape[] BOTTOM = horizontal(Shapes.or(Block.box(-16.0, 0.0, 5.0, 5.0, 10.0, 16.0), Block.box(5.0, 0.0, 5.0, 16.0, 16.0, 16.0)));
   static final VoxelShape[] TOP = horizontal(Shapes.or(Block.box(-16.0, -5.0, HOOK_FRONT, 16.0, 24.0, 16.0), Block.box(-16.0, 24.0, 10.0, 16.0, 25.0, 16.0)));

   private FoyerWallUnitShapes() {
   }

   static VoxelShape forFacing(VoxelShape[] shapes, Direction facing) {
      return switch (facing) {
         case EAST -> shapes[1];
         case SOUTH -> shapes[2];
         case WEST -> shapes[3];
         default -> shapes[0];
      };
   }

   private static VoxelShape[] horizontal(VoxelShape north) {
      VoxelShape east = HorizontalFurnitureBlock.rotateShape(north);
      VoxelShape south = HorizontalFurnitureBlock.rotateShape(east);
      VoxelShape west = HorizontalFurnitureBlock.rotateShape(south);
      return new VoxelShape[]{north, east, south, west};
   }
}
