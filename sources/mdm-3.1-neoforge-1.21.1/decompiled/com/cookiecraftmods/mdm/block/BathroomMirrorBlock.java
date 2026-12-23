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

public class BathroomMirrorBlock extends HorizontalFurnitureBlock {
   private final ImmutableMap<BlockState, VoxelShape> shapes = this.makeShapes();

   public BathroomMirrorBlock() {
      super(
         Properties.of()
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .hasPostProcess((bs, br, bp) -> true)
            .emissiveRendering((bs, br, bp) -> true)
            .isRedstoneConductor((bs, br, bp) -> false)
            .instrument(NoteBlockInstrument.BASEDRUM)
      );
   }

   private ImmutableMap<BlockState, VoxelShape> makeShapes() {
      return this.getShapeForEachState(state -> {
         return switch ((Direction)state.getValue(FACING)) {
            case NORTH -> box(0.5, 4.0, 11.458512667781108, 15.5, 19.31312592975275, 16.0);
            case EAST -> box(0.0, 4.0, 0.5, 4.541487332218892, 19.31312592975275, 15.5);
            case WEST -> box(11.458512667781108, 4.0, 0.5, 16.0, 19.31312592975275, 15.5);
            default -> box(0.5, 4.0, 0.0, 15.5, 19.31312592975275, 4.541487332218892);
         };
      });
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return (VoxelShape)this.shapes.get(state);
   }
}
