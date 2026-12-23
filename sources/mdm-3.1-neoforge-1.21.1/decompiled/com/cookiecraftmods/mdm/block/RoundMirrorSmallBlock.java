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

public class RoundMirrorSmallBlock extends HorizontalFurnitureBlock {
   private final ImmutableMap<BlockState, VoxelShape> shapes = this.makeShapes();

   public RoundMirrorSmallBlock() {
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
            case NORTH -> box(-4.0, -1.0, 15.0, 20.0, 23.0, 16.0);
            case EAST -> box(0.0, -1.0, -4.0, 1.0, 23.0, 20.0);
            case WEST -> box(15.0, -1.0, -4.0, 16.0, 23.0, 20.0);
            default -> box(-4.0, -1.0, 0.0, 20.0, 23.0, 1.0);
         };
      });
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return (VoxelShape)this.shapes.get(state);
   }
}
