package com.ordana.immersive_weathering.blocks.mossy;

import com.ordana.immersive_weathering.configs.CommonConfigs;
import com.ordana.immersive_weathering.reg.ModTags;
import com.ordana.immersive_weathering.util.PatchSpreader;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class MossSpreader implements PatchSpreader<Mossable.MossLevel> {
   public static MossSpreader INSTANCE = new MossSpreader();

   @Override
   public Class<Mossable.MossLevel> getType() {
      return Mossable.MossLevel.class;
   }

   @Override
   public double getInterestForDirection(Level level, BlockPos pos) {
      return CommonConfigs.MOSS_INTERESTS_FOR_FACE.get();
   }

   @Override
   public double getDisjointGrowthChance(Level level, BlockPos pos) {
      return CommonConfigs.MOSS_PATCHINESS.get();
   }

   @Override
   public double getUnWeatherableChance(Level level, BlockPos pos) {
      return CommonConfigs.MOSS_IMMUNE_CHANCE.get();
   }

   @Override
   public PatchSpreader.WeatheringAgent getWeatheringEffect(BlockState state, Level level, BlockPos pos) {
      return state.is(ModTags.MOSSY) ? PatchSpreader.WeatheringAgent.WEATHER : PatchSpreader.WeatheringAgent.NONE;
   }

   @Override
   public PatchSpreader.WeatheringAgent getHighInfluenceWeatheringEffect(BlockState state, Level level, BlockPos pos) {
      FluidState fluid = state.getFluidState();
      if (fluid.is(FluidTags.LAVA)) {
         return PatchSpreader.WeatheringAgent.PREVENT_WEATHERING;
      } else {
         return !state.is(ModTags.MOSS_SOURCE) && !fluid.is(FluidTags.WATER) ? PatchSpreader.WeatheringAgent.NONE : PatchSpreader.WeatheringAgent.WEATHER;
      }
   }

   @Override
   public boolean needsAirToSpread(Level level, BlockPos pos) {
      return CommonConfigs.MOSS_NEEDS_AIR.get();
   }

   static void growNeighbors(ServerLevel level, RandomSource random, BlockPos pos) {
      for (Direction direction : Direction.values()) {
         if (random.nextFloat() > 0.5F) {
            BlockPos targetPos = pos.relative(direction);
            BlockState targetBlock = level.getBlockState(targetPos);
            if (targetBlock.getBlock() instanceof Mossable mossable) {
               Optional<BlockState> newState = mossable.getNextMossy(targetBlock);
               newState.ifPresent(s -> level.setBlockAndUpdate(targetPos, s));
            }
         }
      }
   }
}
