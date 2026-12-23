package com.cookiecraftmods.mdm.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class Set1ChairBlock extends HorizontalFurnitureBlock {
   private static final VoxelShape SHAPE_NORTH = Shapes.or(box(3.0, 0.0, 3.0, 13.0, 12.0, 13.0), box(3.0, 12.0, 12.0, 13.0, 24.0, 13.0)).optimize();
   private static final VoxelShape SHAPE_EAST = Shapes.or(box(3.0, 0.0, 3.0, 13.0, 12.0, 13.0), box(3.0, 12.0, 3.0, 4.0, 24.0, 13.0)).optimize();
   private static final VoxelShape SHAPE_SOUTH = Shapes.or(box(3.0, 0.0, 3.0, 13.0, 12.0, 13.0), box(3.0, 12.0, 3.0, 13.0, 24.0, 4.0)).optimize();
   private static final VoxelShape SHAPE_WEST = Shapes.or(box(3.0, 0.0, 3.0, 13.0, 12.0, 13.0), box(12.0, 12.0, 3.0, 13.0, 24.0, 13.0)).optimize();

   public Set1ChairBlock() {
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
