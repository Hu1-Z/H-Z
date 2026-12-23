package com.alcatrazescapee.primalwinter.blocks;

import com.alcatrazescapee.primalwinter.util.PrimalWinterBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class SnowyCactusBlock extends CactusBlock {
   public SnowyCactusBlock(Properties properties) {
      super(properties);
   }

   protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
   }

   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      for (Direction direction : Plane.HORIZONTAL) {
         BlockState adjacentState = level.getBlockState(pos.relative(direction));
         if (adjacentState.isSolid() || level.getFluidState(pos.relative(direction)).is(FluidTags.LAVA)) {
            return false;
         }
      }

      return level.getBlockState(pos.below()).is(PrimalWinterBlockTags.SNOWY_CACTUS_SURVIVES_ON) && !level.getBlockState(pos.above()).liquid();
   }
}
