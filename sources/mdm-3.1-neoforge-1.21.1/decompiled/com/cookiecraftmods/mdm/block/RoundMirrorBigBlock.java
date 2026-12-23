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

public class RoundMirrorBigBlock extends HorizontalFurnitureBlock {
   private final ImmutableMap<BlockState, VoxelShape> shapes = this.makeShapes();

   public RoundMirrorBigBlock() {
      super(
         Properties.of()
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .instrument(NoteBlockInstrument.BASEDRUM)
      );
   }

   private ImmutableMap<BlockState, VoxelShape> makeShapes() {
      return this.getShapeForEachState(state -> {
         return switch ((Direction)state.getValue(FACING)) {
            case NORTH -> box(-10.0, -7.0, 14.75, 26.0, 29.0, 16.25);
            case EAST -> box(-0.25, -7.0, -10.0, 1.25, 29.0, 26.0);
            case WEST -> box(14.75, -7.0, -10.0, 16.25, 29.0, 26.0);
            default -> box(-10.0, -7.0, -0.25, 26.0, 29.0, 1.25);
         };
      });
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return (VoxelShape)this.shapes.get(state);
   }
}
