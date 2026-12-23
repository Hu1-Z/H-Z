package com.ordana.immersive_weathering.util;

import java.util.Locale;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public interface Weatherable {
   EnumProperty<Weatherable.WeatheringState> WEATHERABLE = EnumProperty.create("weathering", Weatherable.WeatheringState.class);

   boolean shouldWeather(BlockState var1, BlockPos var2, Level var3);

   boolean isWeathering(BlockState var1);

   <T extends Enum<?>> Optional<PatchSpreader<T>> getPatchSpreader(Class<T> var1);

   default float getWeatherChanceSpeed() {
      return 0.1F;
   }

   void tryWeather(BlockState var1, ServerLevel var2, BlockPos var3, RandomSource var4);

   default BlockState getWeatheredStateForPlacement(BlockState state, BlockPos pos, Level level) {
      if (state != null) {
         Weatherable.WeatheringState weathering = this.shouldWeather(state, pos, level) ? Weatherable.WeatheringState.TRUE : Weatherable.WeatheringState.FALSE;
         if (state.hasProperty(WEATHERABLE)) {
            state = (BlockState)state.setValue(WEATHERABLE, weathering);
         }
      }

      return state;
   }

   default void updateWeatheredStateOnNeighborChanged(BlockState state, Level level, BlockPos pos) {
      if (level instanceof ServerLevel serverLevel) {
         Weatherable.WeatheringState current = (Weatherable.WeatheringState)state.getValue(WEATHERABLE);
         if (!current.isStable()) {
            Weatherable.WeatheringState wantedState = this.shouldWeather(state, pos, serverLevel)
               ? Weatherable.WeatheringState.TRUE
               : Weatherable.WeatheringState.FALSE;
            if (state.getValue(WEATHERABLE) != wantedState) {
               serverLevel.setBlock(pos, (BlockState)state.setValue(WEATHERABLE, wantedState), 2);
               if (wantedState == Weatherable.WeatheringState.TRUE) {
                  level.scheduleTick(pos, state.getBlock(), 1);
               }
            }
         }
      }
   }

   static BlockState setStable(BlockState state) {
      if (state.hasProperty(WEATHERABLE)) {
         state = (BlockState)state.setValue(WEATHERABLE, Weatherable.WeatheringState.STABLE);
      }

      return state;
   }

   enum WeatheringState implements StringRepresentable {
      FALSE,
      TRUE,
      STABLE;

      public boolean isWeathering() {
         return this == TRUE;
      }

      public boolean isStable() {
         return this == STABLE;
      }

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ROOT);
      }
   }
}
