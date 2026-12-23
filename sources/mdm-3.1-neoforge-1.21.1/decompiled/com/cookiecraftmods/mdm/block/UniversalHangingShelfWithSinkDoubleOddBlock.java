package com.cookiecraftmods.mdm.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class UniversalHangingShelfWithSinkDoubleOddBlock extends RunningSinkBlock implements MulticellFurniture {
   public UniversalHangingShelfWithSinkDoubleOddBlock() {
      super(
         Properties.of()
            .sound(SoundType.WOOD)
            .pushReaction(FurnitureFootprint.IMMOVABLE)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((state, level, pos) -> false),
         8.0
      );
   }

   @Override
   public VoxelShape getFurnitureCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SinkShelfCollisionShapes.forFacing(SinkShelfCollisionShapes.DOUBLE_ODD, (Direction)state.getValue(FACING));
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return FurnitureFootprint.localShape(this.getFurnitureCollisionShape(state, level, pos, context), BlockPos.ZERO);
   }

   @Override
   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      FurnitureFootprint.placeParts(level, pos, state);
      super.tick(state, level, pos, random);
   }

   @Override
   public VoxelShape getFurnitureShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return AdditionalFurnitureShapes.forFacing(AdditionalFurnitureShapes.SINK_DOUBLE_ODD, (Direction)state.getValue(FACING));
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return FurnitureFootprint.localShape(this.getFurnitureShape(state, world, pos, context), BlockPos.ZERO);
   }
}
