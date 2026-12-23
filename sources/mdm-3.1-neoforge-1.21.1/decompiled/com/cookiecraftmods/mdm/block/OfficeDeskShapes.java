package com.cookiecraftmods.mdm.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class OfficeDeskShapes {
   static final VoxelShape[] DESK_2_SIDE = horizontal(Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0));
   static final VoxelShape[] DESK_1_RIGHT = horizontal(Shapes.or(Block.box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0), Block.box(1.0, 12.0, 0.0, 16.0, 16.0, 16.0)));
   static final VoxelShape[] DESK_1_MIDDLE = horizontal(Shapes.or(Block.box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0), Block.box(0.0, 12.0, 2.0, 16.0, 15.0, 15.0)));
   static final VoxelShape[] DESK_1_LEFT = horizontal(Shapes.or(Block.box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0), Block.box(0.0, 12.0, 0.0, 15.0, 16.0, 16.0)));
   static final VoxelShape[] DESK_2_MID = horizontal(Shapes.or(Block.box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0), Block.box(-1.0, 0.0, 14.0, 17.0, 15.0, 16.0)));

   private OfficeDeskShapes() {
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
