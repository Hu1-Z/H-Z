package com.ordana.immersive_weathering.blocks.mossy;

import com.ordana.immersive_weathering.blocks.cracked.Crackable;
import com.ordana.immersive_weathering.util.PatchSpreader;
import com.ordana.immersive_weathering.util.Weatherable;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface CrackableMossable extends Mossable, Crackable {
   @Override
   default <T extends Enum<?>> Optional<PatchSpreader<T>> getPatchSpreader(Class<T> weatheringClass) {
      if (weatheringClass == Mossable.MossLevel.class) {
         return Optional.of(this.getMossSpreader());
      } else {
         return weatheringClass == Crackable.CrackLevel.class ? Optional.of(this.getCrackSpreader()) : Optional.empty();
      }
   }

   @Override
   default boolean shouldWeather(BlockState state, BlockPos pos, Level level) {
      return Mossable.super.shouldWeather(state, pos, level) || Crackable.super.shouldWeather(state, pos, level);
   }

   @Override
   default void tryWeather(BlockState state, ServerLevel serverLevel, BlockPos pos, RandomSource random) {
      if (random.nextFloat() < this.getWeatherChanceSpeed()) {
         boolean isMoss = this.getMossSpreader().getWantedWeatheringState(true, pos, serverLevel);
         Optional<BlockState> opt = Optional.empty();
         if (isMoss) {
            opt = this.getNextMossy(state);
         } else if (this.getCrackSpreader().getWantedWeatheringState(true, pos, serverLevel)) {
            opt = this.getNextCracked(state);
         }

         BlockState newState = opt.orElse((BlockState)state.setValue(Weatherable.WEATHERABLE, Weatherable.WeatheringState.FALSE));
         if (newState != state) {
            serverLevel.setBlock(pos, newState, 2);
            if (!newState.hasProperty(Weatherable.WEATHERABLE)) {
               serverLevel.scheduleTick(pos, state.getBlock(), 1);
            }
         }
      }
   }
}
