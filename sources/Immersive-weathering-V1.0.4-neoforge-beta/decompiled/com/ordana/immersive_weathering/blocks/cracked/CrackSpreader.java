package com.ordana.immersive_weathering.blocks.cracked;

import com.ordana.immersive_weathering.configs.CommonConfigs;
import com.ordana.immersive_weathering.reg.ModTags;
import com.ordana.immersive_weathering.util.PatchSpreader;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class CrackSpreader implements PatchSpreader<Crackable.CrackLevel> {
   public static final CrackSpreader INSTANCE = new CrackSpreader();

   @Override
   public Class<Crackable.CrackLevel> getType() {
      return Crackable.CrackLevel.class;
   }

   @Override
   public double getInterestForDirection(Level level, BlockPos pos) {
      return CommonConfigs.CRACK_INTERESTS_FOR_FACE.get();
   }

   @Override
   public double getDisjointGrowthChance(Level level, BlockPos pos) {
      return CommonConfigs.CRACK_PATCHINESS.get();
   }

   @Override
   public double getUnWeatherableChance(Level level, BlockPos pos) {
      return CommonConfigs.CRACK_IMMUNE_CHANCE.get();
   }

   @Override
   public boolean needsAirToSpread(Level level, BlockPos pos) {
      return CommonConfigs.CRACK_NEEDS_AIR.get();
   }

   @Override
   public PatchSpreader.WeatheringAgent getWeatheringEffect(BlockState state, Level level, BlockPos pos) {
      return state.is(ModTags.CRACKED) ? PatchSpreader.WeatheringAgent.WEATHER : PatchSpreader.WeatheringAgent.NONE;
   }

   @Override
   public PatchSpreader.WeatheringAgent getHighInfluenceWeatheringEffect(BlockState state, Level level, BlockPos pos) {
      FluidState fluid = state.getFluidState();
      if (fluid.is(FluidTags.LAVA) || state.getBlock() instanceof FireBlock) {
         return PatchSpreader.WeatheringAgent.WEATHER;
      } else {
         return state.is(ModTags.CRACK_SOURCE) ? PatchSpreader.WeatheringAgent.WEATHER : PatchSpreader.WeatheringAgent.NONE;
      }
   }
}
