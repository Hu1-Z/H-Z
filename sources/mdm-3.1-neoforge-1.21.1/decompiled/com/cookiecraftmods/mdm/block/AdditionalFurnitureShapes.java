package com.cookiecraftmods.mdm.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class AdditionalFurnitureShapes {
   static final VoxelShape[] TALL_MIRROR = horizontal(Block.box(0.0, -16.0, 15.0, 16.0, 32.0, 16.0));
   static final VoxelShape[] SINK_DOUBLE = horizontal(Block.box(-16.0, 7.0, 4.0, 16.0, 13.0, 16.0));
   static final VoxelShape[] SINK_DOUBLE_ODD = horizontal(Block.box(-8.0, 7.0, 4.0, 24.0, 13.0, 16.0));
   static final VoxelShape[] STANDING_BOARD = horizontal(
      Block.box(-7.0, 13.5, 5.5, 23.0, 30.0, 9.5), Block.box(-3.0, 0.0, 3.0, -2.0, 13.5, 15.0), Block.box(17.0, 0.0, 3.0, 18.0, 13.5, 15.0)
   );
   static final VoxelShape[] WHITE_BOARD = horizontal(Block.box(-12.0, 0.0, 13.0, 28.0, 16.0, 16.0));
   static final VoxelShape[] CORK_BOARD = horizontal(Block.box(-12.0, 0.0, 15.0, 28.0, 16.0, 16.0));
   static final VoxelShape[] BENCH = horizontal(
      Block.box(-13.0, 0.0, 0.0, -10.0, 15.0, 16.0), Block.box(26.0, 0.0, 0.0, 29.0, 15.0, 16.0), Block.box(-10.0, 11.0, 1.0, 26.0, 13.0, 15.0)
   );
   static final VoxelShape[] BUNK_BED = horizontal(
      Block.box(-16.0, 0.0, 0.0, 16.0, 8.0, 16.0),
      Block.box(-16.0, 18.0, 0.0, 16.0, 27.0, 16.0),
      Block.box(-16.0, 8.0, 0.0, -14.0, 18.0, 16.0),
      Block.box(14.0, 8.0, 0.0, 16.0, 18.0, 16.0),
      Block.box(2.0, 8.0, 0.0, 14.0, 18.0, 1.0)
   );
   static final VoxelShape[] OFFICE_DESK = horizontal(
      Block.box(-16.0, 15.0, 0.0, 32.0, 16.0, 16.0), Block.box(-11.0, 0.0, 5.0, -5.0, 15.0, 11.0), Block.box(17.0, 0.0, 0.5, 32.0, 15.0, 16.0)
   );
   static final VoxelShape[] BATHTUB = horizontal(
      Shapes.join(Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 32.0), Block.box(2.0, 2.0, 2.0, 14.0, 16.0, 29.0), BooleanOp.ONLY_FIRST)
   );

   private AdditionalFurnitureShapes() {
   }

   static VoxelShape forFacing(VoxelShape[] shapes, Direction facing) {
      return switch (facing) {
         case EAST -> shapes[1];
         case SOUTH -> shapes[2];
         case WEST -> shapes[3];
         default -> shapes[0];
      };
   }

   private static VoxelShape[] horizontal(VoxelShape... boxes) {
      VoxelShape north = Shapes.or(Shapes.empty(), boxes).optimize();
      VoxelShape east = HorizontalFurnitureBlock.rotateShape(north).optimize();
      VoxelShape south = HorizontalFurnitureBlock.rotateShape(east).optimize();
      VoxelShape west = HorizontalFurnitureBlock.rotateShape(south).optimize();
      return new VoxelShape[]{north, east, south, west};
   }
}
