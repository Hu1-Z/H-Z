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

public class StandingWhiteBoardBlock extends HorizontalFurnitureBlock implements MulticellFurniture {
   public StandingWhiteBoardBlock() {
      super(
         Properties.of()
            .sound(SoundType.METAL)
            .pushReaction(FurnitureFootprint.IMMOVABLE)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .instrument(NoteBlockInstrument.BASEDRUM)
      );
   }

   @Override
   public VoxelShape getFurnitureShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return AdditionalFurnitureShapes.forFacing(AdditionalFurnitureShapes.STANDING_BOARD, (Direction)state.getValue(FACING));
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return FurnitureFootprint.localShape(this.getFurnitureShape(state, world, pos, context), BlockPos.ZERO);
   }
}
