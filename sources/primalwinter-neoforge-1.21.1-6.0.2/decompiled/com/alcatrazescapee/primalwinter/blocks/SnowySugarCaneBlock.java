package com.alcatrazescapee.primalwinter.blocks;

import com.alcatrazescapee.primalwinter.util.PrimalWinterBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class SnowySugarCaneBlock extends SugarCaneBlock {
   public SnowySugarCaneBlock(Properties properties) {
      super(properties);
   }

   protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
   }

   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      BlockState stateBelow = level.getBlockState(pos.below());
      return stateBelow.is(PrimalWinterBlockTags.SNOWY_SUGAR_CANE_SURVIVES_ON);
   }
}
