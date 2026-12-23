package com.macatmovie.livingwind.api;

import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.server.WindSavedData;
import com.macatmovie.livingwind.wind.BeyondEndWindCompat;
import com.macatmovie.livingwind.wind.WindBiomeModifiers;
import com.macatmovie.livingwind.wind.WindDimensionBlacklist;
import com.macatmovie.livingwind.wind.WindSnapshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public final class WindApi {
   private WindApi() {
   }

   public static WindSnapshot get(ServerLevel level) {
      if (WindDimensionBlacklist.contains(level)) {
         return WindDimensionBlacklist.calm(level.getGameTime());
      }

      WindSnapshot raw = WindSavedData.get(level).snapshot(level.getGameTime());
      return BeyondEndWindCompat.global(level, raw);
   }

   public static WindSnapshot getAt(ServerLevel level, BlockPos pos) {
      WindSnapshot base = BeyondEndWindCompat.scopedEnd(level)
         ? BeyondEndWindCompat.at(level, pos, WindSavedData.get(level).snapshot(level.getGameTime()))
         : get(level);
      float strength = base.strength() * altitudeMultiplier(level, pos.getY());
      if (level.dimension() == Level.NETHER && !WindDimensionBlacklist.contains(level) && level.getBiome(pos).is(WindBiomeModifiers.BLACK_ICE_GLACIERS)) {
         strength = WindBiomeModifiers.apply(strength, 1.0F);
      }

      return new WindSnapshot(
         strength,
         base.directionDegrees(),
         base.turbulence(),
         base.directionInstability(),
         base.gustStrength(),
         base.windyPeriod(),
         base.stormFront(),
         base.gameTime()
      );
   }

   public static float altitudeMultiplier(ServerLevel level, int y) {
      if ((Boolean)WindConfig.ALTITUDE_SCALING_ENABLED.get() && level.dimension() == Level.OVERWORLD) {
         int minY = (Integer)WindConfig.ALTITUDE_MIN_Y.get();
         int maxY = (Integer)WindConfig.ALTITUDE_MAX_Y.get();
         float min = ((Double)WindConfig.ALTITUDE_MIN_MULTIPLIER.get()).floatValue();
         float max = ((Double)WindConfig.ALTITUDE_MAX_MULTIPLIER.get()).floatValue();
         if (maxY <= minY) {
            return max;
         }

         float t = Mth.clamp((float)(y - minY) / (maxY - minY), 0.0F, 1.0F);
         return Mth.lerp(t, min, max);
      } else {
         return 1.0F;
      }
   }
}
