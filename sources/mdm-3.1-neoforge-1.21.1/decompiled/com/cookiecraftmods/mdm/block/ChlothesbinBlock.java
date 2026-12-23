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

public class ChlothesbinBlock extends HorizontalFurnitureBlock {
   private final ImmutableMap<BlockState, VoxelShape> shapes = this.makeShapes();

   public ChlothesbinBlock() {
      super(
         Properties.of()
            .sound(SoundType.SCAFFOLDING)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .instrument(NoteBlockInstrument.BASEDRUM)
      );
   }

   private ImmutableMap<BlockState, VoxelShape> makeShapes() {
      return this.getShapeForEachState(state -> {
         return switch ((Direction)state.getValue(FACING)) {
            case NORTH -> box(4.75, 0.0, 4.75, 11.25, 11.0, 11.25);
            case EAST -> box(4.75, 0.0, 4.75, 11.25, 11.0, 11.25);
            case WEST -> box(4.75, 0.0, 4.75, 11.25, 11.0, 11.25);
            default -> box(4.75, 0.0, 4.75, 11.25, 11.0, 11.25);
         };
      });
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return (VoxelShape)this.shapes.get(state);
   }
}
