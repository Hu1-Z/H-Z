package com.cookiecraftmods.mdm.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PottedTreeBlock extends TransparentHorizontalFurnitureBlock {
   private static final VoxelShape SHAPE_NORTH = box(0.0, 0.0, 1.0, 15.227033, 22.0, 15.017917);
   private static final VoxelShape SHAPE_EAST = box(0.982083, 0.0, 0.0, 15.0, 22.0, 15.227033);
   private static final VoxelShape SHAPE_SOUTH = box(0.772967, 0.0, 0.982083, 16.0, 22.0, 15.0);
   private static final VoxelShape SHAPE_WEST = box(1.0, 0.0, 0.772967, 15.017917, 22.0, 16.0);

   public PottedTreeBlock() {
      super(
         Properties.of()
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .instrument(NoteBlockInstrument.BASEDRUM)
      );
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return switch ((Direction)state.getValue(FACING)) {
         case EAST -> SHAPE_EAST;
         case SOUTH -> SHAPE_SOUTH;
         case WEST -> SHAPE_WEST;
         default -> SHAPE_NORTH;
      };
   }
}
