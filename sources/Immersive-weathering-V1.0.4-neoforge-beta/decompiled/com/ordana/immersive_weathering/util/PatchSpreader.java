package com.ordana.immersive_weathering.util;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface PatchSpreader<T extends Enum<?>> {
   Class<T> getType();

   default boolean getWantedWeatheringState(boolean hasTicked, BlockPos pos, Level level, int maxRecursion) {
      Random posRandom = new Random(Mth.getSeed(pos));
      double v = this.getUnWeatherableChance(level, pos);
      Map<Direction, PatchSpreader.Susceptibility> directions = this.getInfluenceForDirections(posRandom, pos, level);
      List<PatchSpreader.WeatheringAgent> weatheringAgents = new ArrayList<>();
      boolean needsAir = this.needsAirToSpread(level, pos);
      boolean hasAir = false;
      boolean shouldAlwaysWeather = false;

      for (Entry<Direction, PatchSpreader.Susceptibility> e : directions.entrySet()) {
         BlockPos facingPos = pos.relative(e.getKey());
         BlockState facingState = level.getBlockState(facingPos);
         if (!hasAir && needsAir) {
            hasAir = !facingState.isRedstoneConductor(level, pos);
         }

         Pair<PatchSpreader.WeatheringAgent, Boolean> pair = this.getBlockWeatheringEffect(e.getValue(), facingState, level, facingPos, maxRecursion);
         weatheringAgents.add((PatchSpreader.WeatheringAgent)pair.getFirst());
         if ((Boolean)pair.getSecond()) {
            shouldAlwaysWeather = true;
            needsAir = false;
         }
      }

      if (needsAir && !hasAir) {
         return false;
      }

      if (hasTicked && posRandom.nextFloat() < this.getUnWeatherableChance(level, pos)) {
         return false;
      }

      boolean oneSuccess = false;

      for (PatchSpreader.WeatheringAgent w : weatheringAgents) {
         if (w == PatchSpreader.WeatheringAgent.PREVENT_WEATHERING) {
            return false;
         }

         if (w == PatchSpreader.WeatheringAgent.WEATHER) {
            oneSuccess = true;
         }
      }

      return oneSuccess;
   }

   default boolean getWantedWeatheringState(boolean hasTicked, BlockPos pos, Level level) {
      return this.getWantedWeatheringState(hasTicked, pos, level, 2);
   }

   @Deprecated
   default Map<Direction, PatchSpreader.Susceptibility> getInfluenceForDirectionsOld(BlockPos pos, Level level) {
      Random posRandom = new Random(Mth.getSeed(pos));
      Map<Direction, PatchSpreader.Susceptibility> directions = new HashMap<>();
      double directionChance = this.getInterestForDirection(level, pos);
      double highInterestChange = this.getDisjointGrowthChance(level, pos);

      for (Direction d : Direction.values()) {
         if (posRandom.nextFloat() < directionChance) {
            PatchSpreader.Susceptibility in = posRandom.nextFloat() < highInterestChange
               ? PatchSpreader.Susceptibility.HIGH
               : PatchSpreader.Susceptibility.MEDIUM;
            directions.put(d, in);
         }
      }

      return directions;
   }

   default Map<Direction, PatchSpreader.Susceptibility> getInfluenceForDirections(Random posRandom, BlockPos pos, Level level) {
      Map<Direction, PatchSpreader.Susceptibility> directions = new HashMap<>();
      double directionChance = this.getInterestForDirection(level, pos);
      double highInterestChance = this.getDisjointGrowthChance(level, pos);
      int wantedDirs = this.getDirectionCount(posRandom, (float)directionChance);
      List<Direction> dirs = new ArrayList<>(List.of(Direction.values()));
      Collections.shuffle(dirs, posRandom);

      for (int i = 0; i < dirs.size(); i++) {
         PatchSpreader.Susceptibility sus;
         if (i < wantedDirs) {
            sus = posRandom.nextFloat() < highInterestChance ? PatchSpreader.Susceptibility.HIGH : PatchSpreader.Susceptibility.MEDIUM;
         } else {
            sus = PatchSpreader.Susceptibility.LOW;
         }

         directions.put(dirs.get(i), sus);
      }

      return directions;
   }

   default int getDirectionCount(Random random, float a) {
      int n = 6;
      float[] values = new float[7];

      for (int x = 0; x <= 6; x++) {
         values[x] = -0.023809524F * (x * (12.0F * a - 2.0F * a - 12.0F + 1.0F) + x * x * (1.0F - 2.0F * a) + (2.0F * a * 6.0F - 12.0F));
      }

      float r = random.nextFloat();

      for (int i = 0; i < values.length; i++) {
         if (r < values[i]) {
            return i;
         }
      }

      return 0;
   }

   double getInterestForDirection(Level var1, BlockPos var2);

   double getDisjointGrowthChance(Level var1, BlockPos var2);

   default Pair<PatchSpreader.WeatheringAgent, Boolean> getBlockWeatheringEffect(
      PatchSpreader.Susceptibility sus, BlockState state, Level level, BlockPos pos, int maxRecursion
   ) {
      PatchSpreader.WeatheringAgent effect = PatchSpreader.WeatheringAgent.NONE;
      boolean alwaysWeather = false;
      if (sus.value >= PatchSpreader.Susceptibility.HIGH.value) {
         effect = this.getLowInfluenceWeatheringEffect(state, level, pos, maxRecursion);
      }

      if (effect == PatchSpreader.WeatheringAgent.NONE && sus.value >= PatchSpreader.Susceptibility.MEDIUM.value) {
         effect = this.getWeatheringEffect(state, level, pos);
      }

      if (effect == PatchSpreader.WeatheringAgent.NONE && sus.value >= PatchSpreader.Susceptibility.LOW.value) {
         effect = this.getHighInfluenceWeatheringEffect(state, level, pos);
         if (effect == PatchSpreader.WeatheringAgent.WEATHER) {
            alwaysWeather = true;
         }
      }

      return Pair.of(effect, alwaysWeather);
   }

   default PatchSpreader.WeatheringAgent getHighInfluenceWeatheringEffect(BlockState state, Level level, BlockPos pos) {
      return PatchSpreader.WeatheringAgent.NONE;
   }

   default PatchSpreader.WeatheringAgent getLowInfluenceWeatheringEffect(BlockState state, Level level, BlockPos pos, int maxRecursion) {
      if (maxRecursion > 0 && state.getBlock() instanceof Weatherable w && w.isWeathering(state)) {
         PatchSpreader<T> p = w.getPatchSpreader(this.getType()).orElse(null);
         if (p != null && p.getWantedWeatheringState(false, pos, level, maxRecursion - 1)) {
            return PatchSpreader.WeatheringAgent.WEATHER;
         }
      }

      return PatchSpreader.WeatheringAgent.NONE;
   }

   PatchSpreader.WeatheringAgent getWeatheringEffect(BlockState var1, Level var2, BlockPos var3);

   double getUnWeatherableChance(Level var1, BlockPos var2);

   default boolean needsAirToSpread(Level level, BlockPos pos) {
      return false;
   }

   enum Susceptibility {
      LOW(1),
      MEDIUM(2),
      HIGH(3);

      private final int value;

      Susceptibility(int effect) {
         this.value = effect;
      }
   }

   enum WeatheringAgent {
      NONE,
      WEATHER,
      PREVENT_WEATHERING;
   }
}
