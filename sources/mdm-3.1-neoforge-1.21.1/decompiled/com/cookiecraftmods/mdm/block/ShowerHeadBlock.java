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

public class ShowerHeadBlock extends RunningSinkBlock {
   private final ImmutableMap<BlockState, VoxelShape> shapes = this.makeShapes();

   public ShowerHeadBlock() {
      super(
         Properties.of()
            .sound(SoundType.METAL)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .instrument(NoteBlockInstrument.BASEDRUM),
         WaterOutlets.SHOWER
      );
   }

   private ImmutableMap<BlockState, VoxelShape> makeShapes() {
      return this.getShapeForEachState(state -> {
         return switch ((Direction)state.getValue(FACING)) {
            case NORTH -> box(4.5, 5.15, 4.5, 11.5, 9.25, 16.0);
            case EAST -> box(0.0, 5.15, 4.5, 11.5, 9.25, 11.5);
            case WEST -> box(4.5, 5.15, 4.5, 16.0, 9.25, 11.5);
            default -> box(4.5, 5.15, 0.0, 11.5, 9.25, 11.5);
         };
      });
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return (VoxelShape)this.shapes.get(state);
   }
}
