package com.cookiecraftmods.mdm.block;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ShowerHeadControlsBlock extends HorizontalFurnitureBlock {
   private final ImmutableMap<BlockState, VoxelShape> shapes = this.makeShapes();

   public ShowerHeadControlsBlock() {
      super(
         Properties.of()
            .sound(SoundType.METAL)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .instrument(NoteBlockInstrument.BASEDRUM)
      );
   }

   private ImmutableMap<BlockState, VoxelShape> makeShapes() {
      return this.getShapeForEachState(state -> {
         return switch ((Direction)state.getValue(FACING)) {
            case NORTH -> box(5.0, -10.5, 12.9, 11.0, 12.6, 16.0);
            case EAST -> box(0.0, -10.5, 5.0, 3.1, 12.6, 11.0);
            case WEST -> box(12.9, -10.5, 5.0, 16.0, 12.6, 11.0);
            default -> box(5.0, -10.5, 0.0, 11.0, 12.6, 3.1);
         };
      });
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return (VoxelShape)this.shapes.get(state);
   }
}
