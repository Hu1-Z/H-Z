package com.alcatrazescapee.primalwinter.blocks;

import com.alcatrazescapee.primalwinter.util.PrimalWinterBlockTags;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.FluidState;

public class SnowyBambooBlock extends BambooStalkBlock {
   public SnowyBambooBlock(Properties properties) {
      super(properties);
   }

   protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (!state.canSurvive(level, pos)) {
         level.destroyBlock(pos, random.nextInt(3) == 0);
      }
   }

   protected boolean isRandomlyTicking(BlockState state) {
      return false;
   }

   protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
      if (fluid.isEmpty()) {
         BlockState stateBelow = context.getLevel().getBlockState(context.getClickedPos().below());
         BlockState defaultState = Blocks.BAMBOO.defaultBlockState();
         if (stateBelow.is(BlockTags.BAMBOO_PLANTABLE_ON)) {
            if (stateBelow.is(Blocks.BAMBOO_SAPLING)) {
               return (BlockState)defaultState.setValue(AGE, 0);
            }

            if (stateBelow.is(Blocks.BAMBOO)) {
               return (BlockState)defaultState.setValue(AGE, stateBelow.getValue(AGE) > 0 ? 1 : 0);
            }

            BlockState aboveState = context.getLevel().getBlockState(context.getClickedPos().above());
            return aboveState.is(Blocks.BAMBOO)
               ? (BlockState)defaultState.setValue(AGE, (Integer)aboveState.getValue(AGE))
               : Blocks.BAMBOO_SAPLING.defaultBlockState();
         }
      }

      return null;
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      if (!state.canSurvive(level, pos)) {
         level.scheduleTick(pos, this, 1);
      }

      if (direction == Direction.UP
         && neighborState.is(PrimalWinterBlocks.SNOWY_BAMBOO.get())
         && (Integer)neighborState.getValue(AGE) > (Integer)state.getValue(AGE)) {
         level.setBlock(pos, (BlockState)state.cycle(AGE), 2);
      }

      return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
   }

   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return level.getBlockState(pos.below()).is(PrimalWinterBlockTags.SNOWY_BAMBOO_SURVIVES_ON);
   }

   public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
      return false;
   }

   public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
      return false;
   }

   public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
   }
}
